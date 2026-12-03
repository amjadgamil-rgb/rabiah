package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SchoolEntity
import com.example.data.local.StudentEntity
import com.example.data.model.MistakeType
import com.example.data.model.MushafAyah
import com.example.data.model.RecitationType
import com.example.data.model.WordMistake
import com.example.data.quran.QuranMetadata
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalRabiaColors
import com.example.ui.theme.MistakeAtashEmerald
import com.example.ui.theme.MistakeForgotRed
import com.example.ui.theme.MistakeHesitationOrange
import com.example.ui.theme.MistakeSubstitutionPurple
import com.example.ui.theme.MistakeTajweedSky
import com.example.ui.theme.UthmaniFontFamily
import com.example.ui.viewmodel.MushafPageUiState

private data class WordTarget(
    val surahNumber: Int,
    val ayahNumber: Int,
    val wordIndex: Int,
    val wordText: String
)

private data class MushafSnapshot(
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int,
    val mistakes: List<WordMistake>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MushafRecitationScreen(
    school: SchoolEntity,
    student: StudentEntity,
    recitationType: RecitationType,
    initialPage: Int,
    mushafFontSp: Int,
    mushafState: MushafPageUiState,
    onLoadPage: (Int) -> Unit,
    onAdjustMushafFont: (Int) -> Unit,
    onBack: () -> Unit,
    onCompleteSession: (
        pageNumber: Int,
        startSurah: Int,
        startAyah: Int,
        endSurah: Int,
        endAyah: Int,
        ayahCount: Int,
        mistakes: List<WordMistake>,
        switchToNextType: RecitationType?
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val ext = LocalRabiaColors.current

    var currentPage by rememberSaveable(student.id, recitationType, initialPage) {
        mutableIntStateOf(initialPage.coerceIn(1, 604))
    }

    val defaultSurah = if (recitationType == RecitationType.HIFZ) student.nextHifzSurah else student.nextReviewSurah
    val defaultAyah = if (recitationType == RecitationType.HIFZ) student.nextHifzAyah else student.nextReviewAyah

    var startSurah by rememberSaveable(student.id, recitationType, initialPage) { mutableIntStateOf(defaultSurah) }
    var startAyah by rememberSaveable(student.id, recitationType, initialPage) { mutableIntStateOf(defaultAyah) }
    var endSurah by rememberSaveable(student.id, recitationType, initialPage) { mutableIntStateOf(defaultSurah) }
    var endAyah by rememberSaveable(student.id, recitationType, initialPage) { mutableIntStateOf(defaultAyah + 4) }

    val mistakes = remember(student.id, recitationType) { mutableStateListOf<WordMistake>() }
    val undoStack = remember(student.id, recitationType) { mutableStateListOf<MushafSnapshot>() }

    var selectedWord by remember { mutableStateOf<WordTarget?>(null) }
    var selectedAyahForRange by remember { mutableStateOf<MushafAyah?>(null) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showFontControls by remember { mutableStateOf(false) }

    LaunchedEffect(currentPage) {
        onLoadPage(currentPage)
    }

    // Clamp default range cleanly when page loads
    LaunchedEffect(mushafState) {
        if (mushafState is MushafPageUiState.Ready) {
            val ayahs = mushafState.page.ayahs
            if (ayahs.isNotEmpty()) {
                val hasStartOnPage = ayahs.any { it.surahNumber == startSurah && it.ayahNumber == startAyah }
                if (!hasStartOnPage) {
                    startSurah = ayahs.first().surahNumber
                    startAyah = ayahs.first().ayahNumber
                }
                val startIdx = ayahs.indexOfFirst { it.surahNumber == startSurah && it.ayahNumber == startAyah }
                    .coerceAtLeast(0)
                val endIdxExisting = ayahs.indexOfFirst { it.surahNumber == endSurah && it.ayahNumber == endAyah }
                if (endIdxExisting < startIdx) {
                    val targetEnd = ayahs[(startIdx + 4).coerceAtMost(ayahs.lastIndex)]
                    endSurah = targetEnd.surahNumber
                    endAyah = targetEnd.ayahNumber
                }
            }
        }
    }

    fun pushUndo() {
        undoStack.add(
            MushafSnapshot(startSurah, startAyah, endSurah, endAyah, mistakes.toList())
        )
    }

    fun performUndo() {
        val last = undoStack.removeLastOrNull() ?: return
        startSurah = last.startSurah
        startAyah = last.startAyah
        endSurah = last.endSurah
        endAyah = last.endAyah
        mistakes.clear()
        mistakes.addAll(last.mistakes)
    }

    val deductions = school.deductionConfig()
    val liveScore = (100 - mistakes.sumOf { deductions.deductionFor(it.type) }).coerceIn(0, 100)
    val hifzErrCount = mistakes.count { it.type.isHifzCategory }
    val tajweedErrCount = mistakes.count { !it.type.isHifzCategory }
    val totalErrCount = mistakes.size
    val limitReached = hifzErrCount >= school.maxHifzErrorsPerPage ||
        tajweedErrCount >= school.maxTajweedErrorsPerPage ||
        totalErrCount >= school.maxTotalErrorsPerPage

    val currentSurahInfo = remember(currentPage, mushafState) {
        when (mushafState) {
            is MushafPageUiState.Ready -> mushafState.page.ayahs.firstOrNull()?.let {
                QuranMetadata.surahByNumber(it.surahNumber)
            } ?: QuranMetadata.surahForPage(currentPage)
            else -> QuranMetadata.surahForPage(currentPage)
        }
    }

    val headerSurah = QuranMetadata.surahByNumber(startSurah)
    val rangeSubtitle = if (s.isArabic) {
        "${headerSurah.shortNameAr} · من آية $startAyah إلى $endAyah"
    } else {
        "${headerSurah.nameEn} · Ayah $startAyah to $endAyah"
    }

    val selectedAyahCount = remember(mushafState, startSurah, startAyah, endSurah, endAyah) {
        if (mushafState is MushafPageUiState.Ready) {
            val list = mushafState.page.ayahs
            val i1 = list.indexOfFirst { it.surahNumber == startSurah && it.ayahNumber == startAyah }
            val i2 = list.indexOfFirst { it.surahNumber == endSurah && it.ayahNumber == endAyah }
            if (i1 >= 0 && i2 >= i1) (i2 - i1 + 1) else (endAyah - startAyah + 1).coerceAtLeast(1)
        } else {
            (endAyah - startAyah + 1).coerceAtLeast(1)
        }
    }

    val nextSwitchType = if (recitationType == RecitationType.HIFZ) RecitationType.REVIEW else RecitationType.HIFZ

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mushaf_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.close)
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "${student.name} · ${s.recitationTypeLabel(recitationType)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = rangeSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showFontControls = !showFontControls },
                        modifier = Modifier.testTag("mushaf_font_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = s.fontSizeLabel,
                            tint = ext.gold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (limitReached) ext.errorRed.copy(alpha = 0.22f)
                        else if (totalErrCount > 0) ext.reviewOrange.copy(alpha = 0.18f)
                        else ext.success.copy(alpha = 0.16f),
                        border = BorderStroke(
                            1.dp,
                            if (limitReached) ext.errorRed else if (totalErrCount > 0) ext.reviewOrange else ext.success
                        ),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (limitReached) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = s.limitReachedWarning,
                                    tint = ext.errorRed,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "$totalErrCount/${school.maxTotalErrorsPerPage} · $liveScore%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (limitReached) ext.errorRed
                                else if (totalErrCount > 0) ext.reviewOrange
                                else ext.success,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Undo button (start/right in RTL)
                    OutlinedButton(
                        onClick = { performUndo() },
                        enabled = undoStack.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mushaf_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = s.undo, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = s.undo,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Primary Done button (center)
                    Button(
                        onClick = {
                            onCompleteSession(
                                currentPage,
                                startSurah,
                                startAyah,
                                endSurah,
                                endAyah,
                                selectedAyahCount,
                                mistakes.toList(),
                                null
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mushaf_done_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = s.done,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Next: Review / Next: Hifz button (end/left in RTL)
                    OutlinedButton(
                        onClick = {
                            onCompleteSession(
                                currentPage,
                                startSurah,
                                startAyah,
                                endSurah,
                                endAyah,
                                selectedAyahCount,
                                mistakes.toList(),
                                nextSwitchType
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (nextSwitchType == RecitationType.REVIEW) ext.reviewOrange else ext.hifzBlue
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (nextSwitchType == RecitationType.REVIEW) ext.reviewOrange else ext.hifzBlue
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mushaf_next_mode_button")
                    ) {
                        Text(
                            text = if (nextSwitchType == RecitationType.REVIEW) s.nextReview else s.nextHifz,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Optional inline font size adjuster bar
            if (showFontControls) {
                Surface(
                    color = ext.surfaceElevated,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (s.isArabic) "حجم خط المصحف ($mushafFontSp)" else "Mushaf Font ($mushafFontSp)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onAdjustMushafFont(-2) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) { Text("A-") }
                            OutlinedButton(
                                onClick = { onAdjustMushafFont(2) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) { Text("A+") }
                        }
                    }
                }
            }

            // Mushaf Navigation Bar (Prev Page | Page 430 · Saba ▾ | Next Page)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { if (currentPage > 1) currentPage -= 1 },
                        enabled = currentPage > 1,
                        modifier = Modifier.testTag("mushaf_prev_page")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (s.isArabic) "السابقة" else "Prev",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Surface(
                        onClick = { showJumpDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ext.surfaceElevated,
                        border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("mushaf_page_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val pageFormatted = if (s.isArabic) {
                                "${s.pageLabel} ${QuranMetadata.toArabicIndicDigits(currentPage)} · ${currentSurahInfo.shortNameAr}"
                            } else {
                                "${s.pageLabel} $currentPage · ${currentSurahInfo.nameEn}"
                            }
                            Text(
                                text = pageFormatted,
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.gold
                            )
                            Icon(
                                Icons.Rounded.ArrowDropDown,
                                contentDescription = s.selectSurahOrPage,
                                tint = ext.gold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = { if (currentPage < 604) currentPage += 1 },
                        enabled = currentPage < 604,
                        modifier = Modifier.testTag("mushaf_next_page")
                    ) {
                        Text(
                            text = if (s.isArabic) "التالية" else "Next",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (limitReached) {
                Surface(
                    color = ext.errorRed.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.limitReachedWarning,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.errorRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 12.dp)
                    )
                }
            }

            // Interactive Uthmani Mushaf Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (mushafState) {
                    is MushafPageUiState.Loading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (s.isArabic) "جاري تحميل صفحة المصحف..." else "Loading Mushaf page...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    is MushafPageUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = ext.reviewOrange,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (s.isArabic) {
                                    "تعذر تحميل صفحة ${mushafState.pageNumber} دون إنترنت. جرّب إحدى الصفحات المحفوظة (1، 411، 415، 429، 430، 604) أو أعد المحاولة."
                                } else {
                                    "Could not load page ${mushafState.pageNumber} offline. Retry or jump to bundled offline pages (1, 411, 415, 429, 430, 604)."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Button(onClick = { onLoadPage(currentPage) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (s.isArabic) "إعادة المحاولة" else "Retry")
                            }
                        }
                    }

                    is MushafPageUiState.Ready -> {
                        val ayahs = mushafState.page.ayahs
                        val startIdx = ayahs.indexOfFirst { it.surahNumber == startSurah && it.ayahNumber == startAyah }
                        val endIdx = ayahs.indexOfFirst { it.surahNumber == endSurah && it.ayahNumber == endAyah }

                        // Force RTL strictly for Quranic Arabic mushaf text
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Subtle helper hint
                                Text(
                                    text = if (s.isArabic) "انقر على أي كلمة لتسجيل خطأ · انقر على رقم الآية لتحديد النطاق"
                                    else "Tap any word to log a mistake · Tap an ayah number to set range",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Group consecutive ayahs by surah so Surah headers appear cleanly
                                var lastSurahRendered = -1
                                ayahs.forEachIndexed { ayahIdx, ayah ->
                                    if (ayah.surahNumber != lastSurahRendered) {
                                        lastSurahRendered = ayah.surahNumber
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (ext.isDark) Color(0xFF10241D) else Color(0xFFEAF5F0),
                                            border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "سورة ${ayah.surahNameAr}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = UthmaniFontFamily,
                                                    fontSize = 22.sp
                                                ),
                                                color = ext.gold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }

                                    val inRange = if (startIdx >= 0 && endIdx >= startIdx) {
                                        ayahIdx in startIdx..endIdx
                                    } else {
                                        ayah.surahNumber == startSurah && ayah.ayahNumber in startAyah..endAyah
                                    }

                                    val ayahBg = if (inRange) ext.mushafHighlight else Color.Transparent
                                    val ayahBorder = if (inRange) ext.gold.copy(alpha = 0.28f) else Color.Transparent

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ayahBg)
                                            .border(1.dp, ayahBorder, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            ayah.words.forEachIndexed { wordIdx, word ->
                                                val mistake = mistakes.firstOrNull {
                                                    it.surahNumber == ayah.surahNumber &&
                                                        it.ayahNumber == ayah.ayahNumber &&
                                                        it.wordIndex == wordIdx
                                                }
                                                val mistakeColor = mistake?.let { mistakeColorFor(it.type) }

                                                Text(
                                                    text = word,
                                                    fontFamily = UthmaniFontFamily,
                                                    fontSize = mushafFontSp.sp,
                                                    lineHeight = (mushafFontSp * 1.75f).sp,
                                                    color = mistakeColor ?: MaterialTheme.colorScheme.onBackground,
                                                    textDecoration = if (mistakeColor != null) TextDecoration.Underline else TextDecoration.None,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            mistakeColor?.copy(alpha = 0.18f) ?: Color.Transparent
                                                        )
                                                        .clickable {
                                                            selectedWord = WordTarget(
                                                                surahNumber = ayah.surahNumber,
                                                                ayahNumber = ayah.ayahNumber,
                                                                wordIndex = wordIdx,
                                                                wordText = word
                                                            )
                                                        }
                                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                                        .testTag("mushaf_word_${ayah.ayahNumber}_$wordIdx")
                                                )
                                            }

                                            // Tappable Decorated Ayah Number ﴿١٥﴾
                                            Surface(
                                                onClick = { selectedAyahForRange = ayah },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (inRange) ext.gold.copy(alpha = 0.22f) else ext.surfaceElevated,
                                                border = BorderStroke(1.dp, ext.gold.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .align(Alignment.CenterVertically)
                                                    .testTag("mushaf_ayah_num_${ayah.ayahNumber}")
                                            ) {
                                                Text(
                                                    text = QuranMetadata.decoratedAyahNumber(ayah.ayahNumber),
                                                    fontFamily = UthmaniFontFamily,
                                                    fontSize = (mushafFontSp - 4).coerceAtLeast(16).sp,
                                                    color = ext.gold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // 5-Mistake Popup Modal (2 rows: Hifz row + Tajweed row) when tapping any Quranic word
    selectedWord?.let { target ->
        val existingMistake = mistakes.firstOrNull {
            it.surahNumber == target.surahNumber &&
                it.ayahNumber == target.ayahNumber &&
                it.wordIndex == target.wordIndex
        }

        fun applyMistake(type: MistakeType) {
            pushUndo()
            mistakes.removeAll {
                it.surahNumber == target.surahNumber &&
                    it.ayahNumber == target.ayahNumber &&
                    it.wordIndex == target.wordIndex
            }
            mistakes.add(
                WordMistake(
                    surahNumber = target.surahNumber,
                    ayahNumber = target.ayahNumber,
                    wordIndex = target.wordIndex,
                    wordText = target.wordText,
                    type = type
                )
            )
            selectedWord = null
        }

        AlertDialog(
            onDismissRequest = { selectedWord = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = target.wordText,
                        fontFamily = UthmaniFontFamily,
                        fontSize = 28.sp,
                        color = ext.gold
                    )
                    IconButton(onClick = { selectedWord = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = s.close)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Row 1: Hifz mistakes (Forgot, Hesitation, Substitution)
                    Text(
                        text = s.hifzMistakesGroup,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MistakeChoiceChip(
                            label = s.mistakeLabel(MistakeType.FORGOT),
                            deduction = "-${deductions.forgot}",
                            color = MistakeForgotRed,
                            selected = existingMistake?.type == MistakeType.FORGOT,
                            modifier = Modifier.weight(1f),
                            onClick = { applyMistake(MistakeType.FORGOT) }
                        )
                        MistakeChoiceChip(
                            label = s.mistakeLabel(MistakeType.HESITATION),
                            deduction = "-${deductions.hesitation}",
                            color = MistakeHesitationOrange,
                            selected = existingMistake?.type == MistakeType.HESITATION,
                            modifier = Modifier.weight(1f),
                            onClick = { applyMistake(MistakeType.HESITATION) }
                        )
                        MistakeChoiceChip(
                            label = s.mistakeLabel(MistakeType.SUBSTITUTION),
                            deduction = "-${deductions.substitution}",
                            color = MistakeSubstitutionPurple,
                            selected = existingMistake?.type == MistakeType.SUBSTITUTION,
                            modifier = Modifier.weight(1f),
                            onClick = { applyMistake(MistakeType.SUBSTITUTION) }
                        )
                    }

                    // Row 2: Tajweed & Performance mistakes (Tajweed, Atash)
                    Text(
                        text = s.tajweedMistakesGroup,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MistakeChoiceChip(
                            label = s.mistakeLabel(MistakeType.TAJWEED),
                            deduction = "-${deductions.tajweed}",
                            color = MistakeTajweedSky,
                            selected = existingMistake?.type == MistakeType.TAJWEED,
                            modifier = Modifier.weight(1f),
                            onClick = { applyMistake(MistakeType.TAJWEED) }
                        )
                        MistakeChoiceChip(
                            label = s.mistakeLabel(MistakeType.ATASH),
                            deduction = "-${deductions.atash}",
                            color = MistakeAtashEmerald,
                            selected = existingMistake?.type == MistakeType.ATASH,
                            modifier = Modifier.weight(1f),
                            onClick = { applyMistake(MistakeType.ATASH) }
                        )
                    }

                    if (existingMistake != null) {
                        OutlinedButton(
                            onClick = {
                                pushUndo()
                                mistakes.removeAll {
                                    it.surahNumber == target.surahNumber &&
                                        it.ayahNumber == target.ayahNumber &&
                                        it.wordIndex == target.wordIndex
                                }
                                selectedWord = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ext.errorRed.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.errorRed)
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.removeMistake)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Ayah Range Quick Menu when tapping any Ayah number ﴿١٥﴾
    selectedAyahForRange?.let { ayah ->
        AlertDialog(
            onDismissRequest = { selectedAyahForRange = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${ayah.surahNameAr} · ${QuranMetadata.decoratedAyahNumber(ayah.ayahNumber)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.gold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            pushUndo()
                            startSurah = ayah.surahNumber
                            startAyah = ayah.ayahNumber
                            if (endSurah < startSurah || (endSurah == startSurah && endAyah < startAyah)) {
                                endSurah = ayah.surahNumber
                                endAyah = ayah.ayahNumber
                            }
                            selectedAyahForRange = null
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(s.startRecitationHere)
                    }
                    OutlinedButton(
                        onClick = {
                            pushUndo()
                            endSurah = ayah.surahNumber
                            endAyah = ayah.ayahNumber
                            if (startSurah > endSurah || (startSurah == endSurah && startAyah > endAyah)) {
                                startSurah = ayah.surahNumber
                                startAyah = ayah.ayahNumber
                            }
                            selectedAyahForRange = null
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(s.endRecitationHere)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedAyahForRange = null }) { Text(s.cancel) }
            }
        )
    }

    // Surah & Page Jump Dialog (Pages 1..604 and All 114 Surahs)
    if (showJumpDialog) {
        var pageInput by remember { mutableStateOf(currentPage.toString()) }
        var surahSearch by remember { mutableStateOf("") }
        val filteredSurahs = remember(surahSearch) {
            val q = surahSearch.trim()
            if (q.isEmpty()) QuranMetadata.surahs
            else QuranMetadata.surahs.filter {
                it.nameAr.contains(q, ignoreCase = true) ||
                    it.shortNameAr.contains(q, ignoreCase = true) ||
                    it.nameEn.contains(q, ignoreCase = true) ||
                    it.number.toString() == q
            }
        }

        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(s.selectSurahOrPage) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { if (it.length <= 3) pageInput = it.filter(Char::isDigit) },
                            label = { Text("${s.pageLabel} (1–604)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val p = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: currentPage
                                currentPage = p
                                showJumpDialog = false
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text(if (s.isArabic) "انتقال" else "Go")
                        }
                    }

                    HorizontalDivider(color = ext.cardBorder)

                    OutlinedTextField(
                        value = surahSearch,
                        onValueChange = { surahSearch = it },
                        placeholder = { Text(if (s.isArabic) "ابحث عن سورة..." else "Search Surah...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            Surface(
                                onClick = {
                                    currentPage = surah.startPage
                                    showJumpDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = ext.surfaceElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${surah.number}. ${if (s.isArabic) surah.nameAr else surah.nameEn}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${s.pageLabel} ${surah.startPage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.gold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun MistakeChoiceChip(
    label: String,
    deduction: String,
    color: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color.copy(alpha = 0.28f) else color.copy(alpha = 0.13f),
        border = BorderStroke(if (selected) 2.dp else 1.dp, color)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = deduction,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.85f)
            )
        }
    }
}

fun mistakeColorFor(type: MistakeType): Color = when (type) {
    MistakeType.FORGOT -> MistakeForgotRed
    MistakeType.HESITATION -> MistakeHesitationOrange
    MistakeType.SUBSTITUTION -> MistakeSubstitutionPurple
    MistakeType.TAJWEED -> MistakeTajweedSky
    MistakeType.ATASH -> MistakeAtashEmerald
}
