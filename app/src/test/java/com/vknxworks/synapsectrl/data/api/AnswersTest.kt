package com.vknxworks.synapsectrl.data.api

import com.vknxworks.synapsectrl.FakeSynapse
import com.vknxworks.synapsectrl.data.admin.databaseRooms
import com.vknxworks.synapsectrl.data.admin.forwardExtremities
import com.vknxworks.synapsectrl.data.admin.registrationTokens
import com.vknxworks.synapsectrl.data.admin.room
import com.vknxworks.synapsectrl.data.admin.rooms
import com.vknxworks.synapsectrl.data.admin.users
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Synapse's answers as its documentation gives them (docs/admin_api), and what the app makes of the bad ones. */
class AnswersTest {
    private fun <T> with(code: Int, body: String, block: suspend (SynapseClient) -> T): T =
        runBlocking { block(FakeSynapse { code to body }.client()) }

    private inline fun <reified E : ApiError> fails(code: Int, body: String): E {
        try {
            with(code, body) { it.rooms() }
        } catch (e: ApiError) {
            if (e is E) return e
            throw AssertionError("expected ${E::class.simpleName}, got ${e::class.simpleName}")
        }
        throw AssertionError("no error for $code")
    }

    @Test fun userList() {
        val page = with(200, """{"users":[{"name":"@alice:example.org","is_guest":0,"admin":1,"user_type":null,"deactivated":0,"erased":false,
            "shadow_banned":0,"displayname":"Alice","avatar_url":null,"creation_ts":1560432668000,"locked":false,"some_new_field":{"a":1}}],
            "next_token":"100","total":200}""") { it.users() }
        assertEquals(200, page.total)
        assertEquals("100", page.nextToken)
        val u = page.users.single()
        assertEquals("@alice:example.org", u.name)
        assertTrue(u.admin)
        assertFalse(u.deactivated)
        assertEquals("Alice", u.displayname)
    }

    @Test fun roomListAndRoom() {
        val json = """{"room_id":"!OGEhHVWSdvArJzumhm:matrix.org","name":"Matrix HQ","canonical_alias":"#matrix:matrix.org","joined_members":8326,
            "joined_local_members":2,"version":"1","creator":"@foo:matrix.org","encryption":null,"federatable":true,"public":true,"join_rules":"invite",
            "guest_access":null,"history_visibility":"shared","state_events":93534,"room_type":"m.space","forgotten":false}"""
        val list = with(200, """{"rooms":[$json],"offset":0,"total_rooms":150,"next_batch":100}""") { it.rooms() }
        assertEquals(150, list.totalRooms)
        assertEquals("100", list.nextBatch)
        val r = with(200, json) { it.room("!OGEhHVWSdvArJzumhm:matrix.org") }
        assertEquals("Matrix HQ", r.label)
        assertEquals(8326, r.joinedMembers)
        assertNull(r.encryption)
        assertTrue(r.public)
        assertTrue(r.isSpace)
    }

    @Test fun aRoomWithoutANameIsShownByItsAliasOrId() {
        assertEquals("#a:example.org", with(200, """{"room_id":"!a:example.org","name":null,"canonical_alias":"#a:example.org"}""") { it.room("!a:example.org") }.label)
        assertEquals("!a:example.org", with(200, """{"room_id":"!a:example.org"}""") { it.room("!a:example.org") }.label)
    }

    @Test fun biggestRoomsInTheDatabase() {
        val rooms = with(200, """{"rooms":[{"room_id":"!OGEhHVWSdvArJzumhm:matrix.org","estimated_size":47325417353},{"room_id":"!b:example.org","estimated_size":1024}]}""") { it.databaseRooms() }
        assertEquals(listOf("!OGEhHVWSdvArJzumhm:matrix.org", "!b:example.org"), rooms.map { it.roomId })
        assertEquals(47325417353L, rooms[0].estimatedSize)
    }

    @Test fun forwardExtremities() {
        val one = with(200, """{"count":1,"results":[{"event_id":"${'$'}M5SP266vsnxctfwFgFLNceaCo3ujhRtg_NiiHabcdefgh","state_group":439,"depth":123,"received_ts":1611263016761}]}""") { it.forwardExtremities("!a:example.org") }
        assertEquals(1, one.count)
        assertFalse(one.many)
        assertFalse(one.clearable)
        assertEquals(1611263016761L, one.results.single().receivedTs)
        val many = with(200, """{"count":14,"results":[]}""") { it.forwardExtremities("!a:example.org") }
        assertTrue(many.many)
        assertTrue(many.clearable)
        val few = with(200, """{"count":3,"results":[]}""") { it.forwardExtremities("!a:example.org") }
        assertFalse(few.many)
        assertTrue(few.clearable)
    }

    @Test fun invites() {
        val tokens = with(200, """{"registration_tokens":[{"token":"abcd","uses_allowed":3,"pending":1,"completed":1,"expiry_time":null},
            {"token":"pqrs","uses_allowed":null,"pending":0,"completed":5,"expiry_time":1625394937000}]}""") { it.registrationTokens() }
        assertEquals(1, tokens[0].remaining)
        assertNull(tokens[1].remaining)
        assertEquals(1625394937000L, tokens[1].expiryTime)
    }

    @Test fun aWronglyShapedAnswerIsAnErrorNotACrash() {
        try {
            with(200, """{"users":"none","total":{"a":1}}""") { it.users() }
            fail("no error")
        } catch (_: ApiError.NotSynapse) {
        }
    }

    @Test fun anEmptyAnswerIsNotACrash() {
        assertEquals(0, with(200, "") { it.rooms() }.rooms.size)
    }

    @Test fun errorsAreToldApart() {
        assertTrue(fails<ApiError.Unauthorized>(401, """{"errcode":"M_UNKNOWN_TOKEN","error":"Invalid access token passed."}""").errcode == "M_UNKNOWN_TOKEN")
        fails<ApiError.Forbidden>(403, """{"errcode":"M_FORBIDDEN","error":"You are not a server admin"}""")
        fails<ApiError.NotFound>(404, """{"errcode":"M_NOT_FOUND","error":"Room not found"}""")
        // A reverse proxy that blocks /_synapse/admin answers with its own page, and an old Synapse doesn't know the path.
        assertEquals(403, fails<ApiError.AdminApiUnavailable>(403, "<html>nginx</html>").status)
        fails<ApiError.AdminApiUnavailable>(404, """{"errcode":"M_UNRECOGNIZED","error":"Unrecognized request"}""")
        assertEquals(2000L, fails<ApiError.RateLimited>(429, """{"errcode":"M_LIMIT_EXCEEDED","error":"Too Many Requests","retry_after_ms":2000}""").retryAfterMs)
        assertEquals(500, fails<ApiError.Server>(500, """{"errcode":"M_UNKNOWN","error":"Internal server error"}""").code)
        fails<ApiError.NotSynapse>(200, "<html>It works!</html>")
        fails<ApiError.NotSynapse>(200, "{not json at all")
    }

    /** Only Synapse's own no to the token stops the checks, not a login page or a proxy on the way. */
    @Test fun onlySynapsesOwnNoCountsAsARefusedToken() = runBlocking {
        val good = """{"user_id":"@alice:example.org"}"""
        var answer = 200 to good
        val server = FakeSynapse { answer }
        suspend fun ask(c: SynapseClient) = runCatching { c.whoami(); c.rooms() }.fold({ "ok" }, { it.javaClass.simpleName })
        for (page in listOf("<html>Sign in</html>", "", """{"error":"login"}""", """{"errcode":"M_USER_LOCKED","error":"locked"}""")) {
            val all = SignIns()
            val c = server.client(signIn = all.of("s1"))
            answer = 401 to page
            repeat(2) { assertTrue(ask(c) != "ok") }
            assertNull(c.bytes(Api.Media, listOf("thumbnail")))
            assertFalse(all.of("s1").isRefused)
            answer = 200 to good
            assertEquals("ok", ask(c))
        }
        for (own in listOf("""{"errcode":"M_UNKNOWN_TOKEN","error":"no"}""", """{"errcode":"M_UNKNOWN_TOKEN","error":"no","soft_logout":true}""", """{"errcode":"M_MISSING_TOKEN","error":"no"}""")) {
            val all = SignIns()
            val c = server.client(signIn = all.of("s1"))
            answer = 401 to own
            val before = server.requests.size
            repeat(3) { assertEquals("Unauthorized", ask(c)) }
            assertNull(c.bytes(Api.Media, listOf("thumbnail")))
            assertEquals(1, server.requests.size - before)
            assertTrue(all.of("s1").isRefused)
        }
        // A picture that is refused counts as well.
        val all = SignIns()
        val c = server.client(signIn = all.of("s1"))
        answer = 200 to good
        ask(c)
        answer = 401 to """{"errcode":"M_UNKNOWN_TOKEN","error":"no"}"""
        c.bytes(Api.Media, listOf("thumbnail"))
        assertTrue(all.of("s1").isRefused)
    }

    /** The small request that goes first gets another error than "wrong token": the page goes on. */
    @Test fun aNoToTheSmallRequestIsAnAnswer() = runBlocking {
        for (code in listOf(403, 404, 429, 500)) {
            val server = FakeSynapse { if (it.url.encodedPath.endsWith("/whoami")) code to """{"errcode":"M_FORBIDDEN","error":"no"}""" else 200 to "{}" }
            val c = server.client(signIn = SignIns().of("s1"))
            repeat(3) { c.rooms() }
            assertEquals(4, server.requests.size)
        }
    }

    @Test fun roomIdsAreEscapedInThePath() {
        val server = FakeSynapse { 200 to "{}" }
        runBlocking { server.client().room("!a/b?c#d:example.org") }
        assertEquals("/_synapse/admin/v1/rooms/!a%2Fb%3Fc%23d:example.org", server.requests.single().url.encodedPath)
    }
}
