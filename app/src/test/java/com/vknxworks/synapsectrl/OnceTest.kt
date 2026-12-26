package com.vknxworks.synapsectrl

import com.vknxworks.synapsectrl.data.admin.createRegistrationToken
import com.vknxworks.synapsectrl.data.admin.sendServerNotice
import com.vknxworks.synapsectrl.data.api.Api
import com.vknxworks.synapsectrl.data.api.ApiError
import com.vknxworks.synapsectrl.data.api.SynapseClient
import com.vknxworks.synapsectrl.data.server.Server
import com.vknxworks.synapsectrl.data.server.ServerSecrets
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

/** A stand-in Synapse (this computer only) that takes a change and hangs up without an answer: it must have come once. */
class OnceTest {
    private val taken = CopyOnWriteArrayList<String>()

    @Test
    fun everyChangeWithoutAnAnswerGoesOutOnce() {
        ServerSocket(0, 20, InetAddress.getLoopbackAddress()).use { listener ->
            thread(isDaemon = true) {
                runCatching {
                    while (true) {
                        val s = listener.accept()
                        thread(isDaemon = true) { runCatching { s.use(::serve) } }
                    }
                }
            }
            val server = Server(id = "s1", name = "Home", url = "http://127.0.0.1:${listener.localPort}", userId = "@admin:example.org", allowHttp = true)
            val client = SynapseClient(server, OkHttpClient(), ServerSecrets(token = "made-up"))
            val changes = mapOf<String, suspend () -> Unit>(
                "POST send_server_notice" to { client.sendServerNotice("@anna:example.org", "Hello") },
                "POST new" to { client.createRegistrationToken(null, 1, null) },
                "PUT admin" to { client.put(Api.Admin(1), "users", "@anna:example.org", "admin") },
                "DELETE room" to { client.delete(Api.Admin(2), "rooms", "room") },
            )
            runBlocking {
                for ((name, change) in changes) {
                    // Answered first: the connection is kept, which is when the library repeats a request.
                    client.get(Api.Client, "account")
                    val e = runCatching { change() }.exceptionOrNull()
                    assertTrue("$name: $e", e is ApiError.NoAnswer)
                }
            }
            assertEquals(changes.keys.toList(), taken)
        }
    }

    /** Many servers end a kept connection after a few idle seconds without a word: a change must not get lost on it. */
    @Test
    fun aChangeDoesNotGoOutOnAConnectionTheServerHasEnded() {
        ServerSocket(0, 20, InetAddress.getLoopbackAddress()).use { listener ->
            thread(isDaemon = true) { runCatching { while (true) listener.accept().use { serve(it, one = true) } } }
            val server = Server(id = "s1", name = "Home", url = "http://127.0.0.1:${listener.localPort}", userId = "@admin:example.org", allowHttp = true)
            val client = SynapseClient(server, OkHttpClient(), ServerSecrets(token = "made-up"))
            val changes = mapOf<String, suspend () -> Unit>(
                "PUT admin" to { client.put(Api.Admin(1), "users", "@anna:example.org", "admin") },
                "DELETE room" to { client.delete(Api.Admin(2), "rooms", "room") },
            )
            runBlocking {
                for (change in changes.values) {
                    client.get(Api.Client, "account")
                    Thread.sleep(200)
                    change()
                }
            }
            assertEquals(changes.keys.toList(), taken)
        }
    }

    /** With [one] it answers one request, a change too, and ends the connection without having said so. */
    private fun serve(s: Socket, one: Boolean = false) {
        val input = s.getInputStream()
        while (true) {
            val head = StringBuilder()
            while (!head.endsWith("\r\n\r\n")) { val b = input.read(); if (b < 0) return; head.append(b.toChar()) }
            input.readNBytes(Regex("(?i)content-length: (\\d+)").find(head)?.groupValues?.get(1)?.toInt() ?: 0)
            if (!head.startsWith("GET")) {
                taken += "$head".substringBefore(" ") + " " + "$head".substringBefore(" HTTP/").substringAfterLast("/")
                if (!one) return
            }
            s.getOutputStream().apply { write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\n{}".toByteArray()); flush() }
            if (one) return
        }
    }
}
