package com.vknxworks.frigatectrl.data

/**
 * Logging out erases the login first and turns the app lock off last, so one that is cut off never leaves anything
 * without its lock. The note written before it is what lets the next start turn the lock off: "no login found" alone is
 * no reason, because damaged settings look the same.
 */
class LogOut(
    private val noted: () -> Boolean,
    /** Writes or removes the note, on the disk when it returns. */
    private val note: (Boolean) -> Unit,
    private val lockOff: () -> Unit,
) {
    /** False: the login couldn't be erased, and the lock stays on. */
    fun run(eraseLogin: () -> Boolean): Boolean {
        note(true)
        val erased = eraseLogin()
        if (erased) lockOff()
        note(false)
        return erased
    }

    /** At the start of the app: finishes one that was cut off after the login was erased. */
    fun finish(loginThere: Boolean) {
        if (!noted()) return
        if (!loginThere) lockOff()
        note(false)
    }
}
