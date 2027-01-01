package com.vknxworks.printctrl.ui.components
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import com.vknxworks.printctrl.ui.theme.glass

import androidx.compose.foundation.shape.RoundedCornerShape
import com.vknxworks.printctrl.ui.theme.PulseColors
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vknxworks.printctrl.R
import com.vknxworks.printctrl.ui.nav.LocalNavigator
import com.vknxworks.printctrl.ui.theme.CardBorder
import com.vknxworks.printctrl.ui.theme.CtrlColors
import com.vknxworks.printctrl.ui.theme.CtrlShapes
import com.vknxworks.printctrl.ui.theme.CtrlType
import com.vknxworks.printctrl.ui.theme.Gutter
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.Window
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import java.util.WeakHashMap

// ---------- Top bars ----------

/** Top bar for pushed screens: square back button and the title in the system font. */
@Composable
fun ScreenTopBar(
    title: String,
    showBack: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.background,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val nav = LocalNavigator.current
    CtrlSubBar(title, showBack = showBack, onBack = nav::back, containerColor = containerColor, actions = actions)
}

/**
 * Main tabs: the wordmark and profile picture on top, then a mono label and the tab's
 * big title underneath. [trailing] holds the tab's own actions, next to the profile picture.
 */
@Composable
fun TabTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.fillMaxWidth()) {
        CtrlTopBar(actions = trailing)
        Column(Modifier.padding(start = Gutter, end = Gutter, top = 10.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (label != null) SectionLabel(label)
            Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---------- Grouped lists (settings, account, printer page) ----------

/** A card of related rows with 1 dp dividers, and an optional mono label above it. */
@Composable
fun Group(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        if (title != null) {
            SectionLabel(title, Modifier.padding(start = 16.dp, bottom = 8.dp))
        }
        Surface(
            shape = CtrlShapes.Card,
            color = Color.Transparent,
            border = null,
            modifier = Modifier.fillMaxWidth().glass(),
        ) {
            Column {
                val scope = this
                DividedColumn(Modifier.fillMaxWidth()) { scope.content() }
            }
        }
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

@Composable
fun GroupRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    wordButton: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    // A button with a word stands under the texts from 1.3 on: beside them it leaves the texts too little room.
    val below = wordButton && trailing != null && LocalDensity.current.fontScale >= 1.3f
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(PulseColors.Tile),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, Modifier.size(18.dp), tint = iconTint) }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = titleColor, maxLines = 12, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // A row that only shows information says all of it; one you tap keeps to six lines.
                    maxLines = if (onClick == null) Int.MAX_VALUE else 12,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (below) trailing?.invoke()
        }
        if (trailing != null && !below) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (showChevron && !below) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun GroupSwitch(title: String, subtitle: String? = null, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    GroupRow(title, subtitle, icon, onClick = { onChange(!checked) }) {
        CtrlSwitch(checked, onCheckedChange = onChange)
    }
}

/** A row showing the current value; tapping opens a sheet to pick another. */
@Composable
fun <T> GroupChoice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    icon: ImageVector? = null,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    GroupRow(title, current, icon, showChevron = true, onClick = { open = true })
    if (open) {
        ChoiceSheet(title, options, selected, onDismiss = { open = false }) { onPick(it); open = false }
    }
}

@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onDismiss: () -> Unit,
    onPick: (T) -> Unit,
) {
    ModalBottomSheet(modifier = panelTop(), onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainer, shape = CtrlShapes.SheetTop) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(options) { (value, label) ->
                val isSel = value == selected
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onPick(value) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSel) Icon(Icons.Outlined.Check, stringResource(R.string.selected), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ---------- Buttons and dialogs ----------

/** The one main action on a screen: accent fill, near-black text, 18 dp corners, 56 dp tall. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    container: Color = CtrlColors.Accent,
    content: Color = CtrlColors.OnAccent,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        shape = CtrlShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Stopped,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 3, textAlign = androidx.compose.ui.text.style.TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

/** Square action with a short label underneath; the active one is accent-filled. */
@Composable
fun RoundAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    danger: Boolean = false,
) {
    val filled = active && enabled
    val fg = when {
        !enabled -> CtrlColors.Stopped.copy(alpha = 0.5f)
        filled -> CtrlColors.OnAccent
        danger -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    Column(
        modifier
            .widthIn(min = 68.dp)
            .clip(CtrlShapes.Control)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(CtrlShapes.Button)
                .background(if (filled) CtrlColors.Accent else CtrlColors.Surface)
                .then(if (filled) Modifier else Modifier.border(1.dp, if (danger && enabled) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else CtrlColors.ControlOutline, CtrlShapes.Button)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, label, Modifier.size(22.dp), tint = fg)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else fg,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
    onConfirm: () -> Unit,
) {
    // A confirmation of something that can't be undone: no other app's floating window over it.
    if (destructive) ShieldScreen(sensitiveData = false)
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

// ---------- Text helpers ----------

/** Facts about an item laid out with space between them instead of separator characters. */
@Composable
fun MetaRow(parts: List<String>, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    val visible = parts.filter { it.isNotBlank() }
    if (visible.isEmpty()) return
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        visible.forEach { Text(it, style = CtrlType.Data, color = color) }
    }
}

// ---------- Privacy ----------

/**
 * Screens that always get FLAG_SECURE, whatever "Hide in screenshots and recent apps" says (MainActivity
 * applies it). A count rather than a flag, so two such screens overlapping during a transition can't
 * clear it early.
 */
object ScreenPrivacy {
    var forced by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    internal fun acquire() { forced++ }
    internal fun release() { forced = (forced - 1).coerceAtLeast(0) }
}

/**
 * Blocks screenshots, screen recording and casting while it's on screen, plus the overlay hiding of [ShieldScreen]. For
 * screens where an API key or password is typed. Not accessibility-sensitive, so password managers can still fill them.
 */
@Composable
fun SecureWindow() {
    androidx.compose.runtime.DisposableEffect(Unit) {
        ScreenPrivacy.acquire()
        onDispose { ScreenPrivacy.release() }
    }
    ShieldScreen(sensitiveData = false)
}

/**
 * While a PIN, lock, sign-in or destructive confirmation screen is showing:
 * - other apps' floating windows (chat heads, "draw over other apps" overlays) are hidden, so nothing can
 *   cover or imitate the screen to trick a tap or capture the PIN (Android 12+);
 * - with [sensitiveData], the screen's contents are only shared with real accessibility tools such as
 *   screen readers, not with other apps that use the accessibility API to read the screen (Android 14+).
 * Counted per window, so screens that overlap during a transition can't turn it off early; everything
 * goes back to normal when the last one closes. Other screens of the app aren't affected.
 */
@Composable
fun ShieldScreen(sensitiveData: Boolean = true) {
    val view = LocalView.current
    DisposableEffect(view, sensitiveData) {
        val window = (view.parent as? DialogWindowProvider)?.window ?: view.context.shieldActivity()?.window
        val root = view.rootView
        if (window != null) Shields.hideOverlays(window, true)
        if (sensitiveData) Shields.sensitive(root, true)
        onDispose {
            if (window != null) Shields.hideOverlays(window, false)
            if (sensitiveData) Shields.sensitive(root, false)
        }
    }
}

private object Shields {
    private val overlayCounts = WeakHashMap<Window, Int>()
    private val sensitiveCounts = WeakHashMap<View, Int>()

    fun hideOverlays(window: Window, on: Boolean) {
        val n = (overlayCounts[window] ?: 0) + if (on) 1 else -1
        overlayCounts[window] = n.coerceAtLeast(0)
        if ((on && n == 1) || (!on && n <= 0)) runCatching { window.setHideOverlayWindows(on) }
    }

    fun sensitive(view: View, on: Boolean) {
        val n = (sensitiveCounts[view] ?: 0) + if (on) 1 else -1
        sensitiveCounts[view] = n.coerceAtLeast(0)
        if ((on && n == 1) || (!on && n <= 0)) runCatching {
            view.setAccessibilityDataSensitive(
                if (on) View.ACCESSIBILITY_DATA_SENSITIVE_YES else View.ACCESSIBILITY_DATA_SENSITIVE_AUTO,
            )
        }
    }
}

private tailrec fun Context.shieldActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.shieldActivity()
    else -> null
}

/**
 * The room above a panel. Without it, a panel pads its own top by how near it is to the edge, which changes its height,
 * which moves it again: one that is almost as tall as the screen never came to rest, and didn't react to taps any more.
 */
@Composable
fun panelTop(): Modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
