package com.vknxworks.frigatectrl.data

import android.content.SharedPreferences
import com.vknxworks.frigatectrl.data.lock.TwicePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.concurrent.Executor

/** Going on without what can't be read never opens the sign-in to somebody without the PIN. */
class SavedTest {
    @get:Rule val folder = TemporaryFolder()
    private var erased = 0
    private var canErase = true
    private val erase = { if (canErase) erased++; canErase }

    private class Mem : SharedPreferences {
        private var held = mapOf<String, Any?>()
        override fun getAll() = held
        override fun contains(key: String) = key in held
        override fun getString(key: String, d: String?) = held[key] as String? ?: d
        override fun getInt(key: String, d: Int) = held[key] as Int? ?: d
        override fun getLong(key: String, d: Long) = held[key] as Long? ?: d
        override fun getFloat(key: String, d: Float) = held[key] as Float? ?: d
        override fun getBoolean(key: String, d: Boolean) = held[key] as Boolean? ?: d
        override fun getStringSet(key: String, d: Set<String>?): Set<String>? = d
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit() = object : SharedPreferences.Editor {
            var next = held
            private fun with(k: String, v: Any?) = apply { next = next + (k to v) }
            override fun putString(k: String, v: String?) = with(k, v)
            override fun putStringSet(k: String, v: Set<String>?) = with(k, v)
            override fun putInt(k: String, v: Int) = with(k, v)
            override fun putLong(k: String, v: Long) = with(k, v)
            override fun putFloat(k: String, v: Float) = with(k, v)
            override fun putBoolean(k: String, v: Boolean) = with(k, v)
            override fun remove(k: String) = apply { next = next - k }
            override fun clear() = apply { next = emptyMap() }
            override fun commit(): Boolean { held = next; return true }
            override fun apply() { held = next }
        }
    }

    private lateinit var dir: File
    @Before fun setUp() { dir = folder.newFolder() }

    private fun prefs(name: String, damaged: Boolean): TwicePrefs {
        val file = File(dir, "$name.xml"); val copy = File(dir, "$name.copy")
        if (damaged) { file.writeText("<map"); copy.writeText("x") }
        return TwicePrefs(Mem(), file, copy, null, Executor { it.run() }).also { assertEquals(damaged, it.unreadable) }
    }
    private fun all(signIn: Boolean = false, lock: Boolean = false, rest: Boolean = false) =
        listOf(prefs("a", signIn), prefs("b", lock), prefs("c", rest))

    @Test fun theLocksSettingsLostWithoutALockTakeTheSignInAlong() {
        val p = all(lock = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(1, erased)
        assertTrue(p.none { it.unreadable })
    }

    @Test fun aSignInThatCannotBeErasedStopsIt() {
        canErase = false
        val p = all(lock = true)
        assertFalse(Saved.startNew(p, lockOn = false, erase))
        assertTrue(p[1].unreadable)
    }

    @Test fun withTheLockOnTheSignInStays() {
        assertTrue(Saved.startNew(all(lock = true), lockOn = true, erase))
        assertEquals(0, erased)
    }

    @Test fun otherSettingsNeverTakeTheSignInAlong() {
        val p = all(rest = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(0, erased)
        assertFalse(p.any { it.unreadable })
    }

    @Test fun aLostSignInIsPutAside() {
        val p = all(signIn = true, lock = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(0, erased)
        assertTrue(p[0].hasAside)
        p[0].dropAsides()
        assertFalse(p[0].hasAside)
    }
}
