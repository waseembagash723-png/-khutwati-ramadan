package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.services.MushafRepository
import com.example.domain.services.MushafVerse
import com.example.domain.services.QuranCatalog
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.GoldSpecular
import com.example.ui.theme.MushafInk
import com.example.ui.theme.MushafInkDark
import com.example.ui.theme.MushafParchment
import com.example.ui.theme.MushafParchmentDark
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldDark
import com.example.ui.theme.PremiumGoldLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.QuranMushafFontFamily
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun MushafReaderSection(
    currentPage: Int,
    isArabic: Boolean,
    isDarkMode: Boolean,
    onPageChanged: (Int) -> Unit,
    onMarkPageRead: (Int) -> Unit,
    onBookmarkPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var fontSizeSp by remember { mutableFloatStateOf(24f) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showFullScreen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val clampedPage = currentPage.coerceIn(1, 604)
    val pagerState = rememberPagerState(
        initialPage = clampedPage - 1,
        pageCount = { 604 }
    )

    // Sync external page jumps (Surah/Juz/Bookmark selection or Mark Page Read) into the pager
    LaunchedEffect(clampedPage) {
        val targetIdx = clampedPage - 1
        if (pagerState.currentPage != targetIdx) {
            pagerState.animateScrollToPage(targetIdx)
        }
    }

    // Report user swipe gestures back to ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage + 1 }
            .distinctUntilChanged()
            .collect { settled ->
                if (settled != clampedPage) {
                    onPageChanged(settled)
                }
            }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Reader toolbar: font size, Go-To-Page, Full-Screen toggle
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, PremiumGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(18f) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.TextDecrease,
                            contentDescription = if (isArabic) "تصغير الخط" else "Decrease Font",
                            tint = GoldSpecular,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "${fontSizeSp.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(34f) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.TextIncrease,
                            contentDescription = if (isArabic) "تكبير الخط" else "Increase Font",
                            tint = GoldSpecular,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { showJumpDialog = true }
                        .testTag("mushaf_jump_page_chip"),
                    shape = RoundedCornerShape(50),
                    color = EmeraldDeep,
                    border = BorderStroke(1.2.dp, GoldSpecular)
                ) {
                    Text(
                        text = if (isArabic) "صفحة ${MushafRepository.toArabicIndic(clampedPage)} / ٦٠٤"
                        else "Page $clampedPage / 604",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldSpecular,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = { showFullScreen = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mushaf_fullscreen_button")
                ) {
                    Icon(
                        Icons.Default.Fullscreen,
                        contentDescription = if (isArabic) "وضع القراءة الكامل" else "Full Screen Mushaf",
                        tint = GoldSpecular
                    )
                }
            }
        }

        // Swipeable RTL Mushaf Pager (right-to-left page turn just like real printed Mushaf)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mushaf_horizontal_pager")
            ) { pageIndex ->
                val pageNum = pageIndex + 1
                MushafSinglePageCard(
                    pageNumber = pageNum,
                    fontSizeSp = fontSizeSp,
                    isArabic = isArabic,
                    isDarkMode = isDarkMode,
                    minHeightDp = 460,
                    onPrevPage = {
                        if (pageNum > 1) scope.launch { pagerState.animateScrollToPage(pageIndex - 1) }
                    },
                    onNextPage = {
                        if (pageNum < 604) scope.launch { pagerState.animateScrollToPage(pageIndex + 1) }
                    },
                    onMarkPageRead = { onMarkPageRead(pageNum) },
                    onBookmark = { onBookmarkPage(pageNum) }
                )
            }
        }
    }

    if (showJumpDialog) {
        var pageInput by remember(clampedPage) { mutableStateOf(clampedPage.toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text(if (isArabic) "الانتقال إلى صفحة المصحف" else "Go to Mushaf Page") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { ch -> pageInput = ch.filter { it.isDigit() }.take(3) },
                    label = { Text(if (isArabic) "رقم الصفحة (1 - 604)" else "Page Number (1 - 604)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: clampedPage
                        onPageChanged(target)
                        showJumpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = EmeraldDeep)
                ) {
                    Text(if (isArabic) "انتقال" else "Go", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = GoldSpecular)
                }
            }
        )
    }

    if (showFullScreen) {
        FullScreenMushafDialog(
            initialPage = clampedPage,
            fontSizeSp = fontSizeSp,
            isArabic = isArabic,
            isDarkMode = isDarkMode,
            onFontSizeChange = { fontSizeSp = it },
            onPageChanged = onPageChanged,
            onMarkPageRead = onMarkPageRead,
            onBookmark = onBookmarkPage,
            onDismiss = { showFullScreen = false }
        )
    }
}

@Composable
private fun MushafSinglePageCard(
    pageNumber: Int,
    fontSizeSp: Float,
    isArabic: Boolean,
    isDarkMode: Boolean,
    minHeightDp: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onMarkPageRead: () -> Unit,
    onBookmark: () -> Unit
) {
    val context = LocalContext.current
    val verses by produceState<List<MushafVerse>?>(initialValue = null, key1 = pageNumber) {
        value = MushafRepository.loadPage(context, pageNumber)
    }

    val dark = isDarkMode || isSystemInDarkTheme()
    val paperColor = if (dark) MushafParchmentDark else MushafParchment
    val inkColor = if (dark) MushafInkDark else MushafInk
    val markerColor = if (dark) PremiumGold else PremiumGoldDark

    val primarySurah = remember(pageNumber, verses) {
        val firstSurahNum = verses?.firstOrNull()?.surahNumber
        if (firstSurahNum != null) QuranCatalog.surahByNumber(firstSurahNum)
        else QuranCatalog.surahByPage(pageNumber)
    }
    val juz = remember(pageNumber, verses) {
        verses?.firstOrNull()?.juz ?: QuranCatalog.juzForPage(pageNumber)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(2.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = paperColor),
        border = BorderStroke(2.dp, PremiumGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .border(1.dp, EmeraldSecondary.copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeightDp.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Mushaf Page Header: Surah Name & Juz
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "سُورَةُ ${primarySurah.nameAr}",
                            fontFamily = QuranMushafFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dark) PremiumGold else EmeraldDeep
                        )
                        Text(
                            text = "الجزء ${MushafRepository.toArabicIndic(juz)}",
                            fontFamily = QuranMushafFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = markerColor
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = PremiumGold.copy(alpha = 0.55f), thickness = 1.dp)
                    Spacer(Modifier.height(10.dp))
                }

                // Authentic Uthmani Mushaf Content
                if (verses == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PremiumGold)
                    }
                } else {
                    val pageVerses = verses.orEmpty()
                    // Group consecutive verses on this page by Surah so Surah headers appear cleanly inline!
                    val segments = remember(pageVerses) { groupVersesBySurah(pageVerses) }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        segments.forEach { (surahNum, surahVerses) ->
                            val surahInfo = QuranCatalog.surahByNumber(surahNum)
                            val startsSurahHere = surahVerses.firstOrNull()?.ayahNumber == 1
                            if (startsSurahHere) {
                                // Ornamental Surah Cartouche Banner
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(EmeraldDeep, EmeraldSecondary, EmeraldDeep)
                                            )
                                        )
                                        .border(1.2.dp, PremiumGold, RoundedCornerShape(12.dp))
                                        .padding(vertical = 8.dp, horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "سُورَةُ ${surahInfo.nameAr}",
                                        fontFamily = QuranMushafFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PremiumGoldLight,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Centered Basmalah for all Surahs except Al-Fatihah (where Basmalah is Ayah 1) & At-Tawbah (9)
                                if (surahNum != 1 && surahNum != 9) {
                                    Text(
                                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                        fontFamily = QuranMushafFontFamily,
                                        fontSize = (fontSizeSp + 1f).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dark) PremiumGoldLight else EmeraldDeep,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }

                            val annotatedText = remember(surahVerses, inkColor, markerColor) {
                                buildAnnotatedString {
                                    surahVerses.forEachIndexed { idx, v ->
                                        append(v.textAr)
                                        append(" ")
                                        withStyle(
                                            SpanStyle(
                                                color = markerColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append("﴿${MushafRepository.toArabicIndic(v.ayahNumber)}﴾")
                                        }
                                        if (idx < surahVerses.lastIndex) append(" ")
                                    }
                                }
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = annotatedText,
                                    fontFamily = QuranMushafFontFamily,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.72f).sp,
                                    color = inkColor,
                                    textAlign = if (surahNum == 1 || pageNumber >= 602) TextAlign.Center else TextAlign.Justify,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Mushaf Page Footer + Action Controls
                Column {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = PremiumGold.copy(alpha = 0.55f), thickness = 1.dp)
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onPrevPage,
                            enabled = pageNumber > 1,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = if (isArabic) "الصفحة السابقة" else "Previous Page",
                                tint = if (pageNumber > 1) (if (dark) GoldSpecular else EmeraldDeep) else markerColor.copy(alpha = 0.35f)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, PremiumGold)
                        ) {
                            Text(
                                text = MushafRepository.toArabicIndic(pageNumber),
                                fontFamily = QuranMushafFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldSpecular,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = onNextPage,
                            enabled = pageNumber < 604,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = if (isArabic) "الصفحة التالية" else "Next Page",
                                tint = if (pageNumber < 604) (if (dark) GoldSpecular else EmeraldDeep) else markerColor.copy(alpha = 0.35f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoldPrimaryButton(
                            text = if (isArabic) "أتممت قراءة الصفحة" else "Mark Page Read",
                            onClick = onMarkPageRead,
                            icon = Icons.Default.MenuBook,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_quran_page_button")
                        )
                        OutlinedButton(
                            onClick = onBookmark,
                            modifier = Modifier
                                .height(52.dp)
                                .minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(26.dp),
                            border = BorderStroke(1.dp, PremiumGold)
                        ) {
                            Icon(
                                Icons.Default.BookmarkAdd,
                                contentDescription = if (isArabic) "إضافة علامة" else "Bookmark",
                                tint = markerColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenMushafDialog(
    initialPage: Int,
    fontSizeSp: Float,
    isArabic: Boolean,
    isDarkMode: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onPageChanged: (Int) -> Unit,
    onMarkPageRead: (Int) -> Unit,
    onBookmark: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(1, 604) - 1,
        pageCount = { 604 }
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage + 1 }
            .distinctUntilChanged()
            .collect { onPageChanged(it) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isDarkMode) MushafParchmentDark else MushafParchment
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDeep)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق" else "Close",
                            tint = PureWhite
                        )
                    }
                    Text(
                        text = if (isArabic)
                            "المصحف الشريف • ص ${MushafRepository.toArabicIndic(pagerState.currentPage + 1)}"
                        else
                            "Holy Quran • Page ${pagerState.currentPage + 1} / 604",
                        color = PremiumGold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(
                            onClick = { onFontSizeChange((fontSizeSp - 2f).coerceAtLeast(16f)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.TextDecrease, contentDescription = "Smaller", tint = PureWhite)
                        }
                        IconButton(
                            onClick = { onFontSizeChange((fontSizeSp + 2f).coerceAtMost(32f)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.TextIncrease, contentDescription = "Larger", tint = PureWhite)
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { idx ->
                        val pageNum = idx + 1
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp)
                        ) {
                            MushafSinglePageCard(
                                pageNumber = pageNum,
                                fontSizeSp = fontSizeSp,
                                isArabic = isArabic,
                                isDarkMode = isDarkMode,
                                minHeightDp = 580,
                                onPrevPage = {
                                    if (pageNum > 1) scope.launch { pagerState.animateScrollToPage(idx - 1) }
                                },
                                onNextPage = {
                                    if (pageNum < 604) scope.launch { pagerState.animateScrollToPage(idx + 1) }
                                },
                                onMarkPageRead = { onMarkPageRead(pageNum) },
                                onBookmark = { onBookmark(pageNum) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun groupVersesBySurah(verses: List<MushafVerse>): List<Pair<Int, List<MushafVerse>>> {
    if (verses.isEmpty()) return emptyList()
    val groups = mutableListOf<Pair<Int, MutableList<MushafVerse>>>()
    for (v in verses) {
        if (groups.isEmpty() || groups.last().first != v.surahNumber) {
            groups.add(v.surahNumber to mutableListOf(v))
        } else {
            groups.last().second.add(v)
        }
    }
    return groups
}
