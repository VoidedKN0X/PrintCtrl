package com.vknxworks.printctrl.ui.spools

import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.luminance
import com.vknxworks.printctrl.ui.components.swatchOutline
import androidx.compose.ui.text.font.FontWeight
import com.vknxworks.printctrl.ui.theme.CtrlType
import com.vknxworks.printctrl.ui.theme.CardBorder
import com.vknxworks.printctrl.ui.components.CtrlTextField
import com.vknxworks.printctrl.ui.components.CtrlProgressBar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.printctrl.R
import com.vknxworks.printctrl.container
import com.vknxworks.printctrl.data.servers.ServerKind
import com.vknxworks.printctrl.data.spoolman.Spool
import com.vknxworks.printctrl.data.spoolman.SpoolmanClient
import com.vknxworks.printctrl.ui.components.ChoiceSheet
import com.vknxworks.printctrl.ui.components.ErrorView
import com.vknxworks.printctrl.ui.components.LoadingView
import com.vknxworks.printctrl.ui.components.LocalBottomClearance
import com.vknxworks.printctrl.ui.components.MessageView
import com.vknxworks.printctrl.ui.components.MetaRow
import com.vknxworks.printctrl.ui.components.SwitchAddressBar
import com.vknxworks.printctrl.ui.components.TabTitle
import com.vknxworks.printctrl.ui.components.Warning
import com.vknxworks.printctrl.ui.components.friendlyMessage
import com.vknxworks.printctrl.ui.components.parseHexColor
import com.vknxworks.printctrl.ui.components.rememberLoader
import com.vknxworks.printctrl.ui.components.rememberPagedLoader
import com.vknxworks.printctrl.ui.nav.AddSpoolRoute
import com.vknxworks.printctrl.ui.nav.FilamentsRoute
import com.vknxworks.printctrl.ui.nav.LocalNavigator
import com.vknxworks.printctrl.ui.nav.ScanRoute
import com.vknxworks.printctrl.ui.nav.SpoolRoute
import com.vknxworks.printctrl.ui.theme.Gutter
import com.vknxworks.printctrl.ui.components.aboveKeyboard
import com.vknxworks.printctrl.ui.components.lowWindow
import com.vknxworks.printctrl.ui.components.readableWidth
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class SpoolSort(val query: String, val label: Int) {
    MATERIAL("filament.material:asc,filament.name:asc", R.string.sort_material),
    LEAST_LEFT("remaining_weight:asc", R.string.sort_least_left),
    MOST_LEFT("remaining_weight:desc", R.string.sort_most_left),
    RECENT("last_used:desc", R.string.sort_recent),
    NEWEST("id:desc", R.string.sort_newest),
}

/** Spools tab: the Spoolman inventory with search, filters, live updates and a scanner for labels. */
@Composable
fun SpoolsScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val client by c.spoolman.collectAsStateWithLifecycle()

    val low = lowWindow()
    val head: @Composable () -> Unit = {
        TabTitle(stringResource(R.string.tab_spools), label = stringResource(R.string.spoolman), trailing = {
            IconButton(onClick = { nav.navigate(ScanRoute) }) { Icon(Icons.Outlined.QrCodeScanner, stringResource(R.string.scan_label)) }
            IconButton(onClick = { nav.navigate(FilamentsRoute) }, enabled = client != null) { Icon(Icons.Outlined.Category, stringResource(R.string.filaments_title)) }
            IconButton(onClick = { nav.navigate(AddSpoolRoute) }, enabled = client != null) { Icon(Icons.Outlined.Add, stringResource(R.string.add_spool)) }
        })
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        val api = client
        val inList = low && api != null
        if (!inList) head()
        when {
            api != null -> SpoolBrowser(api, head.takeIf { inList })
            else -> LoadingView()
        }
    }
}

@Composable
private fun SpoolBrowser(
    api: SpoolmanClient,
    // Low window: what stands above the search field, which scrolls away with the list there.
    head: (@Composable () -> Unit)?,
) {
    // Tapping this tab while it's showing brings the list back to the top.
    val tabList = rememberLazyListState()
    com.vknxworks.printctrl.ui.nav.ScrollToTopOnReselect(com.vknxworks.printctrl.ui.nav.SpoolsRoute, tabList)
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var applied by rememberSaveable { mutableStateOf("") }
    var material by rememberSaveable { mutableStateOf<String?>(null) }
    var location by rememberSaveable { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf(SpoolSort.MATERIAL) }
    var archived by rememberSaveable { mutableStateOf(false) }
    var pick by rememberSaveable { mutableStateOf<String?>(null) }
    // Typing settles for a moment before the list reloads.
    LaunchedEffect(query) {
        delay(350)
        applied = query.trim()
    }

    val facets = rememberLoader("spool-facets:${api.conn.key}") { api.materials() to api.locations() }
    val key = "spools:${api.conn.key}:$applied:$material:$location:${sort.name}:$archived"
    val list = rememberPagedLoader(key, pageSize = 50) { offset, limit ->
        api.spools(offset, limit, sort.query, archived, material, location, applied.ifEmpty { null })
    }

    // Live: a spool's weight changes while a print runs; replace it in place.
    val current by rememberUpdatedState(list)
    // Only while the app is on screen: the connection closes in the background, and coming back catches up.
    var away by remember { mutableStateOf(false) }
    LifecycleStartEffect(api) {
        if (away) current.catchUp()
        val ws = api.watchSpools(
            onChange = { change ->
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    val l = current
                    val i = l.items.indexOfFirst { it.id == change.spool.id }
                    when {
                        change.type == "deleted" && i >= 0 -> l.items.removeAt(i)
                        change.type == "updated" && i >= 0 -> l.items[i] = change.spool
                        change.type == "added" -> l.refresh()
                        else -> Unit
                    }
                }
            },
            onEnd = { },
        )
        onStopOrDispose { ws.cancel(); away = true }
    }

    val search: @Composable () -> Unit = {
        CtrlTextField(
            query, { query = it },
            placeholder = { Text(stringResource(R.string.spools_search)) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            singleLine = true,
            modifier = Modifier.padding(horizontal = Gutter).fillMaxWidth(),
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(selected = true, onClick = { pick = "sort" }, label = { Text(stringResource(sort.label)) })
            FilterChip(selected = material != null, onClick = { pick = "material" }, label = { Text(material ?: stringResource(R.string.material)) })
            FilterChip(selected = location != null, onClick = { pick = "location" }, label = { Text(location ?: stringResource(R.string.location)) })
            FilterChip(selected = archived, onClick = { archived = !archived }, label = { Text(stringResource(R.string.show_archived)) })
        }

        // Can't reach Spoolman and a second address is saved: offer it (never switched automatically).
        if (list.error != null) SwitchAddressBar(ServerKind.SPOOLMAN, Modifier.padding(bottom = 8.dp))
    }
    val message: @Composable () -> Unit = {
        when {
            list.error != null -> ErrorView(list.error!!.friendlyMessage(context)) { list.refresh() }
            list.endReached -> MessageView(
                Icons.Outlined.Inventory2,
                stringResource(if (applied.isEmpty() && material == null && location == null) R.string.spools_empty else R.string.spools_no_match),
                stringResource(if (applied.isEmpty() && material == null && location == null) R.string.spools_empty_body else R.string.spools_no_match_body),
            )
            else -> LoadingView()
        }
    }
    // The head has its own margins, so the list has none in a low window and the rows bring theirs.
    val side = if (head == null) Gutter else 0.dp

    Column(Modifier.readableWidth().fillMaxSize()) {
        if (head == null) search()
        if (head == null && list.items.isEmpty()) {
            message()
        } else {
            PullToRefreshBox(isRefreshing = list.refreshing, onRefresh = { list.refresh() }, modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.fillMaxSize().aboveKeyboard(head != null),
                    state = tabList,
                    contentPadding = PaddingValues(start = side, end = side, top = if (head == null) 4.dp else 0.dp, bottom = 24.dp + LocalBottomClearance.current),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (head != null) {
                        item(key = "head") {
                            Column {
                                head()
                                search()
                            }
                        }
                        if (list.items.isEmpty()) item(key = "message") { message() }
                    }
                    itemsIndexed(list.items, key = { _, s -> s.id }) { i, spool ->
                        if (i >= list.items.size - 10) LaunchedEffect(list.items.size) { list.loadMore() }
                        Box(Modifier.padding(horizontal = Gutter - side)) {
                            SpoolRow(spool, settings.lowStockGrams) { nav.navigate(SpoolRoute(spool.id)) }
                        }
                    }
                    if (list.loading && !list.refreshing && list.items.isNotEmpty()) {
                        item(key = "more") {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp)) }
                        }
                    }
                    list.error?.takeIf { list.items.isNotEmpty() }?.let { e ->
                        item(key = "error") {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(e.friendlyMessage(context), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                TextButton(onClick = { list.loadMore() }) { Text(stringResource(R.string.retry)) }
                            }
                        }
                    }
                }
            }
        }
    }

    val (materials, locations) = facets.value ?: (emptyList<String>() to emptyList())
    when (pick) {
        "sort" -> ChoiceSheet(stringResource(R.string.sort), SpoolSort.entries.map { it to stringResource(it.label) }, sort, onDismiss = { pick = null }) {
            sort = it
            pick = null
        }
        "material" -> ChoiceSheet(
            stringResource(R.string.material),
            listOf<String?>(null).plus(materials).map { it to (it ?: stringResource(R.string.all)) },
            material,
            onDismiss = { pick = null },
        ) {
            material = it
            pick = null
        }
        "location" -> ChoiceSheet(
            stringResource(R.string.location),
            listOf<String?>(null).plus(locations.filter { it.isNotBlank() }).map { it to (it ?: stringResource(R.string.all)) },
            location,
            onDismiss = { pick = null },
        ) {
            location = it
            pick = null
        }
    }
}

@Composable
fun SpoolRow(spool: Spool, lowStockGrams: Int, onClick: () -> Unit) {
    val f = spool.filament
    val left = spool.remainingWeight
    val low = left != null && left < lowStockGrams && !spool.archived
    Surface(
        shape = MaterialTheme.shapes.large,
        border = CardBorder,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Swatch(spool.colors.mapNotNull { parseHexColor(it) })
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    f.displayName.ifEmpty { stringResource(R.string.spool_number, spool.id) },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                MetaRow(
                    listOfNotNull(
                        f.material,
                        left?.let { stringResource(R.string.grams_left, it.roundToInt()) },
                        spool.location?.takeIf { it.isNotBlank() },
                        stringResource(R.string.spool_id, spool.id),
                    ),
                )
                spool.fractionLeft?.let { fr ->
                    CtrlProgressBar(
                        progress = { fr },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (low) Warning else MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (low) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, null, tint = Warning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.low_stock).uppercase(), style = CtrlType.Status, color = Warning)
                    }
                }
            }
        }
    }
}

/** A rounded-square swatch in the filament's real colour; multi-colour filament shows its colours as stripes. */
@Composable
fun Swatch(colors: List<Color>) {
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(1.dp, swatchOutline(colors.maxByOrNull { it.luminance() }), RoundedCornerShape(14.dp)),
    ) {
        if (colors.isNotEmpty()) {
            Row(Modifier.fillMaxSize()) {
                colors.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(it)) }
            }
        }
    }
}
