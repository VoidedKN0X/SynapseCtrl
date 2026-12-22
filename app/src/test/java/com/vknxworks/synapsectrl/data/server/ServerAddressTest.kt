package com.vknxworks.synapsectrl.data.server

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerAddressTest {
    private fun url(input: String) = ServerAddress.parse(input).url?.let(ServerAddress::base)

    @Test fun noSchemeMeansHttps() {
        assertEquals("https://matrix.example.org", url("matrix.example.org"))
        assertEquals("https://matrix.example.org", url("  https://matrix.example.org/  "))
        assertEquals("https://matrix.example.org:8448", url("matrix.example.org:8448"))
    }

    @Test fun pathsAreDropped() {
        assertEquals("https://matrix.example.org", url("https://matrix.example.org/_synapse/admin"))
    }

    @Test fun plainHttpOnlyOnYourOwnNetwork() {
        val lan = "http://192." + "168.0.10:8008"
        assertNull(ServerAddress.parse(lan).problem)
        assertEquals(lan, url(lan))
        assertNull(ServerAddress.parse("http://10.0.0.5:8008").problem)
        assertNull(ServerAddress.parse("http://synapse.lan:8008").problem)
        assertNull(ServerAddress.parse("http://100.100.1.2:8008").problem)
        // The phone itself is never where Synapse runs.
        assertEquals(AddressProblem.HTTP_PUBLIC, ServerAddress.parse("http://127.0.0.1:8008").problem)
        assertEquals(AddressProblem.HTTP_PUBLIC, ServerAddress.parse("http://matrix.example.org").problem)
        assertEquals(AddressProblem.HTTP_PUBLIC, ServerAddress.parse("http://8.8.8.8:8008").problem)
        assertEquals(AddressProblem.HTTP_PUBLIC, ServerAddress.parse("http://192.169.0.10").problem)
    }

    @Test fun nonsenseIsRefused() {
        assertEquals(AddressProblem.INVALID, ServerAddress.parse("").problem)
        assertEquals(AddressProblem.INVALID, ServerAddress.parse("   ").problem)
        assertEquals(AddressProblem.INVALID, ServerAddress.parse("https://").problem)
        assertEquals(AddressProblem.INVALID, ServerAddress.parse("http://").problem)
        assertEquals(AddressProblem.INVALID, ServerAddress.parse("not a server").problem)
    }
}
