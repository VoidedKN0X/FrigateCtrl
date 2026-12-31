@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vknxworks.frigatectrl.ui.components
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.frigatectrl.ui.theme.islandToggle
import com.vknxworks.frigatectrl.ui.theme.islandTrack
import com.vknxworks.frigatectrl.ui.theme.islandBar
import com.vknxworks.frigatectrl.ui.theme.islandInset
import com.vknxworks.frigatectrl.ui.theme.glass

import androidx.compose.ui.draw.shadow
import com.vknxworks.frigatectrl.ui.theme.PulseColors
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.ui.unit.DpOffset
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vknxworks.frigatectrl.ui.theme.CtrlColors
import com.vknxworks.frigatectrl.ui.theme.CtrlFonts
import com.vknxworks.frigatectrl.ui.theme.CtrlShape
import com.vknxworks.frigatectrl.ui.theme.CtrlType

// The shared Ctrl / Signal building blocks: top bars, cards, list rows, the floating bottom bar,
// switches, buttons, chips, progress bars, dialogs and sheets.

/** A 1 dp line along the top edge: list rows are separated this way. */
fun Modifier.topDivider(color: Color = CtrlColors.Divider): Modifier = drawBehind {
    drawLine(color, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
}

/** True with large text, where a name and its value no longer fit beside each other. */
@Composable
fun largeText(): Boolean = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f

/** How many lines a text may take: [normal], and more with large text, where one line shows only its beginning. */
@Composable
fun linesAt(normal: Int): Int = if (largeText()) normal + 2 else normal

/** Mono, upper-case section label ("PRIVACY", "CAMERAS · 4"). */
@Composable
fun CtrlSectionLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text.uppercase(), style = CtrlType.Label, color = color, modifier = modifier, maxLines = linesAt(1), overflow = TextOverflow.Ellipsis)
}

/** "FRIGATE/CTRL" with the slash in the accent colour. */
@Composable
fun CtrlWordmark(name: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(name.lowercase().replaceFirstChar { it.uppercase() } + "Ctrl", modifier = modifier, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** The 8 dp square status dot. */
@Composable
fun CtrlStatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(RoundedCornerShape(size / 4)).background(color))
}

/**
 * The 44 dp profile picture: a rounded square with the login's initial (or a person icon), and a small
 * accent square at the bottom right while connected. Tapping it opens the profile / settings.
 */
@Composable
fun CtrlAvatar(
    initial: String?,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    connected: Boolean = false,
) {
    Box(modifier.size(44.dp)) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CtrlShape.Control)
                .background(CtrlColors.Surface)
                .border(1.dp, CtrlColors.ControlOutline, CtrlShape.Control)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            if (initial == null) Icon(Icons.Outlined.Person, null, Modifier.size(20.dp), tint = CtrlColors.Text)
            else Text(initial, fontFamily = CtrlFonts.Grotesk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = CtrlColors.Text)
        }
        if (connected) {
            Box(
                Modifier.align(Alignment.BottomEnd).offset(4.dp, 4.dp).size(14.dp)
                    .clip(RoundedCornerShape(5.dp)).background(CtrlColors.Background).padding(2.dp)
                    .clip(RoundedCornerShape(3.dp)).background(CtrlColors.Accent)
            )
        }
    }
}

/** Top bar of the main tabs: wordmark on the left, the profile picture on the right. No colour fill. */
@Composable
fun CtrlTopBar(name: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CtrlWordmark(name, Modifier.weight(1f))
        trailing()
    }
}

/** The 44 dp square button used for back, close and header actions. [accent] fills it with the accent. */
@Composable
fun CtrlSquareButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    tint: Color = if (accent) CtrlColors.OnAccent else CtrlColors.Text,
    enabled: Boolean = true,
    badge: Int? = null,
) {
    Box(modifier.size(44.dp)) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CtrlShape.Control)
                .background(if (accent) CtrlColors.Accent else CtrlColors.Surface)
                .then(if (accent) Modifier else Modifier.border(1.dp, CtrlColors.ControlOutline, CtrlShape.Control))
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .alpha(if (enabled) 1f else 0.4f),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription, Modifier.size(20.dp), tint = tint) }
        if (badge != null && badge > 0) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(6.dp, (-6).dp).heightIn(min = 18.dp).widthIn(min = 18.dp)
                    .clip(RoundedCornerShape(percent = 50)).background(CtrlColors.Accent).padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${badge.coerceAtMost(99)}", color = CtrlColors.OnAccent,
                    fontFamily = CtrlFonts.Mono, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/**
 * Top bar of a detail screen: a square back button and the title in the system font, an optional
 * line under it, and actions on the right.
 */
@Composable
fun CtrlSubTopBar(
    title: String,
    onBack: () -> Unit,
    backIcon: ImageVector,
    backDescription: String,
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CtrlSquareButton(backIcon, backDescription, onBack)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = CtrlColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            subtitle?.invoke()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Secondary card: surface fill, 1 dp border, 22 dp corners. */
@Composable
fun CtrlCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    spacing: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .glass()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding).islandInset(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/**
 * The hero card: the one most important thing on a main screen. Accent fill, dark content,
 * a mono label row on top and (usually) a giant number below.
 */
@Composable
fun CtrlHeroCard(
    label: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) {
        Column(
            modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    label, style = CtrlType.Label, fontWeight = FontWeight.SemiBold, color = CtrlColors.Text,
                    modifier = Modifier.weight(1f), maxLines = linesAt(1), overflow = TextOverflow.Ellipsis,
                )
                if (trailingLabel != null) Text(
                    trailingLabel, style = CtrlType.Label, fontWeight = FontWeight.SemiBold,
                    color = CtrlColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            content()
        }
    }
}

/**
 * A plain list row, at least 52 dp tall, with a 1 dp divider on top: muted mono meta on the left,
 * the title, and a mono status with a square dot on the right (accent when [active]).
 */
@Composable
fun CtrlListRow(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    subtitle: String? = null,
    status: String? = null,
    statusColor: Color = CtrlColors.AccentText,
    showDot: Boolean = status != null,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (divider) Modifier.topDivider() else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        leading?.invoke()
        if (meta != null) Text(meta, style = CtrlType.Mono, color = CtrlColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = CtrlFonts.Grotesk, color = CtrlColors.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = CtrlType.Mono, fontSize = 11.sp, color = CtrlColors.Muted, maxLines = linesAt(2), overflow = TextOverflow.Ellipsis)
        }
        if (status != null) Text(status, style = CtrlType.Label, letterSpacing = 0.1.sp, color = statusColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (showDot) CtrlStatusDot(statusColor)
        trailing?.invoke()
    }
}

/**
 * Rounded-rectangle switch, 52 × 32 dp: accent track with a dark knob when on, grey when off.
 * Announced as a switch to accessibility services.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val knobX by animateDpAsState(if (checked) 20.dp else 0.dp, animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium), label = "knob")
    val track by animateColorAsState(if (checked) CtrlColors.Accent else CtrlColors.SwitchTrackOff, label = "track")
    val knob by animateColorAsState(if (checked) Color.White else CtrlColors.SwitchKnobOff, label = "knobColor")
    Box(
        modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(RoundedCornerShape(percent = 50))
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = islandToggle(onCheckedChange))
            .alpha(if (enabled) 1f else 0.4f)
            .islandTrack(checked, track)
            .padding(4.dp),
    ) {
        Box(Modifier.offset(x = knobX).size(24.dp).clip(RoundedCornerShape(percent = 50)).background(knob))
    }
}

/** Primary button: accent fill, dark text, 56 dp tall by default. */
@Composable
fun CtrlButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    containerColor: Color = PulseColors.Strong,
    contentColor: Color = PulseColors.OnStrong,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CtrlShape.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Inactive,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier.height(height),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = contentColor)
        } else {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, fontFamily = CtrlFonts.Grotesk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Secondary button: surface fill and a 1 dp border. */
@Composable
fun CtrlSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CtrlShape.Control,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CtrlColors.Surface, contentColor = CtrlColors.Text),
        border = BorderStroke(1.dp, CtrlColors.ControlOutline),
        contentPadding = contentPadding,
        modifier = modifier,
        content = content,
    )
}

/** Filter / preset chip: 36 dp tall rounded rectangle, accent when selected. */
@Composable
fun CtrlChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) PulseColors.Strong else CtrlColors.Surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, CtrlColors.ControlOutline, shape))
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val fg = if (selected) PulseColors.OnStrong else CtrlColors.Text
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp), tint = fg)
            Spacer(Modifier.width(6.dp))
        }
        Text(label, color = fg, fontFamily = CtrlFonts.Grotesk, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** 6 dp progress bar: white fill (accent for the primary metric) on a dark track. */
@Composable
fun CtrlProgress(fraction: Float, modifier: Modifier = Modifier, color: Color = CtrlColors.ProgressFill) {
    Box(modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(percent = 50)).background(CtrlColors.ProgressTrack)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(color))
    }
}

/** One destination of [CtrlBottomBar]. */
data class CtrlTab(val label: String, val icon: ImageVector)

/** Height of the floating bottom bar, so screens can leave room for it. */
val CtrlBottomBarHeight: Dp = 64.dp

/** Distance between the floating bottom bar and the bottom of the screen (above the navigation bar). */
val CtrlBottomBarMargin: Dp = 12.dp

/**
 * Floating bottom navigation: 64 dp tall, 22 dp corners, translucent surface and a 1 dp border.
 * The selected tab is an accent rounded rectangle with its icon and label; the others are icons only.
 */
@Composable
fun CtrlBottomBar(tabs: List<CtrlTab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    // Pulse: a floating pill only as wide as its tabs, centred, translucent, with a soft shadow.
    Box(modifier.fillMaxWidth().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .shadow(24.dp, RoundedCornerShape(percent = 50), ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.4f))
                .height(60.dp)
                .clip(RoundedCornerShape(percent = 50))
                .islandBar()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEachIndexed { i, tab ->
                val isSel = i == selected
                val shape = RoundedCornerShape(percent = 50)
                // The selected tab's label gives way first (big fonts, display size, long translations): the other
                // tabs keep their 48 dp and are never squeezed out of the bar.
                var labelFits by remember(tab.label) { mutableStateOf(true) }
                Row(
                    (if (isSel) Modifier.weight(1f, fill = false) else Modifier)
                        .height(48.dp)
                        .then(if (isSel) Modifier else Modifier.width(48.dp))
                        .clip(shape)
                        .background(if (isSel) PulseColors.TabFill else Color.Transparent)
                        .selectable(selected = isSel, role = Role.Tab) {
                            if (!isSel) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(i)
                        }
                        .animateContentSize()
                        .padding(horizontal = if (isSel) 18.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        tab.icon, if (isSel && labelFits) null else tab.label,
                        Modifier.size(if (isSel) 18.dp else 20.dp),
                        tint = if (isSel) PulseColors.TabInk else CtrlColors.Muted,
                    )
                    // The label only when it fits whole (a cut-off "Ex…" helps nobody); the icon keeps the name for TalkBack.
                    if (isSel && labelFits) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tab.label, color = PulseColors.TabInk, fontFamily = CtrlFonts.Grotesk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                            softWrap = false, overflow = TextOverflow.Clip, onTextLayout = { if (it.hasVisualOverflow) labelFits = false },
                        )
                    }
                }
            }
        }
    }
}

/** Dialog in the series style: surface fill, 26 dp corners, 1 dp border. */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    // In a low window (a phone on its side) icon, title and text scroll together: with large text the title alone left no room for the text.
    val low = text != null && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < 480.dp
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
        modifier = (if (low) Modifier.padding(horizontal = 16.dp) else Modifier).border(1.dp, CtrlColors.Outline, CtrlShape.Hero),
        // Wider on a low screen: more of the text is in sight, and a button's words stay together.
        properties = DialogProperties(usePlatformDefaultWidth = !low),
        icon = icon.takeUnless { low },
        title = title.takeUnless { low },
        text = if (low) ({ AllScrolls(icon, title, text) }) else text,
        shape = CtrlShape.Hero,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
    )
}

@Composable
private fun AllScrolls(icon: (@Composable () -> Unit)?, title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = if (icon != null) Alignment.CenterHorizontally else Alignment.Start) {
        icon?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.AccentText, it) }
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // A part of the text that scrolls by itself needs a limit here. A list longer than this one scrolls by itself.
        Box(Modifier.heightIn(max = 4000.dp)) { text?.invoke() }
    }
}

/**
 * Bottom sheet in the series style: surface fill and 26 dp top corners, no outline (the scrim sets it
 * apart). Don't pass a border modifier: ModalBottomSheet applies `modifier` before its own offset, so a
 * border would be drawn in the wrong place.
 */
@Composable
fun CtrlBottomSheet(onDismissRequest: () -> Unit, fullHeight: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        // [fullHeight]: open at the height of the content right away, for sheets whose buttons would start below the fold.
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = fullHeight),
        shape = CtrlShape.Sheet,
        containerColor = CtrlColors.Surface,
        contentColor = CtrlColors.Text,
        tonalElevation = 0.dp,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CtrlColors.ControlOutline) },
        content = content,
    )
}

/** Text field colours: surface fill, 1 dp border that turns accent with the cursor when focused. */
@Composable
fun ctrlFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CtrlColors.Surface,
    unfocusedContainerColor = CtrlColors.Surface,
    disabledContainerColor = CtrlColors.Surface,
    focusedBorderColor = CtrlColors.AccentText,
    unfocusedBorderColor = CtrlColors.ControlOutline,
    cursorColor = CtrlColors.AccentText,
    focusedLabelColor = CtrlColors.AccentText,
    unfocusedLabelColor = CtrlColors.Muted,
    focusedLeadingIconColor = CtrlColors.AccentText,
    unfocusedLeadingIconColor = CtrlColors.Muted,
    focusedTrailingIconColor = CtrlColors.Text,
    unfocusedTrailingIconColor = CtrlColors.Muted,
)

/**
 * Popup menu in the series style: flat surface, 16 dp corners, 1 dp card border and no shadow or tonal
 * tint (Material's shadow shows as a grey box around the popup). Colours follow the current palette.
 */
@Composable
fun CtrlDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        shape = RoundedCornerShape(16.dp),
        containerColor = CtrlColors.Surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, CtrlColors.Outline),
        content = content,
    )
}

/** Menu item colours: text in the palette's text colour, icons muted, disabled items in the disabled grey. */
@Composable
fun ctrlMenuItemColors(): MenuItemColors = MenuDefaults.itemColors(
    textColor = CtrlColors.Text,
    leadingIconColor = CtrlColors.Muted,
    trailingIconColor = CtrlColors.Muted,
    disabledTextColor = CtrlColors.Inactive,
    disabledLeadingIconColor = CtrlColors.Inactive,
    disabledTrailingIconColor = CtrlColors.Inactive,
)

/** A [CtrlDropdownMenu] row with the series item colours. */
@Composable
fun CtrlDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    DropdownMenuItem(
        text = text,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        enabled = enabled,
        colors = ctrlMenuItemColors(),
    )
}
