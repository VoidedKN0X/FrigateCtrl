package com.vknxworks.frigatectrl

import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.only
import com.vknxworks.frigatectrl.ui.theme.islandSource
import com.vknxworks.frigatectrl.ui.theme.pulseBackground
import com.vknxworks.frigatectrl.ui.theme.PulseStatusBarHost
import com.vknxworks.frigatectrl.ui.theme.pulseGlow
import com.vknxworks.frigatectrl.ui.theme.LocalCtrlColors
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.vknxworks.frigatectrl.ui.components.CtrlBottomBar
import com.vknxworks.frigatectrl.ui.components.CtrlBottomBarHeight
import com.vknxworks.frigatectrl.ui.components.CtrlBottomBarMargin
import com.vknxworks.frigatectrl.ui.components.CtrlTab
import com.vknxworks.frigatectrl.ui.theme.CtrlColors
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vknxworks.frigatectrl.ui.lock.AppLockViewModel
import com.vknxworks.frigatectrl.ui.lock.ChooseNewPinScreen
import com.vknxworks.frigatectrl.ui.lock.LockScreen
import com.vknxworks.frigatectrl.ui.lock.PinRequestScreen
import com.vknxworks.frigatectrl.ui.lock.PinRequests
import com.vknxworks.frigatectrl.ui.clearImageCache
import com.vknxworks.frigatectrl.data.Clips
import com.vknxworks.frigatectrl.ui.CameraScreen
import com.vknxworks.frigatectrl.ui.PipState
import com.vknxworks.frigatectrl.ui.CamerasScreen
import com.vknxworks.frigatectrl.ui.FrigateTheme
import com.vknxworks.frigatectrl.ui.HealthScreen
import com.vknxworks.frigatectrl.ui.SettingsScreen
import com.vknxworks.frigatectrl.ui.SetupScreen
import com.vknxworks.frigatectrl.ui.YouScreen
import com.vknxworks.frigatectrl.ui.ConnectionSecurityCheck
import com.vknxworks.frigatectrl.ui.needsConnectionCheck
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.outlined.VideoLibrary
import com.vknxworks.frigatectrl.notify.AlertNotifier
import com.vknxworks.frigatectrl.notify.AlertWorker
import com.vknxworks.frigatectrl.notify.DeepLinks
import com.vknxworks.frigatectrl.notify.Push
import com.vknxworks.frigatectrl.ui.ExportPlayer
import com.vknxworks.frigatectrl.ui.ExportPlayerScreen
import com.vknxworks.frigatectrl.ui.ExportsScreen
import com.vknxworks.frigatectrl.ui.NotificationsScreen

/**
 * Whether this process has shown the app before. Opened from the recent apps after Android ended it, the app comes back
 * with its saved state: that is opening it too, turning the phone isn't.
 */
private var openedBefore = false

// FragmentActivity (a ComponentActivity) is required by the fingerprint prompt.
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.init(this)
        // Opened anew: a sign-in Frigate refused before may be sent once more.
        if (savedInstanceState == null || !openedBefore) App.api.allowSignIn()
        openedBefore = true
        // Follows the phone's dark / light setting: transparent bars over the app's own background, light icons in
        // dark mode and dark icons in light mode, edge to edge.
        val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        CtrlColors.palette = if (dark) CtrlColors.Dark else CtrlColors.Light
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        // Applied before the first frame is drawn, not only once Compose has started.
        if (App.lock.hideScreenshots) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        // Remove temporary shared clips left over from an earlier session.
        val appCtx = applicationContext
        Thread { Clips.cleanup(appCtx) }.start()
        // Alert notifications: the background check and the registration with ntfy, as they were left.
        // Never in the way of opening the app: a background-check or ntfy problem only means no alerts for now.
        if (App.prefs.isConfigured && !com.vknxworks.frigatectrl.data.Saved.unreadable) {
            // Off the main thread: starting WorkManager opens its database, which shouldn't hold up the first frame.
            Thread { runCatching { AlertWorker.schedule(appCtx) } }.start()
            runCatching { Push.start(appCtx, App.notify.enabled && App.notify.push) }
        }
        // A tapped alert notification opens that camera's History (after unlocking, if the app is locked).
        handledIntents = savedInstanceState?.getStringArrayList("handled_intents").orEmpty()
        if (savedInstanceState == null || isNewIntent(intent)) {
            markHandled(intent)
            DeepLinks.handle(this, intent)
        }
        setContent {
            // Follows the phone's dark theme without starting the page again: what was typed or open stays.
            val night = isSystemInDarkTheme()
            DisposableEffect(night) {
                val bars = if (night) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose { }
            }
            FrigateTheme {
                PulseStatusBarHost(LocalCtrlColors.current.isDark) {
                    // "Hide in screenshots" (off by default, independent of the app lock). Sign-in, the lock screen and
                    // PIN screens are always kept out of screenshots.
                    val secure = App.lock.hideScreenshots || SecureScreens.active > 0
                    // "Hide in recent apps", and always with the app lock on: a blank card instead of a snapshot.
                    val blankRecents = App.lock.hideRecents || App.vault.enabled
                    LaunchedEffect(blankRecents) { setRecentsScreenshotEnabled(!blankRecents) }
                    LaunchedEffect(secure) {
                        if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                    // Lock, PIN and confirmation screens: other apps' floating windows (chat heads, overlays) are hidden
                    // so they can't cover or fake a button. Never while the video floats in picture-in-picture.
                    val inPip = com.vknxworks.frigatectrl.ui.rememberIsInPip()
                    val hideOverlays = SecureScreens.noOverlays > 0 && !inPip
                    LaunchedEffect(hideOverlays) { runCatching { window.setHideOverlayWindows(hideOverlays) } }
                    // Lock and PIN screens: only real accessibility tools (screen readers) can read them.
                    val sensitive = SecureScreens.sensitive > 0
                    LaunchedEffect(sensitive) {
                        runCatching {
                            window.decorView.setAccessibilityDataSensitive(
                                if (sensitive) View.ACCESSIBILITY_DATA_SENSITIVE_YES else View.ACCESSIBILITY_DATA_SENSITIVE_AUTO,
                            )
                        }
                    }
                    Surface(Modifier.fillMaxSize().pulseBackground(), color = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) {
                        // Sideways, the navigation buttons and the camera cutout sit at the left or right edge: the
                        // screens keep clear of them (the background still runs edge to edge).
                        androidx.compose.foundation.layout.Box(Modifier.windowInsetsPadding(sideInsets())) { Root(this@MainActivity) }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        markHandled(intent)
        DeepLinks.handle(this, intent)
    }

    // Intents already taken, kept across process death: a task whose process Android ended in the background comes
    // back with the intent that reopened it (a notification, a shortcut, a link) as its own, and that one must be
    // taken; one taken before the process ended must not be taken twice. Only a hash of each is kept.
    private var handledIntents: List<String> = emptyList()

    private fun intentKey(i: android.content.Intent): String {
        val raw = listOf(i.action, i.dataString, i.type, i.extras?.keySet()?.sorted()?.joinToString(",") { k -> "$k=${i.extras?.get(k)}" })
            .joinToString("|")
        return java.security.MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun isNewIntent(i: android.content.Intent?): Boolean =
        i?.action != null && i.action != android.content.Intent.ACTION_MAIN && intentKey(i) !in handledIntents

    private fun markHandled(i: android.content.Intent?) {
        if (i != null) handledIntents = (handledIntents - intentKey(i) + intentKey(i)).takeLast(10)
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("handled_intents", ArrayList(handledIntents))
    }

    private val lockVm: AppLockViewModel get() = ViewModelProvider(this)[AppLockViewModel::class.java]

    // Picture-in-picture: the activity is only paused, never stopped, so the lifecycle alone never sees you
    // leave. Going home while the live view is about to float, and entering picture-in-picture, count as
    // leaving; expanding the floating window back to full screen counts as returning, with the usual lock check.
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (PipState.autoArmed && !isChangingConfigurations) lockVm.onBackground()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) lockVm.onBackground() else lockVm.onForeground()
    }
}

/** Screens that must never be captured (sign-in, the lock screen, PIN screens) bump [active] while shown. */
object SecureScreens {
    var active by androidx.compose.runtime.mutableIntStateOf(0)
    /** Lock, PIN and confirmation screens showing: other apps' floating windows are hidden while > 0. */
    var noOverlays by androidx.compose.runtime.mutableIntStateOf(0)
    /** Lock and PIN screens showing: apps that aren't accessibility tools can't read the window while > 0. */
    var sensitive by androidx.compose.runtime.mutableIntStateOf(0)
}

/** Keeps FLAG_SECURE on while the calling screen is showing, whatever the user's setting. */
@Composable
fun SecureWindow() {
    DisposableEffect(Unit) {
        SecureScreens.active++
        onDispose { SecureScreens.active-- }
    }
}

/**
 * Hides other apps' floating windows while the calling lock, PIN or confirmation screen is showing, so nothing
 * can be drawn over it to trick a tap. With [sensitive] (lock and PIN screens), apps that aren't real
 * accessibility tools also can't read the screen. Counted, so nested screens work.
 */
@Composable
fun GuardedWindow(sensitive: Boolean = false) {
    DisposableEffect(sensitive) {
        SecureScreens.noOverlays++
        if (sensitive) SecureScreens.sensitive++
        onDispose {
            SecureScreens.noOverlays--
            if (sensitive) SecureScreens.sensitive--
        }
    }
}

/** Routes: "setup", "setup-edit", "cameras", "you" (the profile picture), "settings" (from You), "camera:<name>" */
@Composable
private fun Root(activity: FragmentActivity, lockVm: AppLockViewModel = viewModel()) {
    var route by rememberSaveable { mutableStateOf(if (App.prefs.isConfigured) "cameras" else "setup") }
    var homeTab by rememberSaveable { mutableStateOf(0) }
    var securityChecked by rememberSaveable { mutableStateOf(false) }

    /** False: it couldn't be done, and the lock stays on. */
    fun logout(): Boolean {
        fun failed(text: Int = R.string.settings_unreadable_failed): Boolean {
            android.widget.Toast.makeText(activity, text, android.widget.Toast.LENGTH_LONG).show()
            return false
        }
        if (!com.vknxworks.frigatectrl.data.Saved.forgetUnreadable()) return failed()
        // Alerts were about this server: notifications off, ntfy registration and shown alerts gone.
        val ctx = activity.applicationContext
        Push.unregister(ctx)
        App.notify.clear()
        AlertWorker.schedule(ctx)
        AlertNotifier.cancelAll(ctx)
        ExportPlayer.current = null
        // Nothing from the old server stays behind: cached thumbnails and temporary clips.
        clearImageCache()
        Clips.cleanup(ctx, all = true)
        // The app lock protects the saved login; with no login left it's turned off too (it would otherwise have
        // no key to encrypt the next login with while locked). Last, so a logout that is cut off never leaves
        // anything without its lock; the next start then finishes this step (see LogOut).
        if (!App.logOut.run(eraseLogin = App.prefs::clear)) return failed(R.string.sign_in_not_deleted)
        // The login is gone all the same.
        if (App.vault.enabled) failed(R.string.lock_off_failed)
        com.vknxworks.frigatectrl.data.Saved.dropAsides()
        App.api.reload()
        route = "setup"
        return true
    }

    val inPip = com.vknxworks.frigatectrl.ui.rememberIsInPip()

    // Lock when the app goes to the background (immediately, or after the chosen delay).
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> if (!activity.isChangingConfigurations) lockVm.onBackground()
                Lifecycle.Event.ON_START -> lockVm.onForeground()
                // Also back from something that only paused the app (picture-in-picture expanded to full
                // screen, or a see-through screen such as the share sheet). Nothing happens if it never left.
                Lifecycle.Event.ON_RESUME -> if (!activity.isInPictureInPictureMode) lockVm.onForeground()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    // The settings, the server or the sign-in can't be read: nothing else until that is solved.
    if (com.vknxworks.frigatectrl.data.Saved.unreadable) {
        if (lockVm.locked) LockScreen(vm = lockVm, onForgot = { if (logout()) lockVm.unlock() })
        else com.vknxworks.frigatectrl.ui.SettingsNotice({}, { com.vknxworks.frigatectrl.data.Saved.tryAgain(activity) }) { com.vknxworks.frigatectrl.data.Saved.startOver(activity, App.vault.enabled, App.prefs::clear) }
        return
    }

    // While locked nothing else is composed, so live streams and audio stop too. Also when no login is found: damaged
    // settings look like that as well.
    // Locked as the app closes (Back, or swiped away): the window is going, so nothing new is drawn in it. The
    // app still starts locked next time.
    if (lockVm.locked && (activity.isFinishing || activity.isDestroyed)) {
        Box(Modifier.fillMaxSize().background(CtrlColors.Background).pulseGlow(LocalCtrlColors.current.isDark))
        return
    }
    if (lockVm.locked && inPip) {
        // Locked while floating: no camera, only a lock. Expanding the window shows the lock screen.
        Box(Modifier.fillMaxSize().pulseBackground(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(
                Icons.Outlined.Lock,
                stringResource(R.string.pip_locked),
                tint = CtrlColors.AccentText,
            )
        }
        return
    }
    if (lockVm.locked) {
        LockScreen(
            vm = lockVm,
            onForgot = {
                // The PIN encrypts the saved login, so forgetting it means logging out: the lock,
                // the login and everything kept from the server are wiped.
                if (logout()) lockVm.unlock()
            },
        )
        return
    }
    if (lockVm.mustChoosePin) {
        ChooseNewPinScreen(lockVm)
        return
    }

    // Only reached while unlocked: a tapped notification opens its camera's History at the alert.
    val link = DeepLinks.pending
    LaunchedEffect(link) {
        if (link != null && App.prefs.isConfigured) {
            ExportPlayer.current = null
            route = "review:${link.camera}:${link.time}"
            DeepLinks.pending = null
        }
    }
    // With the login sealed by the app lock, background checks wait while locked: catch up after unlocking.
    LaunchedEffect(Unit) {
        if (App.notify.enabled && App.vault.enabled && !App.prefs.alertsWhileLocked) AlertWorker.runNow(activity.applicationContext)
    }

    // After updating from a version that trusted any certificate (or used http without asking),
    // confirm the server's security once before anything is sent to it.
    if (!securityChecked && route != "setup" && route != "setup-edit" && needsConnectionCheck()) {
        ConnectionSecurityCheck(
            onDone = { securityChecked = true },
            onServerSettings = { securityChecked = true; route = "setup-edit" },
        )
        return
    }

    // A server from before plain http was limited to private addresses, reached at a public one: say so.
    if (route != "setup" && route != "setup-edit") com.vknxworks.frigatectrl.ui.PublicHttpWarning()

    // A server export playing full screen, in place of the tabs (they come back as they were).
    ExportPlayer.current?.let { e ->
        BackHandler { ExportPlayer.current = null }
        ExportPlayerScreen(e, onClose = { ExportPlayer.current = null })
        PinRequests.request?.let { PinRequestScreen(it) }
        return
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            // Slide deeper screens in from the right, back out to the left — with a soft fade.
            val forward = depth(targetState) >= depth(initialState)
            val dir = if (forward) 1 else -1
            (slideInHorizontally(tween(320)) { it / 5 * dir } + fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(320)) { -it / 8 * dir } + fadeOut(tween(160)))
        },
        label = "route",
    ) { r ->
        when {
            r == "setup" || r == "setup-edit" -> {
                if (r == "setup-edit") BackHandler { route = "you" }
                SetupScreen(
                    editing = r == "setup-edit",
                    onDone = { route = "cameras" },
                    onCancel = if (r == "setup-edit") ({ route = "you" }) else null,
                )
            }
            r == "cameras" -> HomeScreen(
                tab = homeTab,
                // Tapping the tab that is already showing takes its page back to the top.
                onTab = { if (it == homeTab) com.vknxworks.frigatectrl.ui.nav.TabReselect.fire(it) else homeTab = it },
                onOpen = { route = "camera:$it" },
                onYou = { route = "you" },
                onWall = { birdseye, group -> route = if (birdseye) "birdseye" else "wall:" + group.orEmpty() },
                onOpenAt = { camera, time -> route = "review:$camera:$time" },
                onFaces = { route = "faces" },
            )
            r == "birdseye" || r.startsWith("wall:") -> {
                BackHandler { route = "cameras" }
                com.vknxworks.frigatectrl.ui.WallScreen(
                    birdseye = r == "birdseye",
                    group = r.removePrefix("wall:").takeIf { r.startsWith("wall:") && it.isNotEmpty() },
                    onOpen = { route = "camera:$it" },
                    onBack = { route = "cameras" },
                )
            }
            r == "faces" -> {
                BackHandler { route = "cameras" }
                com.vknxworks.frigatectrl.ui.FacesScreen(onBack = { route = "cameras" })
            }
            r == "you" -> {
                BackHandler { route = "cameras" }
                YouScreen(
                    onBack = { route = "cameras" },
                    onSettings = { route = "settings" },
                    onServer = { route = "setup-edit" },
                    onLogout = { logout() },
                )
            }
            r == "settings" -> {
                BackHandler { route = "you" }
                SettingsScreen(onBack = { route = "you" }, onNotifications = { route = "notifications" })
            }
            r == "notifications" -> {
                BackHandler { route = "settings" }
                NotificationsScreen(onBack = { route = "settings" })
            }
            r.startsWith("camera:") -> {
                BackHandler { route = "cameras" }
                CameraScreen(camera = r.removePrefix("camera:"), onBack = { route = "cameras" })
            }
            r.startsWith("review:") -> {
                // review:<camera>:<start time>, from a notification: History at that alert.
                val rest = r.removePrefix("review:")
                val cam = rest.substringBeforeLast(':')
                val at = rest.substringAfterLast(':').toDoubleOrNull()
                BackHandler { route = "cameras" }
                CameraScreen(camera = cam, onBack = { route = "cameras" }, historyAt = at)
            }
        }
    }
    // Turning the lock on or off, or changing the PIN (from Settings, behind the profile picture), on top of the app.
    PinRequests.request?.let { PinRequestScreen(it) }
}

private fun depth(route: String): Int = when {
    route == "setup" -> 0
    route == "cameras" -> 1
    route == "you" || route == "faces" || route.startsWith("camera:") || route.startsWith("review:") ||
        route == "birdseye" || route.startsWith("wall:") -> 2
    route == "notifications" -> 4
    else -> 3 // "settings" and "setup-edit", both opened from You
}

/** Dashboard: Cameras, Exports and System health as bottom tabs. */
@Composable
private fun HomeScreen(
    tab: Int,
    onTab: (Int) -> Unit,
    onOpen: (String) -> Unit,
    onYou: () -> Unit,
    onWall: (birdseye: Boolean, group: String?) -> Unit,
    onOpenAt: (camera: String, time: Double) -> Unit,
    onFaces: () -> Unit,
) {
    // Back on the Exports or Health tab returns to Cameras first.
    if (tab != 0) BackHandler { onTab(0) }
    val camerasLabel = stringResource(R.string.tab_cameras)
    val healthLabel = stringResource(R.string.tab_health)
    val exportsLabel = stringResource(R.string.tab_exports)
    val exploreLabel = stringResource(R.string.tab_explore)
    val tabs = remember(camerasLabel, healthLabel, exportsLabel, exploreLabel) {
        listOf(
            CtrlTab(camerasLabel, Icons.Outlined.Videocam),
            CtrlTab(exploreLabel, Icons.Outlined.TravelExplore),
            CtrlTab(exportsLabel, Icons.Outlined.VideoLibrary),
            CtrlTab(healthLabel, Icons.Outlined.MonitorHeart),
        )
    }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // Lists scroll underneath the floating bar, so they only need room to clear it at the end.
    val contentBottom = navBottom + CtrlBottomBarMargin + CtrlBottomBarHeight + 8.dp

    Box(Modifier.fillMaxSize().pulseBackground()) {
        // The floating tab bar blurs what is drawn in this box.
        Box(Modifier.fillMaxSize().islandSource()) {
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "tab",
            ) { t ->
                when (t) {
                    0 -> CamerasScreen(onOpen = onOpen, onYou = onYou, onWall = onWall, bottomPadding = contentBottom)
                    1 -> com.vknxworks.frigatectrl.ui.ExploreScreen(onYou = onYou, onOpenAt = onOpenAt, onFaces = onFaces, bottomPadding = contentBottom)
                    2 -> ExportsScreen(onYou = onYou, bottomPadding = contentBottom)
                    else -> HealthScreen(onYou = onYou, bottomPadding = contentBottom)
                }
            }
        }
        CtrlBottomBar(
            tabs = tabs,
            selected = tab,
            onSelect = onTab,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = navBottom + CtrlBottomBarMargin),
        )
    }
}


/** The navigation bar and the display cutout when they sit at the left or right edge (phone on its side). */
@Composable
internal fun sideInsets(): androidx.compose.foundation.layout.WindowInsets =
    androidx.compose.foundation.layout.WindowInsets.navigationBars.union(androidx.compose.foundation.layout.WindowInsets.displayCutout)
        .only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)
