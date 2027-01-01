package com.vknxworks.synapsectrl.data.admin

import com.vknxworks.synapsectrl.data.admin.LimitEdit.Blocks
import com.vknxworks.synapsectrl.data.admin.LimitEdit.Half
import com.vknxworks.synapsectrl.data.admin.LimitEdit.Off
import com.vknxworks.synapsectrl.data.admin.LimitEdit.Unchanged
import com.vknxworks.synapsectrl.data.admin.LimitEdit.Wrong
import com.vknxworks.synapsectrl.ui.common.LocalUser
import com.vknxworks.synapsectrl.ui.common.localUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LimitEditTest {
    private val none = RateLimit()

    @Test fun withoutAnOverrideNothingIsSentByItself() {
        assertEquals(Unchanged, limitEdit(none, "", " "))
        assertEquals(Half, limitEdit(none, "5", ""))
        assertEquals(Half, limitEdit(none, "", "5"))
        assertEquals(Half, limitEdit(none, "", "0"))
        assertEquals(Off, limitEdit(none, "0", "0"))
        assertEquals(Off, limitEdit(none, "0", ""))
        assertEquals(Off, limitEdit(none, "0", "7"))
        assertEquals(Blocks, limitEdit(none, "5", "0"))
        assertEquals(LimitEdit.Set(5, 20), limitEdit(none, " 5", "20 "))
        assertEquals(Wrong(false, true), limitEdit(none, "1.5", "20"))
        assertEquals(Wrong(true, false), limitEdit(none, "", "-1"))
    }

    @Test fun withAnOverride() {
        val set = RateLimit(5, 20)
        assertEquals(Unchanged, limitEdit(set, "5", "20"))
        assertEquals(LimitEdit.Set(5, 30), limitEdit(set, "5", "30"))
        assertEquals(Half, limitEdit(set, "", ""))
        assertEquals(Off, limitEdit(set, "0", "20"))
        assertEquals(Unchanged, limitEdit(RateLimit(0, 0), "0", "9"))
        assertEquals(LimitEdit.Set(5, 9), limitEdit(RateLimit(0, 0), "5", "9"))
        assertTrue(RateLimit(0, 9).isOff && RateLimit(0, 9).isSet)
        assertFalse(none.isOff || none.isSet)
    }

    @Test fun whoANoticeCanGoTo() {
        fun who(s: String) = localUser(s, "example.org")
        for (good in listOf("alex", "@alex", " @alex:example.org ", "a.b_c=d-e/f+g", "Old~Name!")) assertTrue(good, who(good) is LocalUser.Id)
        assertEquals(LocalUser.Id("@alex:example.org"), who("alex"))
        for (bad in listOf("@", "", "alex smith", "@alex smith:example.org", "@:example.org", "@@alex", "jos\u00e9", "a".repeat(250))) {
            assertEquals(bad, LocalUser.BadName, who(bad))
        }
        assertEquals(LocalUser.OtherServer, who("@alex:example.com"))
        assertEquals(LocalUser.OtherServer, who("alex:example.org"))
        assertEquals(LocalUser.Id("@alex:example.org:8448"), localUser("alex", "example.org:8448"))
        assertEquals(LocalUser.OtherServer, localUser("@alex:example.org", "example.org:8448"))
    }
}
