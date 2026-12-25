package com.vknxworks.frigatectrl.data

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.frigatectrl.data.lock.TwicePrefs
import java.io.IOException

/**
 * What FrigateCtrl saves on the phone besides the app lock's own record: each in two places ([TwicePrefs]). When one of them can't
 * be read in either place, that is not "nothing saved": the app shows nothing else and changes nothing until it can be
 * read ([tryAgain]) or you choose to go on without it ([startOver]).
 */
object Saved {
    private var all: List<TwicePrefs> = emptyList()

    /** Something was saved and can't be read. */
    var unreadable by mutableStateOf(false)
        private set

    /** Before anything else is read. */
    fun look(context: Context) {
        all = listOf("frigate_remote", "app_lock", "frigate_settings", "notify").map { TwicePrefs.of(context, it) }
        unreadable = all.any { it.unreadable }
    }

    /** False: still not readable. Otherwise the app opens again, so everything is read as at a start. */
    fun tryAgain(context: Context): Boolean {
        all.forEach { it.reload() }
        if (all.any { it.unreadable }) return false
        openAgain(context)
        return true
    }

    /**
     * Your own choice: goes on without what can't be read, which is kept aside. Throws when that can't be saved.
     * [lockOn]: the app lock is on; [eraseSignIn]: true when the sign-in is gone.
     */
    fun startOver(context: Context, lockOn: Boolean, eraseSignIn: () -> Boolean) {
        if (tryAgain(context)) return
        if (!startNew(all, lockOn, eraseSignIn)) throw IOException("not saved")
        openAgain(context)
    }

    /** [all]: the sign-in, the lock's settings, the rest. */
    internal fun startNew(all: List<TwicePrefs>, lockOn: Boolean, eraseSignIn: () -> Boolean): Boolean {
        // A PIN from a much older version was kept with the lock's settings. Maybe there was one: without it nobody
        // may get to the sign-in, so that goes first.
        if (!lockOn && all[1].unreadable && !all[0].unreadable && !eraseSignIn()) return false
        return all.all { it.startNew() }
    }

    /** Signed out: what was put aside goes too. */
    fun dropAsides() = all.forEach { it.dropAsides() }

    /** "Forgot PIN?" and the like: what can't be read goes as well, or it could come back later without its lock. */
    fun forgetUnreadable(): Boolean {
        val gone = all.filter { it.unreadable }.all { it.forget() }
        unreadable = all.any { it.unreadable }
        return gone
    }

    private fun openAgain(context: Context) {
        val main = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
        if (main != null) runCatching { context.startActivity(Intent.makeRestartActivityTask(main)) }
        Runtime.getRuntime().exit(0)
    }
}
