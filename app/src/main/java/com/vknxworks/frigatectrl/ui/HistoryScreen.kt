package com.vknxworks.frigatectrl.ui

import com.vknxworks.frigatectrl.ui.components.largeText
import com.vknxworks.frigatectrl.ui.components.linesAt
import com.vknxworks.frigatectrl.ui.theme.pulseBackground
import kotlinx.coroutines.coroutineScope
import android.content.res.Configuration
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.saveable.rememberSaveable
import com.vknxworks.frigatectrl.ui.components.CtrlDropdownMenuItem
import com.vknxworks.frigatectrl.ui.components.CtrlDropdownMenu
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material3.OutlinedTextField
import com.vknxworks.frigatectrl.ui.components.CtrlAlertDialog
import com.vknxworks.frigatectrl.ui.components.CtrlSwitch
import com.vknxworks.frigatectrl.ui.components.ctrlFieldColors
import kotlinx.coroutines.launch
import com.vknxworks.frigatectrl.data.Clips
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.vknxworks.frigatectrl.App
import com.vknxworks.frigatectrl.data.CameraInfo
import com.vknxworks.frigatectrl.data.RecordingSegment
import com.vknxworks.frigatectrl.data.RecordingTail
import com.vknxworks.frigatectrl.data.ReviewItem
import com.vknxworks.frigatectrl.data.ReviewedBack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor
import kotlin.math.min
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.annotation.StringRes
import com.vknxworks.frigatectrl.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.text.style.TextOverflow
import com.vknxworks.frigatectrl.ui.components.CtrlBottomSheet
import com.vknxworks.frigatectrl.ui.components.CtrlChip
import com.vknxworks.frigatectrl.ui.components.CtrlSquareButton
import com.vknxworks.frigatectrl.ui.components.CtrlStatusDot
import com.vknxworks.frigatectrl.ui.components.CtrlSubTopBar
import com.vknxworks.frigatectrl.ui.components.topDivider
import com.vknxworks.frigatectrl.ui.theme.CtrlColors
import com.vknxworks.frigatectrl.ui.theme.CtrlFonts
import com.vknxworks.frigatectrl.ui.theme.CtrlShape
import com.vknxworks.frigatectrl.ui.theme.CtrlType

/** What the timeline's recording segments were last loaded for in full (see the refresh in [HistoryScreen]). */
private class SegmentLoad {
    var camera: String? = null
    var bucket: Long? = null
    var tails = 0
}

/** After this many refreshes of only the newest part (one every 30 seconds), the whole 24 h chunk is loaded again. */
private const val TAILS_PER_FULL_LOAD = 9

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(camera: String, info: CameraInfo?, onBack: () -> Unit, startAt: Double? = null) {
    val ctx = LocalContext.current
    val texts = LocalResources.current
    val scope = rememberCoroutineScope()
    val api = App.api
    val settings = App.settings
    val cs = MaterialTheme.colorScheme
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val widthPx = with(LocalDensity.current) { LocalConfiguration.current.screenWidthDp.dp.toPx() }

    // From a notification: a few seconds before the alert started (the event pre-roll); otherwise a minute ago.
    val firstTime = remember { startAt?.let { (it - settings.eventPreroll).coerceAtMost(nowSec() - 15) } ?: (nowSec() - 60) }
    val tl = remember {
        TimelineState(firstTime, initialSpp = (settings.timelineMinutes * 60.0 / widthPx).coerceIn(MIN_SPP, MAX_SPP))
    }
    val playback = remember(camera) { Playback(ctx, camera, scope) }
    DisposableEffect(playback) { onDispose { playback.release() } }
    // Pause recordings when the app goes to the background.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { playback.pause() }

    // Start a minute back from now (recordings are written in short segments, so "now" isn't on disk yet).
    LaunchedEffect(playback) { playback.seek(firstTime, play = true) }
    ImmersiveMode(landscape)

    // ---- timeline data, loaded in 24 h chunks around the playhead ----
    var segments by remember { mutableStateOf(emptyList<RecordingSegment>()) }
    var reviews by remember { mutableStateOf(emptyList<ReviewItem>()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    val bucket by remember { derivedStateOf { floor(tl.center / 21600.0).toLong() } }
    // Which camera and 24 h chunk [segments] was loaded for in full, and how many refreshes since only asked
    // for the newest part.
    val segmentLoad = remember { SegmentLoad() }
    LaunchedEffect(bucket, refreshTick) {
        val a = bucket * 21600.0 - 43200
        val b = min(nowSec(), bucket * 21600.0 + 43200)
        // Recordings and review items are asked for at the same time.
        coroutineScope {
            launch {
                try {
                    val known = segments
                    // The same chunk as on screen: only the segments from two minutes before the newest known
                    // one are asked for and put in place of that last part. Every few minutes, and for
                    // another chunk, the whole chunk is loaded again.
                    val cut = if (segmentLoad.camera == camera && segmentLoad.bucket == bucket && segmentLoad.tails < TAILS_PER_FULL_LOAD) {
                        RecordingTail.cut(known, a)
                    } else {
                        null
                    }
                    if (cut != null) {
                        val tail = api.recordings(camera, cut, b)
                        segments = RecordingTail.merge(known, tail, cut)
                        segmentLoad.tails++
                    } else {
                        segments = api.recordings(camera, a, b)
                        segmentLoad.camera = camera
                        segmentLoad.bucket = bucket
                        segmentLoad.tails = 0
                    }
                } catch (_: Exception) {}
            }
            launch { try { reviews = api.reviews(camera, a, b) } catch (_: Exception) {} }
        }
    }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            lifecycle.awaitStarted()
            if (nowSec() - tl.center < 43200) refreshTick++
        }
    }

    // ---- keep the playhead on the player's position ----
    LaunchedEffect(playback) {
        while (true) {
            lifecycle.awaitStarted()
            if (!tl.interacting && !playback.loading && !playback.noRecording)
                playback.currentTime()?.let { tl.center = it }
            delay(80)
        }
    }
    playback.onWindowEnded = { end ->
        if (end < nowSec() - 30) playback.seek(end + 0.05, play = true) else playback.pause()
    }

    // Motion search only exists on Frigate 0.18 or newer: the button is not there on an older server.
    var motionSearchOk by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { motionSearchOk = com.vknxworks.frigatectrl.data.Frigate018.supported(runCatching { api.frigateVersion() }.getOrNull()) }
    var showMotion by rememberSaveable { mutableStateOf(false) }
    var wasPlaying by remember { mutableStateOf(false) }
    var previewTime by remember { mutableStateOf<Double?>(null) }
    // Scrub pictures from Frigate's preview clips (kept in memory while this screen is open).
    val scrubber = remember(camera) { com.vknxworks.frigatectrl.data.PreviewScrubber(api, camera) }
    DisposableEffect(scrubber) { onDispose { scrubber.release() } }
    var lastFastSeek by remember { mutableLongStateOf(0L) }

    fun seekTo(t: Double, play: Boolean) {
        val target = t.coerceAtMost(nowSec() - 15)
        tl.center = target
        playback.seek(target, play)
    }

    val onScrubStart: () -> Unit = {
        wasPlaying = playback.player.playWhenReady
        playback.pause()
    }
    val onScrub: (Double) -> Unit = { t ->
        if (playback.inWindow(t)) {
            previewTime = null
            val ms = System.currentTimeMillis()
            if (ms - lastFastSeek > 90) {
                lastFastSeek = ms
                playback.seek(t, play = false, fast = true)
            }
        } else {
            previewTime = t
        }
    }
    val onScrubEnd: (Double) -> Unit = { t ->
        previewTime = null
        seekTo(t, wasPlaying)
    }

    fun step(delta: Double) {
        val base = playback.currentTime() ?: tl.center
        seekTo(base + delta, play = playback.isPlaying)
    }

    fun jumpEvent(next: Boolean) {
        val c = tl.center
        val pre = settings.eventPreroll
        val r = if (next) reviews.firstOrNull { it.start - pre > c + 1 } else reviews.lastOrNull { it.start - pre < c - 2 }
        r?.let {
            seekTo(it.start - pre, play = true)
        }
    }

    var showEvents by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    val zoom = remember(camera) { ZoomState() }

    // ---- clip selection: start is marked, end follows the playhead ----
    var clipStart by remember { mutableStateOf<Double?>(null) }
    var clipBusy by remember { mutableStateOf(false) }
    fun runClip(start: Double, end: Double, share: Boolean) {
        if (clipBusy) return
        val a = minOf(start, end); val b = maxOf(start, end)
        if (b - a < 1) { Toast.makeText(ctx, texts.getString(R.string.clip_move_playhead), Toast.LENGTH_SHORT).show(); return }
        if (b - a > Clips.MAX_SECONDS) { Toast.makeText(ctx, texts.getString(R.string.clip_too_long), Toast.LENGTH_SHORT).show(); return }
        clipBusy = true
        Toast.makeText(ctx, texts.getString(R.string.clip_preparing), Toast.LENGTH_SHORT).show()
        scope.launch {
            try {
                if (share) Clips.share(ctx, camera, a, b)
                else {
                    val name = Clips.save(ctx, camera, a, b)
                    Toast.makeText(ctx, texts.getString(R.string.clip_saved, name), Toast.LENGTH_LONG).show()
                }
                clipStart = null
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(ctx, texts.getString(R.string.clip_failed, e.message.orEmpty()), Toast.LENGTH_LONG).show()
            } finally { clipBusy = false }
        }
    }

    // ---- server-side export of the selected range (Frigate's Exports page) ----
    var exportRange by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var exportBusy by remember { mutableStateOf(false) }
    // The export started from here, followed until it's ready.
    var watched by remember(camera) { mutableStateOf<WatchedExport?>(null) }
    fun askExport(start: Double, end: Double) {
        val a = minOf(start, end); val b = maxOf(start, end)
        if (b - a < 1) { Toast.makeText(ctx, texts.getString(R.string.clip_move_playhead), Toast.LENGTH_SHORT).show(); return }
        exportRange = a to b
    }
    fun runExport(name: String, timelapse: Boolean) {
        val (a, b) = exportRange ?: return
        if (exportBusy) return
        exportBusy = true
        scope.launch {
            try {
                val id = api.startExport(camera, a, b, name, timelapse)
                exportRange = null
                clipStart = null
                if (id != null) watched = WatchedExport(id, camera, System.currentTimeMillis() / 1000.0)
                Toast.makeText(ctx, texts.getString(R.string.export_started), Toast.LENGTH_LONG).show()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(ctx, texts.getString(R.string.export_failed, e.message.orEmpty()), Toast.LENGTH_LONG).show()
            } finally { exportBusy = false }
        }
    }

    // ---- reviewed state ----
    fun markReviewed(ids: List<String>, reviewed: Boolean) {
        if (ids.isEmpty()) return
        val set = ids.toSet()
        val before = reviews.filter { it.id in set }
        reviews = reviews.map { if (it.id in set) it.copy(reviewed = reviewed) else it }
        scope.launch {
            try { api.setReviewed(ids, reviewed) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) {
                Toast.makeText(ctx, texts.getString(R.string.update_failed, e.message.orEmpty()), Toast.LENGTH_SHORT).show()
                if (before.isEmpty()) return@launch
                reviews = ReviewedBack.undo(reviews, before, reviewed)
                // Without an answer, or refused halfway, Frigate may have changed some all the same.
                val real = try { api.reviews(camera, before.minOf { it.start } - 1, before.maxOf { it.start } + 1) }
                    catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (_: Exception) { return@launch }
                reviews = ReviewedBack.asServer(reviews, before, real)
            }
        }
    }

    // Motion search (Frigate 0.18 and newer): on top of History, which stays as it was underneath.
    if (showMotion) {
        androidx.activity.compose.BackHandler { showMotion = false }
        MotionSearchScreen(
            camera,
            onBack = { showMotion = false },
            onOpenAt = { t -> showMotion = false; seekTo(t - settings.eventPreroll, play = true) },
        )
        return
    }

    val video: @Composable (Modifier) -> Unit = { m ->
        Box(m.background(Color.Black).zoomable(zoom)) {
            PlayerSurface(playback.player, zoom)
            previewTime?.let { ScrubPreview(scrubber, it, api.snapshotAt(camera, it, 480), Modifier.fillMaxSize()) }
            if (playback.loading && previewTime == null)
                CircularProgressIndicator(Modifier.align(Alignment.Center).size(36.dp), strokeWidth = 3.dp, color = Color.White)
            if (playback.noRecording && previewTime == null)
                OverlayChip(stringResource(R.string.no_recording_here), null, Modifier.align(Alignment.Center))
            playback.error?.let {
                OverlayChip(it, Status.alert, Modifier.align(Alignment.BottomStart).padding(8.dp))
            }
            OverlayChip(
                if (playback.speed == 1f) stringResource(R.string.chip_playback) else stringResource(R.string.chip_playback_speed, speedLabel(playback.speed)),
                CtrlColors.Accent, Modifier.align(Alignment.TopStart).then(if (landscape) Modifier.statusBarsPadding() else Modifier).padding(10.dp),
            )
            if (zoom.zoomed) OverlayChip(
                stringResource(R.string.zoom_reset, "%.1f".format(zoom.scale)), null,
                Modifier.align(Alignment.TopEnd).padding(10.dp), onClick = { zoom.reset() },
            )
        }
    }

    val controls: @Composable () -> Unit = {
        watched?.let { w -> ExportWatchBar(w, onDismiss = { watched = null }) }
        clipStart?.let { start ->
            ClipBar(
                start = start, end = tl.center, busy = clipBusy,
                onCancel = { clipStart = null },
                onSave = { runClip(start, tl.center, share = false) },
                onShare = { runClip(start, tl.center, share = true) },
                onExport = { askExport(start, tl.center) },
            )
        }
        TimeReadout(
            t = tl.center, spp = tl.spp, widthPx = widthPx,
            onZoomIn = { tl.spp = (tl.spp / 2).coerceIn(MIN_SPP, MAX_SPP) },
            onZoomOut = { tl.spp = (tl.spp * 2).coerceIn(MIN_SPP, MAX_SPP) },
        )
        Surface(
            shape = CtrlShape.Field,
            color = CtrlColors.Background,
            border = BorderStroke(1.dp, CtrlColors.Outline),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            Timeline(
                state = tl, segments = segments, reviews = reviews, nowProvider = ::nowSec,
                onScrubStart = onScrubStart, onScrub = onScrub, onScrubEnd = onScrubEnd,
                hapticTicks = settings.timelineHaptics,
                selection = clipStart?.let { it to tl.center },
                modifier = Modifier.fillMaxWidth().height(92.dp),
            )
        }
        Transport(
            playing = playback.isPlaying,
            speed = playback.speed,
            onPlay = { playback.togglePlay() },
            onStep = ::step,
            onEvent = ::jumpEvent,
            onSpeed = { playback.cycleSpeed() },
        )
    }

    if (landscape) {
        Column(Modifier.fillMaxSize().pulseBackground()) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                video(Modifier.fillMaxSize())
                Row(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    VideoIconButton(Icons.Outlined.ContentCut, stringResource(R.string.make_clip)) { clipStart = if (clipStart == null) tl.center else null }
                    if (motionSearchOk) {
                        VideoIconButton(Icons.Outlined.ImageSearch, stringResource(R.string.motion_search_title)) { playback.pause(); showMotion = true }
                    }
                    VideoIconButton(Icons.Outlined.CalendarMonth, stringResource(R.string.pick_date)) { showDate = true }
                    VideoIconButton(Icons.AutoMirrored.Outlined.List, stringResource(R.string.events)) { showEvents = true }
                    VideoIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_to_live), onClick = onBack)
                }
            }
            // With large text they would leave no room for the video.
            val room = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } * 0.6f
            Column(if (largeText()) Modifier.heightIn(max = room).verticalScroll(rememberScrollState()).navigationBarsPadding() else Modifier.navigationBarsPadding()) { controls() }
        }
    } else {
        Column(Modifier.fillMaxSize().pulseBackground()) {
            // ---- compact header ----
            CtrlSubTopBar(
                title = info?.displayName ?: camera,
                onBack = onBack,
                backIcon = Icons.AutoMirrored.Outlined.ArrowBack,
                backDescription = stringResource(R.string.back_to_live),
                subtitle = {
                    Text(stringResource(R.string.history).uppercase(), style = CtrlType.Label, color = CtrlColors.Muted,
                        modifier = Modifier.padding(top = 2.dp))
                },
            ) {
                CtrlSquareButton(
                    Icons.Outlined.ContentCut, stringResource(R.string.make_clip),
                    { clipStart = if (clipStart == null) tl.center else null },
                    accent = clipStart != null,
                )
                if (motionSearchOk) {
                    CtrlSquareButton(Icons.Outlined.ImageSearch, stringResource(R.string.motion_search_title), { playback.pause(); showMotion = true })
                }
                CtrlSquareButton(Icons.Outlined.CalendarMonth, stringResource(R.string.pick_date), { showDate = true })
                CtrlSquareButton(
                    Icons.AutoMirrored.Outlined.List, stringResource(R.string.events), { showEvents = true },
                    badge = reviews.count { !it.reviewed },
                )
            }
            video(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(CtrlShape.Tile).border(1.dp, CtrlColors.Outline, CtrlShape.Tile)
            )
            // ---- bottom dock: readout, timeline, transport ----
            val dock: @Composable () -> Unit = {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp).navigationBarsPadding().padding(bottom = 12.dp)
                        .clip(CtrlShape.Hero).background(CtrlColors.Surface).border(1.dp, CtrlColors.Outline, CtrlShape.Hero)
                        .padding(top = 6.dp, bottom = 4.dp),
                ) {
                    controls()
                }
            }
            if (largeText()) {
                // It can be higher than what is left under the video, so it scrolls, with the legend below it.
                Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp)) {
                    dock()
                    Legend()
                }
            } else {
                Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) { Legend() }
                dock()
            }
        }
    }

    if (showEvents) {
        CtrlBottomSheet(onDismissRequest = { showEvents = false }) {
            EventsList(
                items = reviews.asReversed(),
                onPick = { r ->
                    showEvents = false
                    if (!r.reviewed) markReviewed(listOf(r.id), true)
                    seekTo(r.start - settings.eventPreroll, play = true)
                },
                onReviewed = { r, v -> markReviewed(listOf(r.id), v) },
                onMarkAll = { markReviewed(reviews.filter { !it.reviewed }.map { it.id }, true) },
                onClip = { r, share ->
                    runClip(r.start - settings.eventPreroll, (r.end ?: nowSec()) + 2, share)
                },
                onExport = { r ->
                    showEvents = false
                    askExport(r.start - settings.eventPreroll, (r.end ?: nowSec()) + 2)
                },
            )
        }
    }
    exportRange?.let { (a, b) ->
        ExportDialog(
            camera = info?.displayName ?: camera, start = a, end = b, busy = exportBusy,
            onDismiss = { if (!exportBusy) exportRange = null },
            onExport = ::runExport,
        )
    }
    if (showDate) {
        val todayEnd = System.currentTimeMillis()
        val dp = rememberDatePickerState(
            initialSelectedDateMillis = todayEnd,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayEnd
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            shape = CtrlShape.Hero,
            colors = DatePickerDefaults.colors(containerColor = CtrlColors.Surface),
            confirmButton = {
                TextButton({
                    showDate = false
                    dp.selectedDateMillis?.let { utc ->
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utc }
                        val local = Calendar.getInstance().apply {
                            clear()
                            set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
                        }
                        val target = min(local.timeInMillis / 1000.0, nowSec() - 1800)
                        tl.spp = (6 * 3600.0 / widthPx).coerceIn(MIN_SPP, MAX_SPP)
                        seekTo(target, play = false)
                    }
                }) { Text(stringResource(R.string.go), color = CtrlColors.AccentText) }
            },
            dismissButton = { TextButton({ showDate = false }) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
        ) { DatePicker(dp, Modifier.verticalScroll(rememberScrollState()), colors = DatePickerDefaults.colors(containerColor = CtrlColors.Surface)) }
    }
}

/** Large text on a phone held upright, where a row of buttons doesn't fit beside a text. */
@Composable
private fun largeAndNarrow(): Boolean = largeText() && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } < 600.dp

private fun speedLabel(s: Float) = if (s < 1f) "${s}×" else "${s.toInt()}×"

@Composable
private fun TimeReadout(t: Double, spp: Double, widthPx: Float, onZoomIn: () -> Unit, onZoomOut: () -> Unit) {
    val fmtDate = remember { SimpleDateFormat("EEEE d MMMM", Locale.getDefault()) }
    val fmtTime = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val d = Date((t * 1000).toLong())
    val tenths = ((t * 10).toLong() % 10)
    // Large text needs the whole width for the time, so the zoom stands below it.
    val zoom: @Composable () -> Unit = {
        Surface(shape = CtrlShape.Control, color = CtrlColors.Raised, border = BorderStroke(1.dp, CtrlColors.ControlOutline)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onZoomOut) { Icon(Icons.Outlined.ZoomOut, stringResource(R.string.zoom_timeline_out), Modifier.size(20.dp)) }
                Text(zoomLabel(spp * widthPx), style = CtrlType.Mono, color = CtrlColors.Muted)
                IconButton(onZoomIn) { Icon(Icons.Outlined.ZoomIn, stringResource(R.string.zoom_timeline_in), Modifier.size(20.dp)) }
            }
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(fmtDate.format(d).uppercase(), color = CtrlColors.Muted, style = CtrlType.Label)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(fmtTime.format(d), fontFamily = CtrlFonts.Mono, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp, maxLines = 1)
                Text(".$tenths", fontFamily = CtrlFonts.Mono, fontSize = 18.sp, color = CtrlColors.Muted,
                    modifier = Modifier.padding(bottom = 3.dp))
            }
        }
        if (!largeAndNarrow()) zoom()
    }
    if (largeAndNarrow()) Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 6.dp), Arrangement.End) { zoom() }
}

/** Human label for how much time the timeline currently spans. */
private fun zoomLabel(spanSec: Double): String = when {
    spanSec < 120 -> "${spanSec.toInt()} s"
    spanSec < 7200 -> "${(spanSec / 60).toInt()} min"
    else -> "${"%.1f".format(Locale.getDefault(), spanSec / 3600)} h"
}

@Composable
private fun Transport(
    playing: Boolean,
    speed: Float,
    onPlay: () -> Unit,
    onStep: (Double) -> Unit,
    onEvent: (Boolean) -> Unit,
    onSpeed: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        val speedButton: @Composable () -> Unit = {
            FilledTonalButton(
                onSpeed, contentPadding = PaddingValues(horizontal = 14.dp), shape = CtrlShape.Control,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = CtrlColors.Accent, contentColor = CtrlColors.OnAccent),
                modifier = Modifier.heightIn(min = 36.dp),
            ) {
                Text(speedLabel(speed), fontFamily = CtrlFonts.Mono, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
            }
        }
        val playButton: @Composable () -> Unit = {
            FilledIconButton(
                onPlay, Modifier.size(64.dp), shape = RoundedCornerShape(22.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = CtrlColors.Accent, contentColor = CtrlColors.OnAccent),
            ) {
                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, stringResource(if (playing) R.string.pause else R.string.play),
                    modifier = Modifier.size(30.dp))
            }
        }
        if (largeAndNarrow()) {
            // Large text on a phone held upright: the steps don't fit beside the other buttons.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton({ onEvent(false) }) { Icon(Icons.Outlined.SkipPrevious, stringResource(R.string.previous_event)) }
                playButton()
                speedButton()
                IconButton({ onEvent(true) }) { Icon(Icons.Outlined.SkipNext, stringResource(R.string.next_event)) }
            }
            for (outlined in listOf(false, true)) FlowRow(
                Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val steps = if (outlined) listOf("−30s" to -30.0, "−0.1s" to -0.1, "+0.1s" to 0.1, "+30s" to 30.0) else listOf("−10s" to -10.0, "−1s" to -1.0, "+1s" to 1.0, "+10s" to 10.0)
                steps.forEach { (label, by) -> StepButton(label, outlined) { onStep(by) } }
            }
            return@Column
        }
        Row(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton({ onEvent(false) }) { Icon(Icons.Outlined.SkipPrevious, stringResource(R.string.previous_event)) }
            StepButton("−10s") { onStep(-10.0) }
            StepButton("−1s") { onStep(-1.0) }
            playButton()
            StepButton("+1s") { onStep(1.0) }
            StepButton("+10s") { onStep(10.0) }
            IconButton({ onEvent(true) }) { Icon(Icons.Outlined.SkipNext, stringResource(R.string.next_event)) }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton("−30s", outlined = true) { onStep(-30.0) }
            StepButton("−0.1s", outlined = true) { onStep(-0.1) }
            speedButton()
            StepButton("+0.1s", outlined = true) { onStep(0.1) }
            StepButton("+30s", outlined = true) { onStep(30.0) }
        }
    }
}

@Composable
private fun StepButton(label: String, outlined: Boolean = false, onClick: () -> Unit) {
    val pad = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    if (outlined) {
        OutlinedButton(
            onClick, contentPadding = pad, modifier = Modifier.heightIn(min = 36.dp), shape = CtrlShape.Control,
            border = BorderStroke(1.dp, CtrlColors.ControlOutline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CtrlColors.Muted),
        ) {
            Text(label, fontSize = 12.sp, fontFamily = CtrlFonts.Mono, maxLines = 1)
        }
    } else {
        FilledTonalButton(
            onClick, contentPadding = pad, modifier = Modifier.heightIn(min = 40.dp), shape = CtrlShape.Control,
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = CtrlColors.Raised, contentColor = CtrlColors.Text),
        ) {
            Text(label, fontSize = 13.sp, fontFamily = CtrlFonts.Mono, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun Legend() {
    val st = Status
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LegendDot(st.recording, stringResource(R.string.toggle_record))
        LegendDot(st.motion, stringResource(R.string.legend_motion))
        LegendDot(st.detection, stringResource(R.string.legend_detection))
        LegendDot(st.alert, stringResource(R.string.legend_alert))
    }
    Text(
        stringResource(R.string.timeline_help),
        color = CtrlColors.Muted, style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}

@Composable
private fun LegendDot(c: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(c))
        Text(label.uppercase(), color = CtrlColors.Muted, style = CtrlType.Label,
            modifier = Modifier.padding(start = 6.dp))
    }
}

private enum class EventFilter(@StringRes val label: Int) { All(R.string.filter_all), Unreviewed(R.string.filter_unreviewed), Alerts(R.string.filter_alerts) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventsList(
    items: List<ReviewItem>,
    onPick: (ReviewItem) -> Unit,
    onReviewed: (ReviewItem, Boolean) -> Unit,
    onMarkAll: () -> Unit,
    onClip: (ReviewItem, share: Boolean) -> Unit,
    onExport: (ReviewItem) -> Unit,
) {
    val st = Status
    val fmt = remember { SimpleDateFormat("EEE HH:mm:ss", Locale.getDefault()) }
    var filter by rememberSaveable { mutableStateOf(EventFilter.All) }
    val shown = items.filter {
        when (filter) {
            EventFilter.All -> true
            EventFilter.Unreviewed -> !it.reviewed
            EventFilter.Alerts -> it.isAlert
        }
    }
    val unseen = items.count { !it.reviewed }

    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.events), style = MaterialTheme.typography.titleLarge)
            Text(
                if (unseen > 0) pluralStringResource(R.plurals.events_unreviewed, unseen, unseen) else stringResource(R.string.events_all_caught_up),
                style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted,
            )
        }
        if (unseen > 0) TextButton(onMarkAll) {
            Icon(Icons.Outlined.DoneAll, null, Modifier.size(18.dp), tint = CtrlColors.AccentText)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.mark_all), color = CtrlColors.AccentText)
        }
    }
    FlowRow(
        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EventFilter.entries.forEach { f ->
            CtrlChip(stringResource(f.label), filter == f, { filter = f })
        }
    }
    if (shown.isEmpty()) {
        Text(
            stringResource(if (filter == EventFilter.Unreviewed) R.string.events_none_unreviewed else R.string.events_none),
            color = CtrlColors.Muted, modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
        )
        return
    }
    LazyColumn(Modifier.fillMaxWidth().height(540.dp)) {
        items(shown, key = { it.id }) { r ->
            // Asked many times during one swipe, and the state keeps the first of these functions: so the row as it is now,
            // and one change per swipe, until the row is back in its place.
            val shownNow by rememberUpdatedState(r)
            val change by rememberUpdatedState(onReviewed)
            val done = remember { booleanArrayOf(false) }
            val dismiss = rememberSwipeToDismissBoxState(
                confirmValueChange = { v ->
                    if (v == SwipeToDismissBoxValue.StartToEnd && !done[0]) {
                        done[0] = true
                        change(shownNow, !shownNow.reviewed)
                    }
                    false // snap back; the row just changes style
                },
            )
            LaunchedEffect(dismiss) {
                snapshotFlow { runCatching { dismiss.requireOffset() }.getOrDefault(0f) }.collect { if (it == 0f) done[0] = false }
            }
            SwipeToDismissBox(
                state = dismiss,
                enableDismissFromEndToStart = false,
                backgroundContent = {
                    Row(
                        Modifier.fillMaxSize().background(CtrlColors.Accent).padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (r.reviewed) Icons.Outlined.MarkEmailUnread else Icons.Outlined.DoneAll, null,
                            tint = CtrlColors.OnAccent,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(if (r.reviewed) R.string.mark_unreviewed else R.string.mark_reviewed), color = CtrlColors.OnAccent, fontWeight = FontWeight.SemiBold)
                    }
                },
                modifier = Modifier.animateItem(),
            ) {
                var menu by remember { mutableStateOf(false) }
                val dur = r.end?.let { "${(it - r.start).toInt()} s" } ?: stringResource(R.string.event_ongoing)
                val dotColor = if (r.isAlert) st.alert else st.detection
                Row(
                    Modifier.fillMaxWidth().background(CtrlColors.Surface).padding(horizontal = 16.dp)
                        .topDivider().clickable { onPick(r) }.heightIn(min = 72.dp).padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.width(104.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp))
                            .background(CtrlColors.Raised)
                    ) {
                        r.thumbPath?.let {
                            RemoteImage(
                                App.api.url(it),
                                Modifier.fillMaxSize().graphicsLayer { alpha = if (r.reviewed) 0.5f else 1f },
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            r.labels.joinToString(", ").ifBlank { r.severity }.replaceFirstChar { it.uppercase() },
                            fontSize = 16.sp,
                            fontWeight = if (r.reviewed) FontWeight.Normal else FontWeight.Medium,
                            color = if (r.reviewed) CtrlColors.Muted else CtrlColors.Text,
                            maxLines = linesAt(1), overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(R.string.event_time_duration, fmt.format(Date((r.start * 1000).toLong())), dur),
                            style = CtrlType.Mono, fontSize = 11.sp, color = CtrlColors.Muted, maxLines = linesAt(1), overflow = TextOverflow.Ellipsis,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CtrlStatusDot(if (r.reviewed) CtrlColors.Inactive else dotColor)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                (if (r.isAlert) stringResource(R.string.legend_alert) else stringResource(R.string.legend_detection)).uppercase(),
                                style = CtrlType.Label, fontSize = 10.sp,
                                color = if (r.reviewed) CtrlColors.Inactive else dotColor,
                            )
                        }
                    }
                    Box {
                        IconButton({ menu = true }) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.more), tint = CtrlColors.Muted) }
                        CtrlDropdownMenu(
                            menu, { menu = false },
                        ) {
                            CtrlDropdownMenuItem(
                                text = { Text(stringResource(if (r.reviewed) R.string.mark_unreviewed else R.string.mark_reviewed)) },
                                leadingIcon = { Icon(if (r.reviewed) Icons.Outlined.MarkEmailUnread else Icons.Outlined.DoneAll, null) },
                                onClick = { menu = false; onReviewed(r, !r.reviewed) },
                            )
                            CtrlDropdownMenuItem(
                                text = { Text(stringResource(R.string.clip_save)) },
                                leadingIcon = { Icon(Icons.Outlined.Download, null) },
                                onClick = { menu = false; onClip(r, false) },
                            )
                            CtrlDropdownMenuItem(
                                text = { Text(stringResource(R.string.clip_share)) },
                                leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                onClick = { menu = false; onClip(r, true) },
                            )
                            CtrlDropdownMenuItem(
                                text = { Text(stringResource(R.string.export_on_server)) },
                                leadingIcon = { Icon(Icons.Outlined.CloudUpload, null) },
                                onClick = { menu = false; onExport(r) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Shown above the timeline while a clip is being selected. */
@Composable
private fun ClipBar(
    start: Double,
    end: Double,
    busy: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val a = minOf(start, end); val b = maxOf(start, end)
    val len = (b - a).toInt()
    Surface(
        shape = CtrlShape.Field,
        color = CtrlColors.Accent,
        contentColor = CtrlColors.OnAccent,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
    ) {
        val buttons: @Composable () -> Unit = {
            if (busy) CircularProgressIndicator(Modifier.size(22.dp).padding(end = 8.dp), strokeWidth = 2.dp, color = CtrlColors.OnAccent)
            else {
                IconButton(onSave) { Icon(Icons.Outlined.Download, stringResource(R.string.save_to_gallery)) }
                IconButton(onShare) { Icon(Icons.Outlined.Share, stringResource(R.string.share)) }
                IconButton(onExport) { Icon(Icons.Outlined.CloudUpload, stringResource(R.string.export_on_server)) }
            }
            IconButton(onCancel) { Icon(Icons.Outlined.Close, stringResource(R.string.clip_cancel)) }
        }
        Column {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.clip_length, len / 60, len % 60), fontWeight = FontWeight.Bold)
                Text(
                    if (len < 1) stringResource(R.string.clip_scrub_to_end) else "${fmt.format(Date((a * 1000).toLong()))} → ${fmt.format(Date((b * 1000).toLong()))}",
                    style = CtrlType.Mono,
                )
            }
            if (!largeAndNarrow()) buttons()
        }
        if (largeAndNarrow()) Row(Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 6.dp), Arrangement.End, Alignment.CenterVertically) { buttons() }
        }
    }
}

/**
 * The picture shown while scrubbing outside the loaded window: a frame from Frigate's preview clips, which
 * follows the finger almost at once. When Frigate has no preview for that moment (previews off, or pruned),
 * it falls back to asking the server for a frame of the recording at [fallbackUrl], which is slower.
 */
@Composable
private fun ScrubPreview(scrubber: com.vknxworks.frigatectrl.data.PreviewScrubber, time: Double, fallbackUrl: String, modifier: Modifier) {
    var bmp by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(time) {
        delay(40) // skip positions the finger only passes through
        val frame = runCatching { scrubber.frameAt(time) }.getOrNull()
        if (frame != null) {
            bmp = frame.asImageBitmap()
        } else {
            delay(100)
            loadBitmap(fallbackUrl)?.let { bmp = it }
        }
    }
    bmp?.let { Image(it, null, modifier.background(Color.Black), contentScale = ContentScale.Fit) }
}

/** Name and speed of a new server export of [start]..[end]. */
@Composable
private fun ExportDialog(
    camera: String,
    start: Double,
    end: Double,
    busy: Boolean,
    onDismiss: () -> Unit,
    onExport: (name: String, timelapse: Boolean) -> Unit,
) {
    val fmt = remember { SimpleDateFormat("d MMM HH:mm:ss", Locale.getDefault()) }
    var name by rememberSaveable { mutableStateOf("") }
    var timelapse by rememberSaveable { mutableStateOf(false) }
    val len = (end - start).toLong()
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.CloudUpload, null) },
        title = { Text(stringResource(R.string.export_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.export_intro))
                Text(
                    stringResource(
                        R.string.export_range, camera, fmt.format(Date((start * 1000).toLong())),
                        fmt.format(Date((end * 1000).toLong())), len / 60, len % 60,
                    ),
                    style = CtrlType.Mono, color = CtrlColors.Text,
                )
                OutlinedTextField(
                    value = name, onValueChange = { name = it.take(100) },
                    label = { Text(stringResource(R.string.export_name)) },
                    placeholder = { Text(stringResource(R.string.export_name_hint)) },
                    singleLine = true, shape = CtrlShape.Field, colors = ctrlFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.export_timelapse), color = CtrlColors.Text)
                        Text(stringResource(R.string.export_timelapse_subtitle), style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.width(12.dp))
                    CtrlSwitch(timelapse, { timelapse = it })
                }
            }
        },
        confirmButton = {
            TextButton({ onExport(name.trim(), timelapse) }, enabled = !busy) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = CtrlColors.AccentText)
                else Text(stringResource(R.string.export_start), color = CtrlColors.AccentText)
            }
        },
        dismissButton = { TextButton(onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
    )
}
