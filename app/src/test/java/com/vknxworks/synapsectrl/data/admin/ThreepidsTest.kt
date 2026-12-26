package com.vknxworks.synapsectrl.data.admin

import com.vknxworks.synapsectrl.data.api.ApiError
import com.vknxworks.synapsectrl.data.api.ApiJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The list a change is applied to is written back whole: anything that isn't surely the account's list is refused. */
class ThreepidsTest {
    private val id = "@sam:example.org"

    private fun read(json: String) = runCatching { threepidsToChange(ApiJson.parseToJsonElement(json), id) }

    private fun refused(json: String) = assertTrue(json, read(json).exceptionOrNull() is ApiError.NotSynapse)

    @Test fun theListOfTheAccount() {
        val list = read("""{"name":"$id","threepids":[{"medium":"email","address":"sam@example.org","added_at":1},{"medium":"msisdn","address":"3200000000"}]}""").getOrThrow()
        assertEquals(listOf("email" to "sam@example.org", "msisdn" to "3200000000"), list.map { it.medium to it.address })
        assertEquals(emptyList<Threepid>(), read("""{"name":"$id","threepids":[]}""").getOrThrow())
    }

    @Test fun anythingElseIsRefused() {
        refused("{}")
        refused("null")
        refused("[]")
        refused("""{"name":"$id"}""")
        refused("""{"name":"$id","threepids":null}""")
        refused("""{"name":"$id","threepids":{}}""")
        refused("""{"threepids":[]}""")
        refused("""{"name":"@kim:example.org","threepids":[]}""")
        refused("""{"name":"$id","threepids":[{"medium":"email"}]}""")
        refused("""{"name":"$id","threepids":["sam@example.org"]}""")
    }
}
