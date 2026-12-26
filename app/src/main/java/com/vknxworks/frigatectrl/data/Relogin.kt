package com.vknxworks.frigatectrl.data

import java.io.IOException

/** Frigate itself refused the saved name or password. */
class LoginRefusedException(message: String) : IOException(message)

/**
 * Signing in again with the saved name and password, when the session has ended. One at a time: whoever waited meanwhile
 * takes that result, good or bad. A sign-in Frigate refused isn't sent again by itself, or a server that blocks an address
 * after a few tries would lock you out: that ends with a new sign-in, a tap on Retry or a new start of the app ([allow]).
 */
internal class Relogin(private val isRefused: () -> Boolean, private val setRefused: (Boolean) -> Unit) {
    @Volatile private var tries = 0

    val refused: Boolean get() = isRefused()

    fun allow() {
        if (isRefused()) setRefused(false)
    }

    /** A token that works better than [used], or null. [login] throws a [LoginRefusedException] only when Frigate said no. */
    fun token(used: String, now: () -> String, login: () -> String?): String? {
        val before = tries
        return synchronized(this) {
            val current = now()
            when {
                current != used && current.isNotEmpty() -> current
                refused || tries != before -> null
                else -> try {
                    login()
                } catch (_: LoginRefusedException) {
                    setRefused(true)
                    null
                } catch (_: Exception) {
                    null
                } finally {
                    tries++
                }
            }
        }
    }
}

/** Whether an answer to a sign-in is Frigate's own no, not a page or an error of something in between. */
internal fun isLoginRefusal(code: Int, body: String): Boolean =
    (code == 401 || code == 400) && body.trimStart().startsWith("{") && ("\"message\"" in body || "\"detail\"" in body)
