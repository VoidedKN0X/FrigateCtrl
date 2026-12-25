package com.vknxworks.frigatectrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogOutTest {
    private var note = false
    private var login = true
    private var lock = true
    private var steps = Int.MAX_VALUE

    /** The app ends after so many steps. */
    private fun step(does: () -> Unit) { check(steps-- > 0) { "ended" }; does() }
    private val logOut = LogOut({ note }, { n -> step { note = n } }, { step { lock = false } })

    @Test fun loggingOutTurnsTheLockOff() {
        logOut.run { step { login = false }; true }
        assertFalse(login); assertFalse(lock); assertFalse(note)
    }

    @Test fun cutOffAnywhereTheNextStartFinishesItAndNeverUnlocksALogin() {
        for (after in 0..3) {
            note = false; login = true; lock = true; steps = after
            runCatching { logOut.run { step { login = false }; true } }
            assertTrue("after $after", lock || !login)
            steps = Int.MAX_VALUE
            logOut.finish(login)
            assertEquals("after $after", login, lock)
            assertFalse("after $after", note)
        }
    }

    @Test fun aLockThatCannotBeTurnedOffIsTriedAtTheNextStart() {
        var works = false
        val logOut = LogOut({ note }, { note = it }, { check(works) { "not saved" }; lock = false })
        assertTrue(logOut.run { login = false; true })
        assertTrue(lock && note)
        logOut.finish(loginThere = false)
        assertTrue(lock && note)
        works = true
        logOut.finish(loginThere = false)
        assertFalse(lock || note)
        // Logged in again meanwhile: that login keeps its lock.
        lock = true; note = true
        logOut.finish(loginThere = true)
        assertTrue(lock); assertFalse(note)
    }

    @Test fun aLoginThatCannotBeErasedKeepsItsLock() {
        assertFalse(logOut.run { step {}; false })
        assertTrue(lock); assertFalse(note)
    }

    @Test fun aLoginThatCannotBeReadDoesNotTurnTheLockOff() {
        logOut.finish(loginThere = false)
        assertTrue(lock)
    }
}
