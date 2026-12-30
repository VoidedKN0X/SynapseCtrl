package com.vknxworks.synapsectrl.data.server

import android.content.SharedPreferences
import com.vknxworks.synapsectrl.data.lock.TwicePrefs
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Saved servers and logins must survive a secure storage that fails, byte for byte. */
class ServerStoreTest {
    private class Box : SecretBox {
        var failing = 0
        var dead = setOf<String>()
        override fun encrypt(plain: String) = "new:$plain"
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failing > 0 -> { failing--; Secret.Unreadable(busy = true) }
            encoded.substringBefore(':') in dead -> Secret.Unreadable(busy = false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old:")
        override fun pause() = Unit
    }

    private class Lock(override var isOpen: Boolean = true, override var isOn: Boolean = true) : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("<")
        override fun seal(plain: String) = if (isOpen) "<$plain" else null
        override fun open(sealed: String) = if (isOpen) sealed.removePrefix("<") else null
    }

    private val list = """[{"id":"a","name":"Home","url":"https://matrix.example.org","userId":"@alice:example.org"}]"""
    private val map = mutableMapOf<String, Any?>("servers" to list, "secret_a_token" to "old:t1")
    private val box = Box()
    private val lock = Lock()
    private var seal = false
    private fun store() = ServerStore(FakePrefs(map), box, lock) { seal }

    @Test fun oneFailureAtTheStartChangesNothing() {
        val before = map.toMap()
        for (sealed in listOf(true, false)) {
            box.failing = 1
            assertThrows(StorageBusyException::class.java) { store().applySealing { sealed } }
            assertEquals(before, map)
        }
        box.failing = 1
        assertEquals("t1", store().secrets("a", wait = true).token)
        box.failing = 2
        assertEquals(ServerSecrets(unreadable = true, busy = true), store().secrets("a", wait = true))
        assertEquals(before, map)
    }

    @Test fun aDeadKeyLeavesTheTokenAsItWas() {
        box.dead = setOf("old")
        val before = map.toMap()
        val s = store()
        s.applySealing { true }
        s.applySealing { false }
        assertEquals(before, map)
        assertEquals(ServerSecrets(unreadable = true), s.secrets("a"))
        assertEquals("Home", s.servers.value.single().name)
        // The key works again (another phone update): so does the token.
        box.dead = emptySet()
        assertEquals("t1", s.secrets("a").token)
    }

    @Test fun anOldKeyIsReplacedWhileItStillWorks() {
        store().applySealing { false }
        assertEquals("new:t1", map["secret_a_token"])
    }

    @Test fun signingInAgainReplacesALostToken() {
        box.dead = setOf("old")
        store().saveSecrets("a", ServerSecrets("t2"))
        assertEquals("new:t2", map["secret_a_token"])
    }

    @Test fun lockedNothingIsWritten() {
        val s = store()
        s.applySealing { true }
        assertEquals("new:<t1", map["secret_a_token"])
        seal = true
        lock.isOpen = false
        val before = map.toMap()
        assertTrue(s.sealedNow("a"))
        assertEquals(ServerSecrets(), s.secrets("a"))
        assertThrows(LockedException::class.java) { s.saveSecrets("a", ServerSecrets("t2")) }
        assertThrows(LockedException::class.java) { s.applySealing { false } }
        assertEquals(before, map)
    }

    /** Decided outside it, the answer could be out of date when the login is written: see SealNow. */
    @Test fun whetherToSealIsAskedUnderTheStoresOwnLock() {
        var asked = 0
        lateinit var s: ServerStore
        s = ServerStore(FakePrefs(map), box, lock) { assertTrue(Thread.holdsLock(s)); asked++; true }
        s.applySealing()
        s.saveSecrets("a", ServerSecrets("t2"))
        assertEquals(2, asked)
        assertEquals("new:<t2", map["secret_a_token"])
    }

    @Test fun aDamagedListIsSaidAndKept() {
        map["servers"] = "x$list"
        val s = store()
        assertTrue(s.damaged)
        assertTrue(s.servers.value.isEmpty())
        assertEquals("x$list", map["servers"])
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", userId = "@alice:example.org"))
        assertFalse(s.damaged)
        assertEquals("x$list", map.entries.single { it.key.startsWith("servers_unreadable_") }.value)
        assertEquals("old:t1", map["secret_a_token"])
    }

    // On the phone: two files. Android reads a broken one as an empty one, without a word.
    private val dir = java.nio.file.Files.createTempDirectory("servers").toFile()
    private val xml = File(dir, "shared_prefs/servers.xml").apply { parentFile!!.mkdirs() }
    private val copy = File(dir, "no_backup/servers.copy")

    @After fun clean() { dir.deleteRecursively() }

    private fun start() = ServerStore(TwicePrefs(FakePrefs(map), xml, copy, null) { it.run() }, box, lock) { seal }
    private fun damage() { map.clear(); xml.writeText("\u0000\u0000") }

    @Test fun theServersComeBackFromTheCopy() {
        assertEquals("Home", start().servers.value.single().name)
        damage()
        val s = start()
        assertFalse(s.damaged)
        assertEquals("Home", s.servers.value.single().name)
        assertEquals("t1", s.secrets("a").token)
    }

    @Test fun withBothDamagedItIsNotNoServers() {
        start()
        val whole = copy.readText()
        damage()
        copy.writeText("x")
        val s = start()
        assertTrue(s.damaged && s.unread)
        assertEquals(emptyList<Server>(), s.servers.value)
        s.applySealing { false }
        s.setActive(null)
        assertEquals("not written over", "x", copy.readText())
        assertFalse(s.readAgain())
        copy.writeText(whole)
        assertTrue(s.readAgain())
        assertFalse(s.damaged)
        assertEquals("a", s.activeId.value)
        assertEquals("t1", start().secrets("a").token)
    }

    @Test fun aNewServerAfterThatPutsTheOldFilesAside() {
        start()
        damage()
        copy.writeText("x")
        val s = start()
        s.saveSecrets("b", ServerSecrets(token = "other"))
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", userId = "@bob:example.org"))
        s.setActive("b")
        assertFalse(s.damaged)
        assertEquals(listOf("New"), start().servers.value.map { it.name })
        assertEquals("other", start().secrets("b").token)
        assertTrue(copy.parentFile!!.listFiles()!!.any { ".unreadable-" in it.name && it.readText() == "x" })
    }

    /** They came back while the new one was being added: both are there. */
    @Test fun aNewServerNeverHidesServersThatAreBack() {
        start()
        val whole = copy.readText()
        damage()
        copy.writeText("x")
        val s = start()
        copy.writeText(whole)
        s.saveSecrets("b", ServerSecrets(token = "other"))
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", userId = "@bob:example.org"))
        assertEquals(listOf("Home", "New"), start().servers.value.map { it.name })
        assertEquals("t1", start().secrets("a").token)
    }

    @Test fun forgettingTakesEverythingAlong() {
        start()
        damage()
        val s = start()
        s.removeAll()
        assertEquals(emptyList<Server>(), start().servers.value)
        assertEquals(listOf("servers.copy"), copy.parentFile!!.list()!!.toList())
    }

    /** A full phone: it is still there, now and at the next start, and isn't deleted by a later save either. */
    @Test fun removingThatCouldNotBeSavedChangesNothing() {
        start()
        val prefs = FakePrefs(map)
        val s = ServerStore(TwicePrefs(prefs, xml, copy, null) { it.run() }, box, lock) { seal }
        val inTheWay = File(copy.path + ".tmp/x").apply { parentFile!!.mkdirs(); writeText("x") }
        prefs.full = true
        assertTrue(runCatching { s.remove("a") }.isFailure)
        assertEquals("t1", s.secrets("a").token)
        prefs.full = false
        inTheWay.parentFile!!.deleteRecursively()
        s.setActive("a")
        for (it in listOf(s, start())) {
            assertEquals("a", it.servers.value.single().id)
            assertEquals("t1", it.secrets("a").token)
        }
        s.remove("a")
        assertTrue(start().servers.value.isEmpty())
        assertEquals("", start().secrets("a").token)
    }

    /** What was set aside may hold the login of one that was removed: it goes with the last one, not before. */
    @Test fun theLastOneTakesWhatWasSetAsideAlong() {
        start()
        damage()
        copy.writeText("x")
        val s = start()
        s.saveSecrets("b", ServerSecrets(token = "other"))
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", userId = "@alice:example.org"))
        s.save(Server(id = "c", name = "New", url = "https://other.example.org", userId = "@alice:example.org"))
        fun asides() = copy.parentFile!!.list()!!.count { ".unreadable-" in it } + xml.parentFile!!.list()!!.count { ".unreadable-" in it }
        assertTrue(asides() > 0)
        assertTrue(s.remove("b"))
        assertTrue("one is left", asides() > 0)
        assertTrue(s.remove("c"))
        assertEquals(0, asides())
    }

    @Test fun theLastOneTakesTheLoginsOfADamagedListAlong() {
        map["servers"] = "not a list"
        val s = start()
        assertTrue(s.damaged)
        s.save(Server(id = "b", name = "New", url = "https://other.example.org", userId = "@alice:example.org"))
        assertTrue(map.keys.any { "_unreadable_" in it } && map.keys.any { it.startsWith("secret_a_") })
        s.remove("b")
        assertEquals(emptyList<String>(), map.keys.filter { "_unreadable_" in it || it.startsWith("secret_") })
    }
}

private class FakePrefs(private val map: MutableMap<String, Any?>) : SharedPreferences {
    var full = false
    override fun getAll() = map.toMap()
    override fun getString(k: String, d: String?) = map[k] as String? ?: d
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(k: String, d: Set<String>?) = map[k] as Set<String>? ?: d
    override fun getInt(k: String, d: Int) = d
    override fun getLong(k: String, d: Long) = map[k] as Long? ?: d
    override fun getFloat(k: String, d: Float) = d
    override fun getBoolean(k: String, d: Boolean) = d
    override fun contains(k: String) = k in map
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun edit() = object : SharedPreferences.Editor {
        val next = map.toMutableMap()
        private fun put(k: String, v: Any?) = apply { next[k] = v }
        override fun putString(k: String, v: String?) = put(k, v)
        override fun putStringSet(k: String, v: Set<String>?) = put(k, v)
        override fun putInt(k: String, v: Int) = put(k, v)
        override fun putLong(k: String, v: Long) = put(k, v)
        override fun putFloat(k: String, v: Float) = put(k, v)
        override fun putBoolean(k: String, v: Boolean) = put(k, v)
        override fun remove(k: String) = apply { next.remove(k) }
        override fun clear() = apply { next.clear() }
        override fun commit(): Boolean { if (!full) { map.clear(); map.putAll(next) }; return !full }
        override fun apply() { commit() }
    }
}
