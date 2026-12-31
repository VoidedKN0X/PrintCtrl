package com.vknxworks.printctrl.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Widest a list or page gets before it stops growing and is centred instead. */
val ReadableWidth: Dp = 760.dp

/**
 * Keeps a list or page at a readable width on wide windows (landscape, tablets, unfolded foldables),
 * centred in the space. On a phone in portrait it's the full width, as before.
 */
fun Modifier.readableWidth(max: Dp = ReadableWidth): Modifier =
    this.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max)

/** True in a low window (a phone on its side), where a head that stays above a list leaves the list no room. */
@Composable
fun lowWindow(): Boolean = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }

/** For a list whose first item holds a search field ([on]): it ends above the keyboard, so the field stays in sight while typing. */
fun Modifier.aboveKeyboard(on: Boolean): Modifier = if (on) this.imePadding() else this
