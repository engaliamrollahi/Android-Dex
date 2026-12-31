package com.example.ui.desktop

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.AppCategory
import com.example.core.model.AppCompatibility
import com.example.core.model.CatalogApp
import com.example.core.model.DrawerLayoutMode
import com.example.core.strings.DexStrings
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.DexAppIconBadge
import com.example.ui.components.DexGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun AppsScreen(
    state: DexUiState,
    strings: DexStrings,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (AppCategory) -> Unit,
    onToggleDrawerLayout: (DrawerLayoutMode) -> Unit,
    onToggleShowHidden: () -> Unit,
    onRefreshCatalog: () -> Unit,
    onAppClick: (CatalogApp) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHide: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredApps = remember(
        state.catalog,
        state.searchQuery,
        state.selectedCategory,
        state.settings.hiddenAppIds,
        state.showHiddenApps,
        state.settings.favoriteAppIds,
    ) {
        val q = state.searchQuery.trim().lowercase()
        state.catalog
            .filter { app ->
                (state.showHiddenApps || app.id !in state.settings.hiddenAppIds) &&
                    (state.selectedCategory == AppCategory.ALL || app.category == state.selectedCategory) &&
                    (q.isEmpty() || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q))
            }
            .sortedWith(
                compareByDescending<CatalogApp> { it.id in state.settings.favoriteAppIds }
                    .thenBy { it.compatibility.ordinal }
                    .thenBy { it.label.lowercase() },
            )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + Search + Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.tabApps,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${filteredApps.size} / ${state.catalog.size} · ${state.settings.hiddenAppIds.size} ${strings.hiddenAppsNotice}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRefreshCatalog, modifier = Modifier.testTag("apps_refresh_button")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh app list")
                }
                IconButton(
                    onClick = {
                        onToggleDrawerLayout(
                            if (state.settings.drawerLayout == DrawerLayoutMode.GRID) DrawerLayoutMode.LIST else DrawerLayoutMode.GRID,
                        )
                    },
                    modifier = Modifier.testTag("apps_layout_toggle_button"),
                ) {
                    Icon(
                        if (state.settings.drawerLayout == DrawerLayoutMode.GRID) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "Toggle grid or list",
                    )
                }
                IconButton(onClick = onToggleShowHidden, modifier = Modifier.testTag("apps_hidden_toggle_button")) {
                    Icon(
                        if (state.showHiddenApps) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = strings.showHiddenApps,
                        tint = if (state.showHiddenApps) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchAppsHint) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search)) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("apps_search_input"),
        )

        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppCategory.entries.forEach { cat ->
                FilterChip(
                    selected = state.selectedCategory == cat,
                    onClick = { onCategorySelect(cat) },
                    label = { Text(strings.categoryLabel(cat)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("apps_cat_${cat.name.lowercase()}"),
                )
            }
        }

        // Compatibility legend pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppCompatibility.entries.forEach { compat ->
                CompatibilityBadge(compatibility = compat, strings = strings)
            }
        }

        // Empty state or Grid/List
        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Apps, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = strings.noAppsFound,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else if (state.settings.drawerLayout == DrawerLayoutMode.GRID) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("apps_grid"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(filteredApps, key = { it.id }) { app ->
                    val pinned = app.id in state.settings.pinnedAppIds
                    val fav = app.id in state.settings.favoriteAppIds
                    val hidden = app.id in state.settings.hiddenAppIds
                    DexGlassCard(
                        settings = state.settings,
                        onClick = { onAppClick(app) },
                        highlightBorder = pinned,
                        contentPadding = 12.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            DexAppIconBadge(app = app, sizeDp = state.settings.iconSizeDp, cornerRadiusDp = state.settings.iconCornerRadiusDp)
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            CompatibilityBadge(compatibility = app.compatibility, strings = strings)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                IconButton(onClick = { onToggleFavorite(app.id) }) {
                                    Icon(
                                        if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = stringResource(R.string.cd_favorite),
                                        tint = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(onClick = { onTogglePin(app.id) }) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = stringResource(R.string.cd_pin),
                                        tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(onClick = { onToggleHide(app.id) }) {
                                    Icon(
                                        if (hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = if (hidden) strings.unhideApp else strings.hideApp,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("apps_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(filteredApps, key = { it.id }) { app ->
                    val pinned = app.id in state.settings.pinnedAppIds
                    val fav = app.id in state.settings.favoriteAppIds
                    val hidden = app.id in state.settings.hiddenAppIds
                    DexGlassCard(
                        settings = state.settings,
                        onClick = { onAppClick(app) },
                        highlightBorder = pinned,
                        contentPadding = 12.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DexAppIconBadge(app = app, sizeDp = 46, cornerRadiusDp = state.settings.iconCornerRadiusDp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                CompatibilityBadge(compatibility = app.compatibility, strings = strings)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onToggleFavorite(app.id) }) {
                                    Icon(
                                        if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = stringResource(R.string.cd_favorite),
                                        tint = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onTogglePin(app.id) }) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = stringResource(R.string.cd_pin),
                                        tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onToggleHide(app.id) }) {
                                    Icon(
                                        if (hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = if (hidden) strings.unhideApp else strings.hideApp,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (strings.isPersian) app.descriptionFa else app.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
