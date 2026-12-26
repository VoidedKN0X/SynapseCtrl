package com.vknxworks.synapsectrl

import com.vknxworks.synapsectrl.data.api.SignIns
import com.vknxworks.synapsectrl.data.api.SynapseClient
import com.vknxworks.synapsectrl.data.server.Server
import com.vknxworks.synapsectrl.data.server.ServerSecrets
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** A Synapse that exists only in the test: every request is answered here, nothing goes on the network. */
class FakeSynapse(private val answer: (Request) -> Pair<Int, String>) {
    val requests = mutableListOf<Request>()

    private val http = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
        val request = chain.request()
        synchronized(requests) { requests += request }
        val (code, body) = answer(request)
        Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("x")
            .body(body.toResponseBody("application/json".toMediaType())).build()
    }).build()

    fun client(readOnly: Boolean = false, token: String = "syt_test", signIn: SignIns.SignIn? = null): SynapseClient =
        SynapseClient(
            Server(id = "s1", name = "example.org", url = "https://matrix.example.org", userId = "@alice:example.org", readOnly = readOnly),
            http,
            { ServerSecrets(token) },
            signIn = signIn,
        )

    val paths: List<String> get() = synchronized(requests) { requests.map { it.method + " " + it.url.encodedPath } }
}
