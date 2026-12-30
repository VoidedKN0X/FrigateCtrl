package com.vknxworks.frigatectrl.data

import android.content.Context
import com.vknxworks.frigatectrl.data.lock.TwicePrefs
import com.vknxworks.frigatectrl.data.lock.LockVault
import com.vknxworks.frigatectrl.data.lock.SealNow

/** Saved server settings. Password and token are encrypted with an Android Keystore key, see [KeystoreCrypto]. */
class Prefs(context: Context, private val vault: LockVault) {
    private val sp = TwicePrefs.of(context, "frigate_remote")

    var baseUrl: String
        get() = sp.getString("base_url", "") ?: ""
        set(v) = sp.edit().putString("base_url", v).apply()

    var username: String
        get() = sp.getString("username", "") ?: ""
        set(v) = sp.edit().putString("username", v).apply()

    private val texts = SavedTexts(KeystoreCrypto, object : Sealer {
        override val isOn get() = vault.enabled
        override val isOpen get() = vault.isOpen
        override fun isSealed(plain: String) = LockVault.isSealed(plain)
        override fun seal(plain: String) = vault.seal(plain)
        override fun open(sealed: String) = vault.open(sealed)
    })

    // With the app lock on, the password and token are also encrypted with the lock's key, so they
    // can't be read while the app is locked.
    val password: String get() = (texts.read(saved(PASSWORD)) as? Secret.Text)?.value.orEmpty()
    val token: String get() = (texts.read(saved(TOKEN)) as? Secret.Text)?.value.orEmpty()

    /** The saved password as it is, waiting a moment when the secure storage doesn't answer; off the main thread. */
    fun readPassword(): Secret = texts.read(saved(PASSWORD), wait = true)
    fun readToken(): Secret = texts.read(saved(TOKEN), wait = true)

    /** There is a saved password, but it can't be opened (now). */
    val passwordUnreadable: Boolean get() = texts.read(saved(PASSWORD)) is Secret.Unreadable

    /** This phone can't open the saved sign-in any more, for good; off the main thread. */
    val loginLost: Boolean get() = username.isNotBlank() && lost(readPassword(), readToken())

    private fun saved(key: String): String? = sp.getString(key, null)

    /** A new sign-in. Throws when it can't be saved; the one from before then stays. */
    @Synchronized
    fun saveLogin(password: String, token: String) {
        val seal = sealNow()
        val p = texts.write(password, seal)
        val t = texts.write(token, seal)
        check(sp.edit().putString(PASSWORD, p).putString(TOKEN, t).remove(REFUSED).remove(REFUSED_TOLD).commit()) { "not saved" }
    }

    /** Frigate refused the saved sign-in: it isn't sent again by itself (see [Relogin]). Ends with a new sign-in. */
    var loginRefused: Boolean
        get() = sp.getBoolean(REFUSED, false)
        set(v) = sp.edit().putBoolean(REFUSED, v).remove(REFUSED_TOLD).apply()

    /** The notification that alerts have stopped was shown for this refusal. */
    var refusalTold: Boolean
        get() = sp.getBoolean(REFUSED_TOLD, false)
        set(v) = sp.edit().putBoolean(REFUSED_TOLD, v).apply()

    /** A newer token for the same sign-in. While locked nothing is saved (the old one stays). */
    @Synchronized
    fun saveToken(token: String) {
        val t = runCatching { texts.write(token, sealNow()) }.getOrNull() ?: return
        sp.edit().putString(TOKEN, t).apply()
    }

    /** Both texts again, sealed or not as [sealed] says once it is this one's turn; all or nothing, and what can't be opened stays as it is. */
    @Synchronized
    private fun sealAgain(sealed: () -> Boolean = { sealNow() }, more: android.content.SharedPreferences.Editor.() -> Unit = {}) {
        val seal = sealed()
        val p = texts.again(saved(PASSWORD), seal)
        val t = texts.again(saved(TOKEN), seal)
        check(sp.edit().putString(PASSWORD, p).putString(TOKEN, t).apply(more).commit()) { "not saved" }
    }

    /** The login is also encrypted with the app lock's key (the lock is on and alerts while locked are off). */
    private val sealing: Boolean get() = vault.enabled && !alertsWhileLocked

    /** The same for whoever writes the login, also while the lock is being turned off. Asked only under this class's own lock. */
    private val sealNow = SealNow { sealing }

    /**
     * "Alerts while locked": with the app lock on, the login stays encrypted with the phone's key only, so the
     * background check can still sign in while FrigateCtrl is locked. Off (the default) is the most secure: the
     * login is also encrypted with your PIN and alerts wait until you unlock. Only changed while unlocked.
     */
    val alertsWhileLocked: Boolean
        get() = sp.getBoolean(ALERTS, false)

    /** False when the login couldn't be written the other way just now; nothing changed then. */
    fun changeAlertsWhileLocked(on: Boolean): Boolean =
        on == alertsWhileLocked || runCatching { sealAgain({ sealNow { vault.enabled && !on } }) { putBoolean(ALERTS, on) } }.isSuccess

    /** The background check can't read the login right now (sealed with the app lock, and locked). */
    val loginSealedAway: Boolean get() = sealing && !vault.isOpen

    /**
     * On every unlock, and when the app lock was just turned on: a login still saved without the lock's key (the app
     * stopped between setting up the lock and encrypting the login) is encrypted with it now, and one made with a key
     * from an earlier version gets a new one. What can't be opened stays as it is.
     */
    fun sealIfNeeded() = sealAgain()

    /**
     * Without the app lock, or with "alerts while locked": a login made with a key from an earlier version is saved again
     * with a new one while the old key still works. Off the main thread.
     */
    fun renewKeys() {
        if (!sealing) runCatching { sealAgain() }
    }

    /**
     * Turning the app lock off (the PIN was confirmed): the login is saved without the lock's key first, then the lock
     * forgets that key. Throws, with the lock still on, when the login can't be saved now or the app locked.
     */
    fun turnLockOff() {
        sealNow.turnOff(vault, sealAgain = ::sealIfNeeded) { sealAgain() }
        // The choice only applies while the lock is on: turning the lock on again starts from the most secure.
        sp.edit().remove(ALERTS).commit()
    }

    var allowInsecureTls: Boolean
        get() = sp.getBoolean("insecure_tls", false)
        set(v) = sp.edit().putBoolean("insecure_tls", v).apply()

    /**
     * SHA-256 fingerprint of the self-signed certificate the user confirmed (trust on first use).
     * Empty while [allowInsecureTls] is on means an older install that trusted every certificate:
     * the app asks the user to confirm the fingerprint before connecting again.
     */
    var certPin: String
        get() = sp.getString("cert_pin", "") ?: ""
        set(v) = sp.edit().putString("cert_pin", v).apply()

    /** The user confirmed that the configured server is plain http (not encrypted). */
    var httpConfirmed: Boolean
        get() = sp.getBoolean("http_confirmed", false)
        set(v) = sp.edit().putBoolean("http_confirmed", v).apply()

    val isHttp: Boolean get() = baseUrl.startsWith("http://", ignoreCase = true)

    /**
     * The plain-http server that was saved before FrigateCtrl limited http to private addresses (its
     * [baseUrl] at that time, else empty). Only this server may still be reached over http at a public
     * address, with a warning; a server set up or changed since must be private or use https.
     */
    var httpPublicBase: String
        get() = sp.getString("http_public_base", "") ?: ""
        set(v) = sp.edit().putString("http_public_base", v).apply()

    /** [base] is the server from before the private-addresses rule (see [httpPublicBase]). */
    fun mayUsePublicHttp(base: String): Boolean =
        httpPublicBase.isNotEmpty() && base.trimEnd('/').equals(httpPublicBase.trimEnd('/'), ignoreCase = true)

    init {
        // Once, when updating to the version with the private-addresses rule: the http server in use keeps working.
        if (!sp.getBoolean(HTTP_RULE, false)) {
            val e = sp.edit().putBoolean(HTTP_RULE, true)
            if (isConfigured && isHttp) e.putString("http_public_base", baseUrl)
            e.apply()
        }
    }

    /** Self-signed mode from an older version that has no pinned certificate yet. */
    val needsCertPin: Boolean get() = allowInsecureTls && certPin.isBlank() && baseUrl.startsWith("https://", ignoreCase = true)

    var lastCamera: String
        get() = sp.getString("last_camera", "") ?: ""
        set(v) = sp.edit().putString("last_camera", v).apply()

    val isConfigured: Boolean get() = baseUrl.isNotBlank()

    /** On disk when this returns true: the app lock only comes off after it. */
    @Synchronized
    fun clear(): Boolean = sp.forget().also { if (it) sp.edit().putBoolean(HTTP_RULE, true).commit() }

    private companion object {
        /** Set once the saved server was looked at for [httpPublicBase]. */
        const val HTTP_RULE = "http_rule_v1"
        const val PASSWORD = "password"
        const val TOKEN = "token"
        const val REFUSED = "login_refused"
        const val REFUSED_TOLD = "login_refused_told"
        const val ALERTS = "alerts_while_locked"
    }
}
