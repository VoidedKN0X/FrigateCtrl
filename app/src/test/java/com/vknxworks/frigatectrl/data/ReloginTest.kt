package com.vknxworks.frigatectrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

class ReloginTest {
    private var refused = false
    private val again = Relogin({ refused }, { refused = it })
    private val sent = AtomicInteger()

    private fun ask(used: String = "old", now: () -> String = { "old" }, answer: () -> String?) = again.token(used, now) { sent.incrementAndGet(); answer() }

    @Test fun aRefusedSignInGoesOutOnce() {
        repeat(5) { assertNull(ask { throw LoginRefusedException("no") }) }
        assertEquals(1, sent.get())
        assertTrue(refused)
        // Retry: once more.
        again.allow()
        repeat(3) { assertNull(ask { throw LoginRefusedException("no") }) }
        assertEquals(2, sent.get())
        again.allow()
        assertEquals("new", ask { "new" })
        assertFalse(refused)
    }

    @Test fun whatIsNoRefusalIsTriedAgain() {
        repeat(3) { assertNull(ask { throw IOException("no network") }) }
        repeat(3) { assertNull(ask { throw AuthException("a page in between") }) }
        assertEquals(6, sent.get())
        assertFalse(refused)
        assertTrue(isLoginRefusal(401, """{"message":"Login failed"}"""))
        assertFalse(isLoginRefusal(401, "<html>Sign in to the network</html>"))
        assertFalse(isLoginRefusal(403, """{"message":"Forbidden"}"""))
        assertFalse(isLoginRefusal(429, """{"message":"Too many"}"""))
        assertFalse(isLoginRefusal(502, "Bad gateway"))
    }

    /** Eight pictures at once find the session ended: one sign-in, and all of them go on with its token. */
    @Test fun manyAtOnceSignInOnce() {
        val token = java.util.concurrent.atomic.AtomicReference("old")
        val start = CountDownLatch(1)
        val got = java.util.Collections.synchronizedList(mutableListOf<String?>())
        val all = List(8) { thread { start.await(); got += again.token("old", token::get) { sent.incrementAndGet(); Thread.sleep(200); "new".also(token::set) } } }
        start.countDown()
        all.forEach { it.join() }
        assertEquals(1, sent.get())
        assertEquals(List(8) { "new" }, got)
    }

    /** A server that doesn't answer isn't waited for by one after the other. */
    @Test fun whoWaitedTakesTheFailureToo() {
        val inside = CountDownLatch(1)
        val go = CountDownLatch(1)
        val first = thread { ask { inside.countDown(); go.await(); throw IOException("timeout") } }
        inside.await()
        val rest = List(6) { thread { ask { throw IOException("timeout") } } }
        while (rest.any { it.state != Thread.State.BLOCKED }) Thread.sleep(5)
        go.countDown()
        (rest + first).forEach { it.join() }
        assertEquals(1, sent.get())
    }
}
