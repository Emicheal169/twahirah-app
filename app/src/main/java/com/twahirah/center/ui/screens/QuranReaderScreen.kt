package com.twahirah.center.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.data.QuranRepository
import com.twahirah.center.data.SurahContent
import com.twahirah.center.data.SurahInfo
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SegmentedControl
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.FrauncesFamily
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InputBorder
import com.twahirah.center.ui.theme.OrangeBrand
import com.twahirah.center.ui.theme.OrangeDeep
import com.twahirah.center.ui.theme.OrangeWash
import com.twahirah.center.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch

@Composable
fun QuranReaderScreen() {
    val context = LocalContext.current
    var activeSurahNumber by remember { mutableStateOf<Int?>(null) }
    var lastReadSurah by remember { mutableIntStateOf(QuranRepository.getLastReadSurah(context)) }
    var search by remember { mutableStateOf("") }
    var revFilterIdx by remember { mutableIntStateOf(0) }

    val openSurah: (Int) -> Unit = { number ->
        lastReadSurah = number
        QuranRepository.setLastReadSurah(context, number)
        activeSurahNumber = number
    }

    val currentNumber = activeSurahNumber
    if (currentNumber != null) {
        BackHandler { activeSurahNumber = null }
        SurahDetailReader(
            surahNumber = currentNumber,
            onBack = { activeSurahNumber = null },
            onSelectSurah = openSurah
        )
        return
    }

    val revFilters = listOf("All (114)", "Meccan", "Medinan")
    val filteredSurahs = remember(search, revFilterIdx) {
        val q = search.trim().lowercase()
        QuranRepository.allSurahs.filter { s ->
            val revMatch = when (revFilterIdx) {
                1 -> s.revelationType == "Meccan"
                2 -> s.revelationType == "Medinan"
                else -> true
            }
            val queryMatch = q.isEmpty() ||
                s.number.toString() == q ||
                s.nameEnglish.lowercase().contains(q) ||
                s.meaning.lowercase().contains(q) ||
                s.nameArabic.contains(q)
            revMatch && queryMatch
        }
    }
    val lastReadInfo = remember(lastReadSurah) {
        QuranRepository.allSurahs.firstOrNull { it.number == lastReadSurah } ?: QuranRepository.allSurahs.first()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageHeader(
                title = "Holy Quran",
                subtitle = "All 114 Surahs in Uthmani Arabic with English translation. Surahs save automatically for offline reading after opening."
            )
        }

        // Continue reading banner
        item {
            Surface(
                onClick = { openSurah(lastReadInfo.number) },
                shape = RoundedCornerShape(16.dp),
                color = EmeraldBrand,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_continue_reading_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = OrangeBrand
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bookmark,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "CONTINUE READING",
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = SurfaceWhite
                                )
                            }
                        }
                        Text(
                            text = "${lastReadInfo.number}. ${lastReadInfo.nameEnglish}",
                            fontFamily = FrauncesFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = SurfaceWhite
                        )
                        Text(
                            text = "${lastReadInfo.meaning} · ${lastReadInfo.ayahs} verses",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        text = lastReadInfo.nameArabic,
                        fontFamily = AmiriFamily,
                        fontSize = 26.sp,
                        color = SurfaceWhite
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search Surah name, meaning, or number...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = InkMuted) },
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
                    .testTag("quran_search_input")
            )
        }

        item {
            SegmentedControl(
                options = revFilters,
                selectedIndex = revFilterIdx,
                onSelect = { revFilterIdx = it }
            )
        }

        items(filteredSurahs, key = { it.number }) { surah ->
            val isCached = remember(surah.number) { QuranRepository.isSurahCached(context, surah.number) }
            SurahRowCard(
                surah = surah,
                isCached = isCached,
                onClick = { openSurah(surah.number) }
            )
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahInfo,
    isCached: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_item_${surah.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldWash,
                border = BorderStroke(1.dp, EmeraldBorder),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = surah.number.toString(),
                        fontFamily = IbmPlexMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = EmeraldBrand
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = surah.nameEnglish,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Ink
                    )
                    if (isCached) {
                        Icon(
                            imageVector = Icons.Outlined.OfflinePin,
                            contentDescription = "Saved offline",
                            tint = EmeraldBrand,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "${surah.meaning} · ${surah.revelationType} · ${surah.ayahs} verses",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Text(
                text = surah.nameArabic,
                fontFamily = AmiriFamily,
                fontSize = 22.sp,
                color = Ink
            )
        }
    }
}

@Composable
private fun SurahDetailReader(
    surahNumber: Int,
    onBack: () -> Unit,
    onSelectSurah: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val info = remember(surahNumber) {
        QuranRepository.allSurahs.firstOrNull { it.number == surahNumber } ?: QuranRepository.allSurahs.first()
    }

    var loading by remember(surahNumber) { mutableStateOf(true) }
    var errorMsg by remember(surahNumber) { mutableStateOf<String?>(null) }
    var content by remember(surahNumber) { mutableStateOf<SurahContent?>(null) }
    var showTranslation by remember { mutableStateOf(true) }

    val load: () -> Unit = {
        loading = true
        errorMsg = null
        scope.launch {
            QuranRepository.loadSurah(context, surahNumber).fold(
                onSuccess = { loaded ->
                    content = loaded
                    loading = false
                },
                onFailure = { err ->
                    errorMsg = err.message ?: "Unable to load Surah."
                    loading = false
                }
            )
        }
    }

    LaunchedEffect(surahNumber) {
        load()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quran_reader_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Surahs",
                        tint = Ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${info.number}. ${info.nameEnglish}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Ink
                    )
                    Text(
                        text = "${info.meaning} · ${info.ayahs} verses",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                IconButton(
                    onClick = { showTranslation = !showTranslation },
                    modifier = Modifier.testTag("quran_toggle_translation_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = if (showTranslation) "Hide English translation" else "Show English translation",
                        tint = if (showTranslation) EmeraldBrand else InkMuted
                    )
                }
            }
        }

        when {
            loading -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = EmeraldBrand)
                        Text(
                            text = "Loading Surah ${info.nameEnglish}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }
            }
            errorMsg != null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PortalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = errorMsg ?: "Unable to load Surah.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted,
                                textAlign = TextAlign.Center
                            )
                            EmeraldPrimaryButton(text = "Retry", onClick = load)
                        }
                    }
                }
            }
            else -> {
                val surah = content ?: return
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldWash,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = info.nameArabic,
                                    fontFamily = AmiriFamily,
                                    fontSize = 30.sp,
                                    color = Ink
                                )
                                Text(
                                    text = "${info.nameEnglish} · ${info.revelationType}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldBrand
                                )
                                if (info.number != 9 && info.number != 1) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFamily,
                                        fontSize = 22.sp,
                                        color = Ink
                                    )
                                }
                            }
                        }
                    }

                    items(surah.ayahs, key = { it.numberInSurah }) { ayah ->
                        PortalCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = OrangeWash
                                    ) {
                                        Text(
                                            text = "${info.number}:${ayah.numberInSurah}",
                                            fontFamily = IbmPlexMonoFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = OrangeDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.arabic,
                                        fontFamily = AmiriFamily,
                                        fontSize = 25.sp,
                                        lineHeight = 44.sp,
                                        color = Ink,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (showTranslation && ayah.translation.isNotBlank()) {
                                    HorizontalDivider(color = Hairline)
                                    Text(
                                        text = ayah.translation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (surahNumber > 1) {
                                SubtleSecondaryButton(
                                    text = "Previous",
                                    onClick = { onSelectSurah(surahNumber - 1) },
                                    tint = EmeraldBrand,
                                    backgroundColor = EmeraldWash,
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            } else {
                                Spacer(Modifier.size(1.dp))
                            }
                            if (surahNumber < 114) {
                                SubtleSecondaryButton(
                                    text = "Next Surah",
                                    onClick = { onSelectSurah(surahNumber + 1) },
                                    tint = EmeraldBrand,
                                    backgroundColor = EmeraldWash,
                                    trailingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
