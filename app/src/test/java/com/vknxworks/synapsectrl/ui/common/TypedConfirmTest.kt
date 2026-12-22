package com.vknxworks.synapsectrl.ui.common

import com.vknxworks.synapsectrl.data.qr.InviteQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypedConfirmTest {
    private val room = "!OGEhHVWSdvArJzumhm:example.org"

    @Test fun onlyTheExactIdConfirms() {
        assertTrue(TypedConfirm.matches(room, room))
        assertTrue(TypedConfirm.matches("  $room \n", room))
        assertFalse(TypedConfirm.matches("", room))
        assertFalse(TypedConfirm.matches(room.dropLast(1), room))
        assertFalse(TypedConfirm.matches(room.lowercase(), room))
        assertFalse(TypedConfirm.matches(room + "x", room))
        assertFalse(TypedConfirm.matches("!OGEhHVWSdvArJzumhm: example.org", room))
    }

    @Test fun nothingToTypeNeverConfirms() {
        assertFalse(TypedConfirm.matches("", ""))
        assertFalse(TypedConfirm.matches("   ", ""))
    }

    @Test fun relativeTimesInsideASentenceStartSmall() {
        assertEquals("vor 13 Minuten", com.vknxworks.synapsectrl.ui.components.midSentence("Vor 13 Minuten"))
        assertEquals("il y a 2 heures", com.vknxworks.synapsectrl.ui.components.midSentence("Il y a 2 heures"))
        assertEquals("13 minutes ago", com.vknxworks.synapsectrl.ui.components.midSentence("13 minutes ago"))
        assertEquals("13 minuten geleden", com.vknxworks.synapsectrl.ui.components.midSentence("13 minuten geleden"))
        assertEquals("", com.vknxworks.synapsectrl.ui.components.midSentence(""))
    }

    @Test fun inviteQrNamesServerAndToken() {
        assertEquals("Matrix server: example.org\nRegistration token: abcd", InviteQr.text("example.org", null, "abcd"))
        assertEquals("Matrix server: example.org\nRegistration token: abcd", InviteQr.text("example.org", "example.org", "abcd"))
        assertEquals("Matrix server: example.org (chat.example.org)\nRegistration token: a.b_c~d-e", InviteQr.text("example.org", "chat.example.org", "a.b_c~d-e"))
        // The longest token Synapse takes (64 characters) on a long server name still fits a code.
        assertNotNull(InviteQr.code("a-rather-long-server-name.example.org", "matrix.a-rather-long-server-name.example.org", "x".repeat(64)))
    }
}
