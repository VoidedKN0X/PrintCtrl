package com.vknxworks.printctrl.ui.inventory

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.text.font.FontWeight
import com.vknxworks.printctrl.ui.theme.CtrlType
import com.vknxworks.printctrl.ui.theme.CardBorder
import com.vknxworks.printctrl.ui.components.CtrlTextField
import com.vknxworks.printctrl.ui.components.CtrlProgressBar
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.vknxworks.printctrl.data.bambuddy.InventoryChanges
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import com.vknxworks.printctrl.container
import com.vknxworks.printctrl.data.bambuddy.BambuddyClient
import com.vknxworks.printctrl.data.bambuddy.InventorySpool
import com.vknxworks.printctrl.data.bambuddy.inventory
import com.vknxworks.printctrl.data.net.ApiException
import com.vknxworks.printctrl.data.servers.ServerKind
import com.vknxworks.printctrl.ui.components.ChoiceSheet
import com.vknxworks.printctrl.ui.components.ErrorView
import com.vknxworks.printctrl.ui.components.Load
import com.vknxworks.printctrl.ui.components.LoadingView
import com.vknxworks.printctrl.ui.components.LocalBottomClearance
import com.vknxworks.printctrl.ui.components.MessageView
import com.vknxworks.printctrl.ui.components.MetaRow
import com.vknxworks.printctrl.ui.components.TabTitle
import com.vknxworks.printctrl.ui.components.Warning
import com.vknxworks.printctrl.ui.components.friendlyMessage
import com.vknxworks.printctrl.ui.components.parseHexColor
import com.vknxworks.printctrl.ui.components.rememberLoader
import com.vknxworks.printctrl.ui.nav.AddInventorySpoolRoute
import com.vknxworks.printctrl.ui.nav.InventorySpoolRoute
import com.vknxworks.printctrl.ui.nav.LocalNavigator
import com.vknxworks.printctrl.ui.nav.ServerSetupRoute
import com.vknxworks.printctrl.ui.spools.Swatch
import com.vknxworks.printctrl.ui.theme.Gutter
import com.vknxworks.printctrl.ui.components.aboveKeyboard
import com.vknxworks.printctrl.ui.components.lowWindow
import com.vknxworks.printctrl.ui.components.readableWidth
import kotlin.math.roundToInt

/** A refused change names the API key permission it needs. */
fun Throwable.inventoryMessage(context: Context, write: Boolean = true): String =
    if (this is ApiException && code == 403) context.getString(if (write) R.string.inv_needs_manage else R.string.inv_needs_read)
    else friendlyMessage(context)

/**
 * Spools tab when Spoolman isn't set up in PrintCtrl: the spools Bambuddy keeps in its own inventory
 * (or, when Bambuddy itself uses Spoolman, the ones it passes on from there).
 */
@Composable
fun InventoryScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val client by c.bambuddy.collectAsStateWithLifecycle()

    val low = lowWindow()
    val head: @Composable () -> Unit = {
        TabTitle(stringResource(R.string.tab_spools), label = stringResource(R.string.bambuddy), trailing = {
            IconButton(onClick = { nav.navigate(AddInventorySpoolRoute) }, enabled = client != null) { Icon(Icons.Outlined.Add, stringResource(R.string.add_spool)) }
        })
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        val api = client
        val inList = low && api != null
        if (!inList) head()
        when {
            api != null -> InventoryBrowser(api, head.takeIf { inList })
            else -> LoadingView()
        }
    }
}

@Composable
private fun InventoryBrowser(
    api: BambuddyClient,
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
    var material by rememberSaveable { mutableStateOf<String?>(null) }
    var archived by rememberSaveable { mutableStateOf(false) }
    var pickMaterial by rememberSaveable { mutableStateOf(false) }
    val loader = rememberLoader("inventory:${api.conn.key}:$archived") {
        val inv = api.inventory(fresh = true)
        inv.viaSpoolman to inv.spools(includeArchived = archived).filter { archived || !it.archived }
    }
    // Reload quietly after a spool was added, changed or deleted on another screen.
    val changes by InventoryChanges.version.collectAsStateWithLifecycle()
    var seenChanges by rememberSaveable { mutableIntStateOf(changes) }
    LaunchedEffect(changes) {
        if (changes != seenChanges) {
            seenChanges = changes
            loader.reload(silent = true)
        }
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
            FilterChip(selected = material != null, onClick = { pickMaterial = true }, label = { Text(material ?: stringResource(R.string.material)) })
            FilterChip(selected = archived, onClick = { archived = !archived }, label = { Text(stringResource(R.string.show_archived)) })
        }
    }
    val filtered = query.isNotBlank() || material != null
    val list = loader.value?.second.orEmpty().let { all ->
        val q = query.trim()
        all
            .filter { material == null || it.material.equals(material, ignoreCase = true) }
            .filter { q.isEmpty() || "${it.displayName} ${it.storageLocation.orEmpty()} ${it.note.orEmpty()} #${it.id}".contains(q, ignoreCase = true) }
            .sortedWith(compareBy({ it.material.lowercase() }, { it.displayName.lowercase() }))
    }
    // The head has its own margins, so the list has none in a low window and the rows bring theirs.
    val side = if (head == null) Gutter else 0.dp
    val message: (@Composable () -> Unit)? = when (val st = loader.state) {
        is Load.Loading -> ({ LoadingView() })
        is Load.Err -> ({ ErrorView(st.error.inventoryMessage(context, write = false)) { loader.reload() } })
        is Load.Ok -> if (list.isNotEmpty()) null else ({
            MessageView(
                Icons.Outlined.Inventory2,
                stringResource(if (filtered) R.string.spools_no_match else R.string.spools_empty),
                stringResource(if (filtered) R.string.spools_no_match_body else R.string.inv_empty_body),
            )
        })
    }

    Column(Modifier.readableWidth().fillMaxSize()) {
        if (head == null) search()
        if (head == null && loader.state !is Load.Ok) {
            message?.invoke()
        } else {
            PullToRefreshBox(isRefreshing = loader.refreshing, onRefresh = { loader.reload(silent = true) }, modifier = Modifier.fillMaxSize()) {
                if (head == null && message != null) {
                    message()
                } else {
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
                        }
                        if (message != null) {
                            item(key = "message") { message() }
                        } else {
                            if (loader.value?.first == true) {
                                item(key = "via-spoolman") {
                                    Column(Modifier.padding(horizontal = Gutter - side)) {
                                        Text(
                                            stringResource(R.string.inv_via_spoolman),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        TextButton(onClick = { nav.navigate(ServerSetupRoute(ServerKind.SPOOLMAN.name)) }) { Text(stringResource(R.string.inv_add_spoolman)) }
                                    }
                                }
                            }
                            items(list, key = { it.id }) { spool ->
                                Box(Modifier.padding(horizontal = Gutter - side)) {
                                    InventoryRow(spool, settings.lowStockGrams) { nav.navigate(InventorySpoolRoute(spool.id)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (pickMaterial) {
        val materials = loader.value?.second.orEmpty().map { it.material }.filter { it.isNotBlank() }.distinctBy { it.uppercase() }.sorted()
        ChoiceSheet(
            stringResource(R.string.material),
            listOf<String?>(null).plus(materials).map { it to (it ?: stringResource(R.string.all)) },
            material,
            onDismiss = { pickMaterial = false },
        ) {
            material = it
            pickMaterial = false
        }
    }
}

@Composable
fun InventoryRow(spool: InventorySpool, lowStockGrams: Int, onClick: () -> Unit) {
    val left = spool.remaining
    val low = left < lowStockGrams && !spool.archived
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
                    spool.displayName.ifEmpty { stringResource(R.string.spool_number, spool.id) },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                MetaRow(
                    listOfNotNull(
                        spool.material.takeIf { it.isNotBlank() },
                        stringResource(R.string.grams_left, left.roundToInt()),
                        spool.storageLocation?.takeIf { it.isNotBlank() },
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
                if (spool.archived) Text(stringResource(R.string.spool_archived), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
