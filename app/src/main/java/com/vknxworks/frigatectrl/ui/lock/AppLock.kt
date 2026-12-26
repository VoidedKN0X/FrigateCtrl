package com.vknxworks.frigatectrl.ui.lock

import com.vknxworks.frigatectrl.ui.components.CtrlButton
import com.vknxworks.frigatectrl.ui.theme.CtrlColors
import com.vknxworks.frigatectrl.ui.theme.pulseBackground
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import android.content.Context
import android.widget.Toast
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import com.vknxworks.frigatectrl.App
import com.vknxworks.frigatectrl.data.lock.LockVault
import com.vknxworks.frigatectrl.ui.pressScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource
import com.vknxworks.frigatectrl.R

const val PIN_MIN = LockVault.PIN_MIN
const val PIN_MAX = LockVault.PIN_MAX

/** Only class-3 ("strong") biometrics — weak face unlock can be fooled by a photo. */
fun biometricAvailable(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS


/**
 * Trips the app itself starts to another app (share sheet, browser). Coming back from them within
 * the lock delay doesn't count as leaving the app, so you don't have to unlock again.
 */
object LockTrips {
    @Volatile private var expectedAt = 0L

    fun expectReturn() { expectedAt = SystemClock.elapsedRealtime() }

    /** True (once) when the app is being left within 5 seconds of [expectReturn]. */
    fun consume(): Boolean {
        val at = expectedAt
        expectedAt = 0L
        return at > 0 && SystemClock.elapsedRealtime() - at < 5_000
    }
}

/**
 * The fingerprint prompt that is open right now, if any. Some phones drop a prompt without ever answering
 * (for example one asked for while the app was still coming back on screen). Asking again always replaces
 * it and late answers from a replaced prompt are ignored, so such a prompt can never block fingerprint
 * unlock until the app is closed.
 */
private object OpenPrompt {
    var signal: CancellationSignal? = null
    var generation = 0
}

/**
 * Shows the strong-biometric prompt for [cipher], a Keystore key from [LockVault] that only works
 * right after a real match. [onSuccess] gets the unlocked cipher, so a faked "success" can't open the app.
 * Asking while another prompt is still marked as open replaces that one.
 */
fun showBiometricPrompt(
    activity: FragmentActivity,
    title: String,
    cipher: Cipher,
    subtitle: String? = null,
    onSuccess: (Cipher) -> Unit,
) {
    // Replaces a prompt that is still marked as open; its late answer (if any) is ignored below.
    OpenPrompt.signal?.let { runCatching { it.cancel() } }
    val generation = ++OpenPrompt.generation
    val signal = CancellationSignal()
    OpenPrompt.signal = signal
    // True once, and only for the newest prompt.
    fun finish(): Boolean {
        if (generation != OpenPrompt.generation || OpenPrompt.signal !== signal) return false
        OpenPrompt.signal = null
        return true
    }
    try {
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle(title)
            .apply { if (subtitle != null) setSubtitle(subtitle) }
            .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButton(activity.getString(R.string.lock_use_pin), activity.mainExecutor) { _, _ -> finish() }
            .build()
        prompt.authenticate(
            BiometricPrompt.CryptoObject(cipher),
            signal,
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (!finish()) return
                    result.cryptoObject?.cipher?.let(onSuccess)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    finish()
                }
            },
        )
    } catch (e: Exception) {
        finish()
        throw e
    }
}

/** The phone has a screen lock (PIN, pattern or password) that can confirm it's the owner. */
fun screenLockSet(context: Context): Boolean = runCatching {
    context.getSystemService(android.app.KeyguardManager::class.java)?.isDeviceSecure == true
}.getOrDefault(true)

/**
 * The phone's own screen lock (or a strong fingerprint). Only used for "Forgot PIN?", so that resetting the
 * app lock isn't open to anyone who picks up the unlocked phone. [onResult] gets null when confirmed, or an
 * error message; cancelling calls [onCancel] instead.
 */
fun screenLockAuthenticate(activity: android.app.Activity, onCancel: () -> Unit, onResult: (String?) -> Unit) {
    // Replaces a prompt that is still marked as open; its late answer (if any) is ignored below.
    OpenPrompt.signal?.let { runCatching { it.cancel() } }
    val generation = ++OpenPrompt.generation
    val signal = android.os.CancellationSignal()
    OpenPrompt.signal = signal
    fun finish(): Boolean {
        if (generation != OpenPrompt.generation || OpenPrompt.signal !== signal) return false
        OpenPrompt.signal = null
        return true
    }
    try {
        val prompt = android.hardware.biometrics.BiometricPrompt.Builder(activity)
            .setTitle(activity.getString(R.string.lock_reset_prompt_title))
            .setSubtitle(activity.getString(R.string.lock_reset_prompt_subtitle))
            .setAllowedAuthenticators(
                android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()
        prompt.authenticate(signal, activity.mainExecutor, object : android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: android.hardware.biometrics.BiometricPrompt.AuthenticationResult) {
                if (finish()) onResult(null)
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (!finish()) return
                val cancelled = errorCode == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                    errorCode == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                if (cancelled) onCancel() else onResult(errString.toString())
            }
        })
    } catch (e: Exception) {
        if (finish()) onResult(activity.getString(R.string.lock_reset_prompt_failed))
    }
}

/**
 * Waits until the app is really back on screen: resumed, with its window focused. A fingerprint prompt asked
 * for earlier (while the app is still coming back from the background) is dropped by the system, on some
 * phones without any answer, which used to leave fingerprint unlock not working until the app was closed.
 */
suspend fun awaitOnScreen(lifecycle: Lifecycle, windowInfo: WindowInfo) {
    lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
    snapshotFlow { windowInfo.isWindowFocused }.first { it }
}

/** Turns the app lock on with [pin] (off the main thread): new vault key, login encrypted with it. */
suspend fun enableAppLock(pin: String) = withContext(Dispatchers.Default) {
    App.vault.setUp(pin)
    // The PIN counts from here on; what fails now is done at the next unlock.
    runCatching { App.prefs.sealIfNeeded() }
}

/** Turns the app lock off (after the PIN was confirmed): the login goes back to Keystore-only encryption first. */
fun disableAppLock() {
    App.prefs.turnLockOff()
}

/** Whether the app is locked. Survives rotation; a fresh process always starts locked. */
class AppLockViewModel : ViewModel() {
    val settings = App.lock
    val vault = App.vault

    /** A PIN is set (the new lock, or an old one from 3.2.x waiting to be upgraded). */
    val enabled: Boolean get() = vault.enabled || settings.legacyPinSet

    var locked by mutableStateOf(enabled)
        private set
    /** A string resource: why the last try didn't unlock. */
    var pinError by mutableStateOf<Int?>(null)
        private set
    var checking by mutableStateOf(false)
        private set
    var lockoutRemaining by mutableLongStateOf(0L)
        private set

    /**
     * Unlocked with an old PIN shorter than 6 digits (or too easy to guess): a new PIN must be
     * chosen before the app opens.
     */
    var mustChoosePin by mutableStateOf(false)
        private set

    /** The phone can't use the key behind the PIN, so no PIN opens the lock (see [LockVault.checkPinKey]). */
    var keyLost by mutableStateOf(vault.pinKeyLost)
        private set
    /** Opened with the fingerprint because of that: a PIN has to be chosen before the app shows anything. */
    var renewing by mutableStateOf(false)
        private set
    /** The fingerprint was asked for and can't open the lock either. */
    var fingerprintFailed by mutableStateOf(false)
        private set
    /** The phone's owner chose to reset a lock whose key is lost: a new PIN comes first, then the old lock goes. */
    var resetting by mutableStateOf(false)
        private set

    /** Asks the secure hardware itself, without any PIN; true when the key is lost. */
    suspend fun checkKey(): Boolean {
        if (vault.enabled) keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
        return keyLost
    }

    /** The PIN chosen after the fingerprint opened a lock whose key was lost. Throws when it couldn't be saved. */
    suspend fun renewPin(pin: String) {
        check(withContext(Dispatchers.Default) { vault.changePin(pin) }) { "locked" }
        renewing = false
        keyLost = false
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) unlock()
    }

    fun startLostReset() {
        if (keyLost) resetting = true
    }

    /**
     * The PIN chosen for that. It takes the place of the old one in one step. The server and all settings stay; a
     * password sealed with the lost lock can't be read any more, so FrigateCtrl asks for it again.
     */
    suspend fun resetLostLock(pin: String) {
        check(resetting)
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        resetting = false
        keyLost = false
        fingerprintFailed = false
        if (vault.isOpen) unlock()
    }

    /** Set once the lock screen has shown the biometric prompt, so rotation doesn't show it twice. */
    var biometricShown = false

    /** Set when the biometric key was invalidated by a newly added fingerprint; the PIN is needed. */
    var biometricInvalidated by mutableStateOf(false)

    /**
     * Goes up every time you come back to the app after really leaving it (also from picture-in-picture),
     * so the lock screen offers the fingerprint again on every return, not just once per lock.
     */
    var returns by mutableIntStateOf(0)
        private set

    private var backgroundedAt = 0L
    private var ticker: kotlinx.coroutines.Job? = null

    init {
        refreshLockout()
    }

    /** The current trip away was started by the app itself (share sheet, a link). */
    private var exemptTrip = false

    fun onBackground() {
        // Already away (picture-in-picture, then its window was closed): the first time counts.
        if (backgroundedAt != 0L) {
            if (enabled && !exemptTrip && settings.lockAfterSeconds == 0) lockNow()
            return
        }
        backgroundedAt = SystemClock.elapsedRealtime()
        // Left without choosing a PIN: closed again, and it can be done the same way next time.
        if (renewing) vault.close()
        renewing = false
        resetting = false
        // The app opened the share sheet or a link itself: that isn't leaving (unless you stay away long).
        exemptTrip = LockTrips.consume()
        if (exemptTrip) return
        // "Immediately" locks before the app is hidden, so cameras aren't visible on return and the
        // key is gone while the app is in the background.
        if (enabled && settings.lockAfterSeconds == 0) lockNow()
    }

    fun onForeground() {
        refreshLockout()
        val since = backgroundedAt
        val exempt = exemptTrip
        backgroundedAt = 0L
        exemptTrip = false
        if (since != 0L) {
            returns++
            biometricShown = false
        }
        val after = settings.lockAfterSeconds
        if (!enabled || locked || since == 0L || after < 0) return
        // A trip the app started still locks if you stay away long: after 5 minutes, or the chosen time if longer.
        val limit = if (exempt) maxOf(after * 1000L, 5 * 60_000L) else after * 1000L
        if (SystemClock.elapsedRealtime() - since >= limit) lockNow()
    }

    fun lockNow() {
        if (enabled && !locked) {
            locked = true
            biometricShown = false
            mustChoosePin = false
            PinRequests.request = null
            // Wipe the key from memory and stop everything that holds the login.
            vault.close()
            App.api.forgetSession()
        }
    }

    fun unlock() {
        pinError = null
        biometricInvalidated = false
        locked = false
        // The lock is on but the login was never encrypted with it (the app stopped half-way through turning it on).
        runCatching { App.prefs.sealIfNeeded() }
        App.api.reload()
    }

    fun submitPin(pin: String, onWrong: () -> Unit) {
        if (checking || lockoutRemaining > 0) return
        viewModelScope.launch {
            checking = true
            // Slow on purpose (it makes guessing slow too); keep it off the main thread.
            var notTried = false
            val ok = withContext(Dispatchers.Default) {
                if (vault.enabled) {
                    val result = vault.unlockWithPin(pin)
                    notTried = result == LockVault.PinResult.NotTried
                    result == LockVault.PinResult.Ok
                } else {
                    // The old lock from 3.2.x, with its own wrong-PIN counter and lockout.
                    if (settings.lockoutRemainingMs() > 0) false
                    else if (settings.checkPin(pin)) {
                        settings.failedAttempts = 0
                        if (pin.length >= PIN_MIN && !isObviousPin(pin)) upgrade(pin) else mustChoosePin = true
                        true
                    } else {
                        settings.recordWrongPin()
                        false
                    }
                }
            }
            if (ok) { checking = false; refreshLockout(); unlock(); return@launch }
            pinError = if (checkKey()) null else if (notTried) R.string.lock_no_answer else R.string.lock_wrong_pin
            checking = false
            refreshLockout()
            onWrong()
        }
    }

    /** Upgrades an old 3.2.x PIN to the new lock: new vault key, login encrypted, old hash and key gone. */
    private fun upgrade(pin: String) {
        vault.setUp(pin)
        runCatching { App.prefs.sealIfNeeded() }
        settings.clearPin()
        resetBiometricKey()
    }

    /** The mandatory new PIN after unlocking with a short old one. */
    suspend fun chooseNewPin(pin: String) {
        withContext(Dispatchers.Default) { upgrade(pin) }
        mustChoosePin = false
    }

    fun unlockWithFingerprint(cipher: Cipher) {
        when {
            !vault.unlockWithBiometric(cipher) -> fingerprintRefused()
            vault.pinKeyLost -> renewing = true
            else -> unlock()
        }
    }

    fun fingerprintRefused() {
        val lost = vault.pinKeyLost
        if (lost) fingerprintFailed = true
        pinError = when {
            lost && vault.fingerprintsChanged -> R.string.lock_lost_fingerprint_changed
            lost -> R.string.lock_lost_fingerprint_failed
            else -> R.string.lock_fingerprint_failed
        }
    }

    fun say(message: Int?) {
        pinError = message
    }

    /** Typing again clears "Wrong PIN". */
    fun clearError() {
        pinError = null
    }

    // Uses the monotonic clock, so changing the phone's time can't end it.
    private fun refreshLockout() {
        lockoutRemaining = if (vault.enabled) vault.lockoutRemaining() else settings.lockoutRemainingMs()
        if (lockoutRemaining <= 0 || ticker?.isActive == true) return
        ticker = viewModelScope.launch {
            while (true) {
                val left = if (vault.enabled) vault.lockoutRemaining() else settings.lockoutRemainingMs()
                lockoutRemaining = left
                if (left <= 0) break
                delay(500)
            }
        }
    }
}

/** Forgets the old (3.2.x) fingerprint key. */
fun resetBiometricKey() {
    runCatching { KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry("frigatectrl_biometric_unlock_key") }
}

/** The lock screen: PIN pad, fingerprint, and "Forgot PIN?" (the same look and flow as every Ctrl app). */
@Composable
fun LockScreen(vm: AppLockViewModel, onForgot: () -> Unit) {
    if (vm.renewing || vm.resetting) {
        PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_renew_title),
            intro = stringResource(if (vm.renewing) R.string.lock_renew_intro else R.string.lock_choose_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = false,
            onDone = { pin -> if (vm.renewing) vm.renewPin(pin) else vm.resetLostLock(pin) },
            onCancel = {},
        )
        return
    }
    val context = LocalContext.current
    val texts = LocalResources.current
    val activity = remember(context) { context.lockActivity() as? FragmentActivity }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    var pin by remember { mutableStateOf("") }
    var bioMessage by remember { mutableStateOf<String?>(null) }
    var confirmForgot by remember { mutableStateOf(false) }
    var askingReset by remember { mutableStateOf(false) }
    var tryPin by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf(false) }
    // Old PINs from 3.2.x could be 4 digits.
    val minLen = if (vm.vault.enabled) PIN_MIN else 4
    val savedLength = if (vm.vault.enabled) vm.vault.pinLength else vm.settings.pinLength
    // The PIN is needed after a restart and every 72 hours, like Android's own screen lock.
    // With the PIN's key lost the fingerprint is the way in, also when a PIN would be due.
    val pinDue = remember(vm.locked) { vm.vault.pinRequired() } && !vm.keyLost
    val canBio = !vm.biometricInvalidated && vm.vault.biometricEnabled && !pinDue && activity != null && biometricAvailable(context)

    val askBiometric: () -> Unit = {
        if (canBio && activity != null) runCatching {
            val cipher = vm.vault.biometricUnlockCipher()
            if (cipher == null) {
                // Fingerprints changed: the PIN is needed.
                if (vm.keyLost) vm.fingerprintRefused() else vm.biometricInvalidated = vm.vault.fingerprintsChanged
            } else {
                showBiometricPrompt(activity, texts.getString(R.string.lock_fingerprint_title), cipher, subtitle = texts.getString(R.string.lock_fingerprint_subtitle)) {
                    vm.unlockWithFingerprint(it)
                }
            }
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val windowInfo = LocalWindowInfo.current
    // Offered on every lock and every time you come back to the lock screen, once the app is really on screen.
    LaunchedEffect(vm.returns) {
        // Asked before any PIN: a phone update can make the key behind it useless. Then you choose what to do.
        val lost = vm.checkKey()
        if (vm.biometricShown) return@LaunchedEffect
        awaitOnScreen(lifecycle, windowInfo)
        if (!vm.biometricShown && !lost) { vm.biometricShown = true; askBiometric() }
    }
    // Back leaves the app rather than revealing anything underneath.
    BackHandler { activity?.moveTaskToBack(true) }

    val wrong: () -> Unit = {
        pin = ""
        // With the key still lost, back to the page that says why no PIN works.
        tryPin = false
        scope.shakePin(shake, haptics)
    }

    if (vm.keyLost && !tryPin) {
        LostKeyScreen(
            fingerprint = canBio,
            fingerprintFailed = vm.fingerprintFailed,
            error = vm.pinError?.let { stringResource(it) } ?: bioMessage,
            asking = asking,
            onFingerprint = { bioMessage = null; vm.say(null); askBiometric() },
            onAgain = {
                asking = true
                bioMessage = null
                vm.say(null)
                scope.launch {
                    if (vm.checkKey()) vm.say(R.string.lock_key_still_lost)
                    asking = false
                }
            },
            onPin = { bioMessage = null; vm.say(null); tryPin = true },
            onForgot = { confirmForgot = true },
            onReset = if (screenLockSet(context)) ({ askingReset = true }) else null,
        )
    } else PinPadScreen(
        title = stringResource(R.string.lock_locked),
        message = when {
            vm.lockoutRemaining > 0 -> lockoutText(vm.lockoutRemaining)
            vm.pinError != null -> stringResource(vm.pinError!!)
            bioMessage != null -> bioMessage!!
            vm.biometricInvalidated -> stringResource(R.string.lock_fingerprint_changed)
            !vm.vault.enabled -> stringResource(R.string.lock_legacy_pin)
            vm.vault.biometricEnabled && pinDue -> stringResource(R.string.lock_pin_due)
            else -> stringResource(R.string.lock_enter_pin)
        },
        isError = vm.pinError != null || vm.lockoutRemaining > 0 || vm.biometricInvalidated || bioMessage != null,
        pin = pin,
        shake = shake.value,
        checking = vm.checking,
        enabled = vm.lockoutRemaining == 0L && !vm.checking,
        onDigit = { d ->
            if (pin.length < PIN_MAX) {
                bioMessage = null
                vm.clearError()
                pin += d
                if (pin.length == savedLength) vm.submitPin(pin, wrong)
            }
        },
        onBackspace = { pin = pin.dropLast(1) },
        onConfirm = { if (pin.length >= minLen) vm.submitPin(pin, wrong) },
        showConfirm = pin.length >= minLen && pin.length != savedLength,
        minDots = if (vm.vault.enabled) PIN_MIN else maxOf(minLen, savedLength),
        // The fingerprint is a key on the pad now; "Forgot PIN?" stays under it.
        onFingerprint = if (canBio) askBiometric else null,
        bottom = {
            // With the PIN's key lost, "Forgot PIN?" would erase what the fingerprint can still save.
            if (vm.keyLost) TextButton(onClick = { vm.say(null); tryPin = false }) { Text(stringResource(R.string.lock_cancel), color = CtrlColors.Muted) }
            else LockScreenButtons(showFingerprint = false, onFingerprint = askBiometric, onForgot = { confirmForgot = true })
        },
    )
    if (askingReset) {
        ResetLockDialog(onDismiss = { askingReset = false }) {
            askingReset = false
            // Never without the screen lock: then nobody confirms this.
            val a = activity
            if (a != null && !a.isFinishing && !a.isDestroyed && screenLockSet(context)) {
                screenLockAuthenticate(a, onCancel = {}) { error -> if (error == null) vm.startLostReset() else bioMessage = error }
            }
        }
    }
    if (confirmForgot) {
        ForgotPinDialog(
            body = stringResource(R.string.lock_forgot_body),
            confirm = stringResource(R.string.lock_forgot_confirm),
            onDismiss = { confirmForgot = false },
        ) {
            confirmForgot = false
            val a = activity
            if (!screenLockSet(context)) {
                // No screen lock on the phone to confirm with: reset as before.
                onForgot()
            } else if (a != null && !a.isFinishing && !a.isDestroyed) {
                // Only the phone's owner may reset it: confirm with the phone's own screen lock first.
                screenLockAuthenticate(a, onCancel = {}) { error -> if (error == null) onForgot() else bioMessage = error }
            }
        }
    }
}

/** No PIN opens the lock, because the phone lost the key behind it: says so and offers what does help. */
@Composable
private fun LostKeyScreen(
    fingerprint: Boolean,
    fingerprintFailed: Boolean,
    error: String?,
    asking: Boolean,
    onFingerprint: () -> Unit,
    onAgain: () -> Unit,
    onPin: () -> Unit,
    onForgot: () -> Unit,
    /** Set when the phone has a screen lock to confirm with. */
    onReset: (() -> Unit)?,
) {
    KeepOutOfScreenshots()
    com.vknxworks.frigatectrl.GuardedWindow(sensitive = true)
    Surface(Modifier.fillMaxSize().pulseBackground(), color = Color.Transparent, contentColor = CtrlColors.Text) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LockBadge()
            Text(stringResource(R.string.lock_locked), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.lock_key_lost) + " " +
                    stringResource(
                        when {
                            fingerprint && !fingerprintFailed -> R.string.lock_key_lost_fingerprint
                            onReset != null -> R.string.lock_key_lost_reset
                            else -> R.string.lock_key_lost_forgot
                        },
                    ),
                color = CtrlColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            if (fingerprint) CtrlButton(stringResource(R.string.lock_use_fingerprint), onFingerprint, Modifier.widthIn(max = 360.dp).fillMaxWidth())
            TextButton(onClick = onAgain, enabled = !asking) { Text(stringResource(R.string.lock_try_again)) }
            TextButton(onClick = onPin) { Text(stringResource(R.string.lock_try_pin)) }
            // Only when the fingerprint doesn't do: these lose something.
            if (!fingerprint || fingerprintFailed) {
                if (onReset != null) TextButton(onClick = onReset) { Text(stringResource(R.string.lock_reset_keep)) }
                else TextButton(onClick = onForgot) { Text(stringResource(R.string.lock_forgot)) }
            }
        }
    }
}

/**
 * Shown after unlocking with an old PIN that's shorter than 6 digits or too easy to guess:
 * a new PIN has to be chosen (twice) before the app opens.
 */
@Composable
fun ChooseNewPinScreen(vm: AppLockViewModel) {
    PinSetupScreen(
        vault = vm.vault,
        title = stringResource(R.string.lock_choose_title),
        intro = stringResource(R.string.lock_migrate_intro, PIN_MIN),
        verifyCurrent = false,
        cancellable = false,
        onDone = { pin -> vm.chooseNewPin(pin) },
        onCancel = {},
    )
}

/** Turning the lock on or off, or changing the PIN, from Settings: a PIN screen on top of the app. */
@Composable
fun PinRequestScreen(request: PinRequest) {
    val vault = App.vault
    val context = LocalContext.current
    val texts = LocalResources.current
    val done = { PinRequests.request = null }
    when (request) {
        PinRequest.ENABLE -> PinSetupScreen(
            vault = vault,
            title = stringResource(R.string.lock_choose_title),
            intro = stringResource(R.string.lock_choose_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = true,
            onDone = { pin -> enableAppLock(pin); done() },
            onCancel = done,
        )
        PinRequest.CHANGE -> PinSetupScreen(
            vault = vault,
            title = stringResource(R.string.lock_change_title),
            intro = stringResource(R.string.lock_change_intro, PIN_MIN),
            verifyCurrent = true,
            cancellable = true,
            // Same key, new PIN: fingerprint unlock keeps working.
            onDone = { pin -> withContext(Dispatchers.Default) { check(vault.changePin(pin)) }; done() },
            onCancel = done,
        )
        PinRequest.DISABLE -> PinSetupScreen(
            vault = vault,
            title = stringResource(R.string.lock_disable_title),
            intro = stringResource(R.string.lock_disable_intro),
            verifyCurrent = true,
            verifyOnly = true,
            cancellable = true,
            onDone = { withContext(Dispatchers.Default) { disableAppLock() }; done() },
            onCancel = done,
        )
        // With the PIN first: an app left open must not let somebody else's finger in for good.
        PinRequest.FINGERPRINT -> PinSetupScreen(
            vault = vault,
            title = stringResource(R.string.lock_fingerprint_enable_title),
            intro = "",
            verifyCurrent = true,
            verifyOnly = true,
            cancellable = true,
            checkPin = vault::allowFingerprint,
            failed = R.string.lock_fingerprint_setup_failed,
            onDone = {
                // A fresh key each time, bound to the fingerprints the phone knows now.
                val cipher = checkNotNull(withContext(Dispatchers.Default) { vault.biometricEnrolCipher() })
                val failed = { Toast.makeText(context, R.string.lock_fingerprint_setup_failed, Toast.LENGTH_SHORT).show() }
                showBiometricPrompt(
                    checkNotNull(context.lockActivity() as? FragmentActivity), texts.getString(R.string.lock_fingerprint_enable_title), cipher,
                    subtitle = texts.getString(R.string.lock_fingerprint_enable_subtitle),
                ) { if (!vault.finishBiometricEnrol(it)) failed() }
                done()
            },
            onCancel = done,
        )
    }
}

/** The lock and PIN screens are always kept out of screenshots, recordings and casting, like sign-in. */
@Composable
internal fun KeepOutOfScreenshots() = com.vknxworks.frigatectrl.SecureWindow()
