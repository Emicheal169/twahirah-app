package com.twahirah.center.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.data.DuaItem
import com.twahirah.center.data.DuasData
import com.twahirah.center.ui.components.EmptyPlaceholder
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InputBorder
import com.twahirah.center.ui.theme.OrangeBorder
import com.twahirah.center.ui.theme.OrangeDeep
import com.twahirah.center.ui.theme.OrangeWash
import com.twahirah.center.ui.theme.SurfaceWhite

private const val DUAS_PREFS = "twahirah_duas_prefs"
private const val KEY_SAVED_DUAS = "saved_dua_ids"

@Composable
fun DuasScreen() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(DUAS_PREFS, Context.MODE_PRIVATE) }

    var savedIds by remember {
        mutableStateOf(
            prefs.getStringSet(KEY_SAVED_DUAS, emptySet())
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()
        )
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val toggleSaved: (Int) -> Unit = { id ->
        val updated = if (id in savedIds) savedIds - id else savedIds + id
        savedIds = updated
        prefs.edit().putStringSet(KEY_SAVED_DUAS, updated.map { it.toString() }.toSet()).apply()
    }

    val chipCategories = remember { listOf("Saved") + DuasData.categories }
    val filteredDuas = remember(selectedCategory, search, savedIds) {
        val q = search.trim().lowercase()
        DuasData.all.filter { dua ->
            val catMatch = when (selectedCategory) {
                "All" -> true
                "Saved" -> dua.id in savedIds
                else -> dua.category == selectedCategory
            }
            val queryMatch = q.isEmpty() ||
                dua.title.lowercase().contains(q) ||
                dua.translation.lowercase().contains(q) ||
                dua.transliteration.lowercase().contains(q) ||
                dua.category.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeader(
                title = "Daily Duas",
                subtitle = "Authentic prophetic and Quranic supplications with Arabic, transliteration, English meaning, and references."
            )
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search duas (e.g. sleep, meal, knowledge)...") },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = InkMuted)
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldBrand,
                    unfocusedBorderColor = InputBorder,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("duas_search_input")
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(chipCategories) { cat ->
                    val active = cat == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(20.dp),
                        color = if (active) OrangeWash else SurfaceWhite,
                        border = BorderStroke(1.dp, if (active) OrangeBorder else Hairline),
                        modifier = Modifier.testTag("dua_chip_${cat.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = if (cat == "Saved" && savedIds.isNotEmpty()) "Saved (${savedIds.size})" else cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) OrangeDeep else InkMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (filteredDuas.isEmpty()) {
            item {
                EmptyPlaceholder(
                    message = if (selectedCategory == "Saved") {
                        "No saved Duas yet. Tap the bookmark icon on any Dua to keep it here."
                    } else {
                        "No Duas matched your search."
                    }
                )
            }
        } else {
            items(filteredDuas, key = { it.id }) { dua ->
                DuaCard(
                    dua = dua,
                    isSaved = dua.id in savedIds,
                    onToggleSave = { toggleSaved(dua.id) },
                    onCopy = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val text = "${dua.title}\n\n${dua.arabic}\n\n${dua.transliteration}\n\n${dua.translation}\n(${dua.reference})"
                        cm.setPrimaryClip(ClipData.newPlainText(dua.title, text))
                        Toast.makeText(context, "Dua copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun DuaCard(
    dua: DuaItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onCopy: () -> Unit
) {
    PortalCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dua.category.uppercase(),
                        fontFamily = IbmPlexMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = OrangeDeep
                    )
                    Text(
                        text = dua.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Ink
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_dua_${dua.id}_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy dua",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("save_dua_${dua.id}_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove bookmark" else "Save dua",
                            tint = if (isSaved) OrangeDeep else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldWash,
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = dua.arabic,
                        fontFamily = AmiriFamily,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        color = Ink,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }

            Text(
                text = dua.transliteration,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = EmeraldBrand
            )
            Text(
                text = dua.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = Ink
            )
            HorizontalDivider(color = Hairline)
            Text(
                text = dua.reference,
                fontFamily = IbmPlexMonoFamily,
                fontSize = 11.sp,
                color = InkMuted
            )
        }
    }
}
