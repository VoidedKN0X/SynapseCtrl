package com.vknxworks.synapsectrl.data.api

import com.vknxworks.synapsectrl.FakeSynapse
import com.vknxworks.synapsectrl.data.admin.deactivate
import com.vknxworks.synapsectrl.data.admin.deleteForwardExtremities
import com.vknxworks.synapsectrl.data.admin.deleteRoom
import com.vknxworks.synapsectrl.data.admin.deleteRegistrationToken
import com.vknxworks.synapsectrl.data.admin.purgeHistory
import com.vknxworks.synapsectrl.data.admin.resetPassword
import com.vknxworks.synapsectrl.data.admin.rooms
import com.vknxworks.synapsectrl.data.admin.setAdmin
import com.vknxworks.synapsectrl.data.admin.users
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Read-only mode is a promise that nothing on the server changes: it's kept where requests are sent. */
class ReadOnlyGuardTest {
    private val room = "!abc:example.org"
    private val user = "@bob:example.org"

    private fun refused(block: suspend (SynapseClient) -> Unit) {
        val server = FakeSynapse { 200 to "{}" }
        try {
            runBlocking { block(server.client(readOnly = true)) }
            fail("a read-only server took a change")
        } catch (_: ApiError.ReadOnly) {
        }
        assertTrue("something was sent: ${server.paths}", server.paths.isEmpty())
    }

    @Test fun deletingARoomIsRefused() = refused { it.deleteRoom(room, block = true, purge = true, newRoomUserId = null, roomName = null, message = null) }
    @Test fun purgingHistoryIsRefused() = refused { it.purgeHistory(room, 0, deleteLocal = false) }
    @Test fun deactivatingIsRefused() = refused { it.deactivate(user, erase = true) }
    @Test fun passwordResetIsRefused() = refused { it.resetPassword(user, "x", logoutDevices = true) }
    @Test fun makingAdminIsRefused() = refused { it.setAdmin(user, true) }
    @Test fun deletingAnInviteIsRefused() = refused { it.deleteRegistrationToken("abcd") }
    @Test fun clearingExtremitiesIsRefused() = refused { it.deleteForwardExtremities(room) }

    @Test fun readingStillWorks() {
        val server = FakeSynapse { 200 to """{"users":[],"total":0,"rooms":[],"total_rooms":0}""" }
        runBlocking {
            val client = server.client(readOnly = true)
            client.users()
            client.rooms()
        }
        assertEquals(listOf("GET /_synapse/admin/v3/users", "GET /_synapse/admin/v1/rooms"), server.paths)
    }

    @Test fun withoutReadOnlyTheChangeIsSentOnceWithTheToken() {
        val server = FakeSynapse { 200 to """{"deleted":3}""" }
        val deleted = runBlocking { server.client(readOnly = false).deleteForwardExtremities(room) }
        assertEquals(3, deleted)
        assertEquals(listOf("DELETE /_synapse/admin/v1/rooms/!abc:example.org/forward_extremities"), server.paths)
        assertEquals("Bearer syt_test", server.requests.single().header("Authorization"))
    }

    @Test fun noTokenMeansNothingIsSent() {
        val server = FakeSynapse { 200 to "{}" }
        try {
            runBlocking { server.client(token = "").users() }
            fail("sent without a token")
        } catch (e: ApiError.Unauthorized) {
            assertEquals("M_MISSING_TOKEN", e.errcode)
        }
        assertTrue(server.paths.isEmpty())
    }
}
