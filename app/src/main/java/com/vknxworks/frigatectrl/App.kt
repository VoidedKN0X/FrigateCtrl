package com.vknxworks.frigatectrl

import android.content.Context
import androidx.annotation.StringRes
import com.vknxworks.frigatectrl.data.FrigateApi
import com.vknxworks.frigatectrl.data.LockSettings
import com.vknxworks.frigatectrl.data.LogOut
import com.vknxworks.frigatectrl.data.Prefs
import com.vknxworks.frigatectrl.data.Settings
import com.vknxworks.frigatectrl.data.lock.LockVault
import com.vknxworks.frigatectrl.notify.AlertNotifier
import com.vknxworks.frigatectrl.notify.NotifySettings
import com.vknxworks.frigatectrl.ui.lock.resetBiometricKey

/** Tiny service locator. */
object App {
    lateinit var prefs: Prefs
        private set
    lateinit var api: FrigateApi
        private set
    lateinit var settings: Settings
        private set
    lateinit var lock: LockSettings
        private set
    lateinit var logOut: LogOut
        private set
    /** The app lock's PIN, fingerprint key and the key that encrypts the login while locked. */
    lateinit var vault: LockVault
        private set
    /** Alert notification settings and the background check's state. */
    lateinit var notify: NotifySettings
        private set

    private lateinit var appContext: Context

    /** Text from strings.xml for code that has no Context of its own (errors from the data layer). */
    fun str(@StringRes id: Int, vararg args: Any): String = appContext.getString(id, *args)

    /** Frigate took the sign-in: the notification that alerts have stopped goes. */
    fun signInWorks() = AlertNotifier.signInWorks(appContext)

    // Started from MainActivity, the background check or a push, whichever comes first (all on the main thread
    // or a worker thread), so only one of them sets everything up.
    @Synchronized
    fun init(ctx: Context) {
        if (::prefs.isInitialized) return
        appContext = ctx.applicationContext
        deleteOldReports(ctx.applicationContext)
        vault = LockVault(ctx.applicationContext, "frigatectrl")
        com.vknxworks.frigatectrl.data.Saved.look(appContext)
        prefs = Prefs(ctx.applicationContext, vault)
        api = FrigateApi(prefs)
        settings = Settings(ctx.applicationContext)
        lock = LockSettings(ctx.applicationContext)
        notify = NotifySettings(ctx.applicationContext)
        logOut = LogOut({ lock.loggingOut }, { lock.loggingOut = it }) {
            vault.disable()
            lock.clearPin()
            resetBiometricKey()
        }
        // A login that can't be read is one that is there.
        if (!com.vknxworks.frigatectrl.data.Saved.unreadable) logOut.finish(loginThere = prefs.isConfigured)
        AlertNotifier.createChannels(ctx.applicationContext)
        Thread({ prefs.renewKeys() }, "login-key").start()
    }

    // Versions up to 3.12.1 kept the last crash report and the last live view report in these files; neither is
    // made any more, so whatever an older version left on the phone is deleted (nothing happens when they're gone).
    private fun deleteOldReports(ctx: Context) {
        Thread {
            runCatching { java.io.File(ctx.noBackupFilesDir, "last_crash.txt").delete() }
            runCatching { java.io.File(ctx.noBackupFilesDir, "last_live_view.txt").delete() }
        }.start()
    }
}
