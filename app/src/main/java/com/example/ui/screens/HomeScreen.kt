package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FIRST_MUSHAF_PDF_PAGE
import com.example.data.ParaInfo
import com.example.data.UserPreferences
import com.example.data.displayPageNumberUrdu
import com.example.data.paraForPdfPage
import com.example.ui.components.EightPointStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.QuranTheme
import com.example.util.toUrduDigits
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    paras: List<ParaInfo>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onContinueReading: () -> Unit,
    onOpenPara: (ParaInfo) -> Unit,
    onOpenCover: () -> Unit,
    onOpenSurahIndex: () -> Unit,
    onOpenWaqfSigns: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenReminder: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = QuranTheme.palette
    val lastReadPara = paraForPdfPage(preferences.lastReadPage)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isParasTabActive by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    Scaffold(
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            HomeBottomNavigationBar(
                isParasSelected = isParasTabActive,
                reminderEnabled = preferences.reminderEnabled,
                onSelectHome = {
                    scope.launch { listState.animateScrollToItem(0) }
                },
                onSelectParas = {
                    scope.launch { listState.animateScrollToItem(2) }
                },
                onOpenReminder = onOpenReminder,
                onOpenSettings = onOpenSettings,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
        ) {
            val isWideScreen = maxWidth >= 600.dp

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 1. Compact Header with unobstructed Al-Nibras logo + small Last Read Card below it
                item(key = "hero_and_last_read") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HeroHeaderBanner(
                            onOpenThemes = onOpenThemes,
                        )

                        LastReadCard(
                            preferences = preferences,
                            lastReadPara = lastReadPara,
                            onContinueReading = onContinueReading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 16.dp)
                                .padding(top = 12.dp),
                        )
                    }
                }

            // 2. Quick-access chips for the attached PDF's Cover, Printed Surah Index & Waqf Signs
            item(key = "pdf_quick_links") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickPdfChip(
                        icon = Icons.Default.AutoAwesome,
                        label = stringResource(R.string.quick_cover),
                        onClick = onOpenCover,
                        testTag = "quick_cover_chip",
                        modifier = Modifier.weight(1f),
                    )
                    QuickPdfChip(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        label = stringResource(R.string.quick_surah_index),
                        onClick = onOpenSurahIndex,
                        testTag = "quick_surah_index_chip",
                        modifier = Modifier.weight(1.3f),
                    )
                    QuickPdfChip(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = stringResource(R.string.quick_waqf_signs),
                        onClick = onOpenWaqfSigns,
                        testTag = "quick_waqf_signs_chip",
                        modifier = Modifier.weight(1.1f),
                    )
                }
            }

            // 3. Section Header + Search Field for 30 Paras ("۳۰ پاروں کی فہرست")
            item(key = "paras_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 16.dp)
                        .padding(top = 18.dp, bottom = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.all_paras_title),
                                fontFamily = NotoNaskhFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = palette.onBackground,
                            )
                        }

                        Surface(
                            color = palette.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OfflinePin,
                                    contentDescription = null,
                                    tint = palette.onSecondaryContainer,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.cached_pages_count),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_paras_hint),
                                fontFamily = NotoNaskhFontFamily,
                                fontSize = 14.sp,
                                color = palette.onSurfaceVariant,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = palette.primary,
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.action_close),
                                        tint = palette.onSurfaceVariant,
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.primary,
                            unfocusedBorderColor = palette.outline.copy(alpha = 0.7f),
                            focusedContainerColor = palette.cardElevated,
                            unfocusedContainerColor = palette.surface,
                            focusedTextColor = palette.onSurface,
                            unfocusedTextColor = palette.onSurface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_paras_input"),
                    )
                }
            }

            // 3. Empty search state
            if (paras.isEmpty()) {
                item(key = "empty_search") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = palette.outline,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.no_search_results),
                            fontFamily = NotoNaskhFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = palette.onBackground,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.no_search_results_tip),
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 13.sp,
                            color = palette.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (isWideScreen) {
                val rows = paras.chunked(2)
                items(
                    items = rows,
                    key = { row -> "row_${row.first().number}" },
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp)
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (para in rowItems) {
                            ParaCard(
                                para = para,
                                isLastRead = para.number == lastReadPara.number,
                                onClick = { onOpenPara(para) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(
                    items = paras,
                    key = { it.number },
                ) { para ->
                    ParaCard(
                        para = para,
                        isLastRead = para.number == lastReadPara.number,
                        onClick = { onOpenPara(para) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun HomeBottomNavigationBar(
    isParasSelected: Boolean,
    reminderEnabled: Boolean,
    onSelectHome: () -> Unit,
    onSelectParas: () -> Unit,
    onOpenReminder: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = QuranTheme.palette
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = palette.onSecondary,
        selectedTextColor = palette.heroAccentColor,
        indicatorColor = palette.heroAccentColor,
        unselectedIconColor = palette.heroTextColor.copy(alpha = 0.78f),
        unselectedTextColor = palette.heroTextColor.copy(alpha = 0.78f),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = palette.heroAccentColor.copy(alpha = 0.35f), thickness = 1.dp)
        NavigationBar(
            containerColor = palette.primary,
            contentColor = palette.heroTextColor,
            tonalElevation = 0.dp,
        ) {
            NavigationBarItem(
                selected = !isParasSelected,
                onClick = onSelectHome,
                icon = {
                    Icon(
                        imageVector = if (!isParasSelected) Icons.Default.Home else Icons.Outlined.Home,
                        contentDescription = stringResource(R.string.nav_home),
                    )
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_home),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_home"),
            )

            NavigationBarItem(
                selected = isParasSelected,
                onClick = onSelectParas,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = stringResource(R.string.nav_paras),
                    )
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_paras),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_paras"),
            )

            NavigationBarItem(
                selected = false,
                onClick = onOpenReminder,
                icon = {
                    Box {
                        Icon(
                            imageVector = if (reminderEnabled) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Outlined.Notifications
                            },
                            contentDescription = stringResource(R.string.nav_reminder),
                            tint = if (reminderEnabled) {
                                palette.heroAccentColor
                            } else {
                                palette.heroTextColor.copy(alpha = 0.78f)
                            },
                        )
                        if (reminderEnabled) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .background(palette.heroAccentColor, CircleShape),
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_reminder),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_reminder"),
            )

            NavigationBarItem(
                selected = false,
                onClick = onOpenSettings,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                    )
                },
                label = {
                    Text(
                        text = stringResource(R.string.nav_settings),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = itemColors,
                modifier = Modifier.testTag("bottom_nav_settings"),
            )
        }
    }
}

@Composable
private fun HeroHeaderBanner(
    onOpenThemes: () -> Unit,
) {
    val palette = QuranTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_logo_bg)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.bannerTintStart,
                        palette.bannerTintEnd,
                    ),
                ),
            )
            .statusBarsPadding()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Slim top bar above the logo so nothing covers the Al-Nibras artwork
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
            ) {
                IconButton(
                    onClick = onOpenThemes,
                    modifier = Modifier.testTag("home_theme_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = stringResource(R.string.action_themes),
                        tint = palette.heroAccentColor,
                    )
                }
            }

            Text(
                text = stringResource(R.string.app_name),
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.heroTextColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        // Smaller, completely clear Al-Nibras logo with nothing overlaid on top
        AsyncImage(
            model = R.drawable.img_hero_logo_bg,
            contentDescription = stringResource(R.string.hero_banner_desc),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .border(1.5.dp, palette.heroAccentColor.copy(alpha = 0.6f), CircleShape),
        )
    }
}

@Composable
private fun LastReadCard(
    preferences: UserPreferences,
    lastReadPara: ParaInfo,
    onContinueReading: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = QuranTheme.palette
    val pageText = displayPageNumberUrdu(preferences.lastReadPage)
    val paraText = lastReadPara.number.toUrduDigits()

    Card(
        modifier = modifier
            .testTag("last_read_card")
            .clickable(onClick = onContinueReading),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Single compact line: Last read label • Page • Para
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = palette.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "آخری بار پڑھا گیا  •  ${stringResource(R.string.page_label)} $pageText  •  ${stringResource(R.string.para_label)} $paraText",
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Compact Continue Reading button right underneath
            Button(
                onClick = onContinueReading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("continue_reading_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (preferences.lastReadPage > FIRST_MUSHAF_PDF_PAGE) {
                        stringResource(R.string.continue_reading)
                    } else {
                        stringResource(R.string.start_reading)
                    },
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ParaCard(
    para: ParaInfo,
    isLastRead: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = QuranTheme.palette

    Card(
        modifier = modifier
            .testTag("para_card_${para.number}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLastRead) {
                palette.primaryContainer.copy(alpha = 0.42f)
            } else {
                palette.cardElevated
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLastRead) 3.dp else 1.dp),
        border = BorderStroke(
            width = if (isLastRead) 1.5.dp else 1.dp,
            color = if (isLastRead) palette.secondary else palette.outline.copy(alpha = 0.45f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EightPointStarBadge(
                number = para.number,
                isHighlighted = isLastRead,
                size = 50.dp,
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = para.nameArabic,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isLastRead) {
                        Surface(
                            color = palette.secondary,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.currently_reading),
                                fontFamily = NotoNaskhFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.onSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stringResource(R.string.para_label)} ${para.number.toUrduDigits()} • ${para.startingSurahUrdu} (${para.startingRef})",
                    fontFamily = NotoNaskhFontFamily,
                    fontSize = 13.sp,
                    color = palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                color = palette.surfaceVariant.copy(alpha = 0.75f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.page_label),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 10.sp,
                        color = palette.onSurfaceVariant,
                    )
                    Text(
                        text = "${para.printedStartPage.toUrduDigits()}–${para.printedEndPage.toUrduDigits()}",
                        fontFamily = NotoNaskhFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPdfChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val palette = QuranTheme.palette
    Surface(
        onClick = onClick,
        color = palette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.5f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontFamily = NotoNaskhFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
