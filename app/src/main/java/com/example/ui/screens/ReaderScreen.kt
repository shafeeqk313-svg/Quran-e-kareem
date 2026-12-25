package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.data.PDF_PAGE_COVER
import com.example.data.PDF_PAGE_SURAH_INDEX
import com.example.data.PDF_PAGE_WAQF_SIGNS
import com.example.data.TOTAL_MUSHAF_PAGES
import com.example.data.UserPreferences
import com.example.data.displayPageNumberUrdu
import com.example.data.displayPageTitleUrdu
import com.example.data.paraForPdfPage
import com.example.data.pdfPageFromPrintedPage
import com.example.data.printedMushafPage
import com.example.ui.VolumeKeyEvent
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppColorTheme
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.QuranTheme
import com.example.util.normalizeDigitsToAscii
import com.example.util.toUrduDigits
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    initialPage: Int,
    totalPdfPages: Int,
    preferences: UserPreferences,
    volumeEvents: SharedFlow<VolumeKeyEvent>,
    getCachedPdfPage: (Int) -> Bitmap?,
    loadPdfPage: suspend (Int) -> Bitmap?,
    onPageChanged: (Int) -> Unit,
    onBookmarkPage: (Int) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = QuranTheme.palette
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val safePageCount = totalPdfPages.coerceAtLeast(1)
    val safeInitialIndex = (initialPage - 1).coerceIn(0, safePageCount - 1)
    val pagerState = rememberPagerState(
        initialPage = safeInitialIndex,
        pageCount = { safePageCount },
    )

    var controlsVisible by remember { mutableStateOf(true) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showPageJumpDialog by remember { mutableStateOf(false) }

    val currentPdfPage = pagerState.currentPage + 1
    val currentPara = paraForPdfPage(currentPdfPage)
    val currentPrintedPage = printedMushafPage(currentPdfPage)
    val currentTitleText = if (currentPrintedPage != null) {
        currentPara.startingSurahUrdu
    } else {
        displayPageTitleUrdu(currentPdfPage)
    }
    val currentSubtitleText = if (currentPrintedPage != null) {
        "${stringResource(R.string.para_label)} ${currentPara.number.toUrduDigits()} • ${stringResource(R.string.page_label)} ${currentPrintedPage.toUrduDigits()} ${stringResource(R.string.of_pages)}"
    } else {
        "${displayPageTitleUrdu(currentPdfPage)} • پی ڈی ایف ${currentPdfPage.toUrduDigits()} / ${safePageCount.toUrduDigits()}"
    }

    BackHandler(onBack = onBack)

    // Keep screen on while reading if enabled
    DisposableEffect(preferences.keepScreenOn, view) {
        val window = (view.context as? Activity)?.window
        if (preferences.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Toggle true edge-to-edge system fullscreen mode (including camera cutout area)
    DisposableEffect(isFullScreen, view) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            if (isFullScreen) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    }
                }
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            val w = (view.context as? Activity)?.window
            if (w != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    w.attributes = w.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    }
                }
                WindowCompat.getInsetsController(w, view).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Track page changes and persist last-read automatically
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage + 1 }
            .distinctUntilChanged()
            .collect { pdfPage ->
                onPageChanged(pdfPage)
            }
    }

    // Listen to physical Volume Up / Volume Down events for hands-free page turns
    LaunchedEffect(volumeEvents, safePageCount) {
        volumeEvents.collect { event ->
            val targetIndex = when (event) {
                VolumeKeyEvent.NextPage -> (pagerState.currentPage + 1).coerceAtMost(safePageCount - 1)
                VolumeKeyEvent.PreviousPage -> (pagerState.currentPage - 1).coerceAtLeast(0)
            }
            if (targetIndex != pagerState.currentPage) {
                pagerState.animateScrollToPage(targetIndex)
            }
        }
    }

    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pdfColorFilter = remember(preferences.colorTheme) { colorFilterForTheme(preferences.colorTheme) }
    val paperBackdropColor = remember(preferences.colorTheme) {
        paperBackdropForTheme(preferences.colorTheme)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.pageBackground),
    ) {
        // HorizontalPager inherits RTL direction so right-to-left swiping matches the real 15-line Mushaf
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { pageIndex ->
            val pdfPage = pageIndex + 1

            PdfMushafPage(
                pdfPage = pdfPage,
                isFullScreen = isFullScreen,
                topInsetPadding = when {
                    isFullScreen -> 0.dp
                    controlsVisible -> statusTopPadding + 66.dp
                    else -> statusTopPadding + 6.dp
                },
                bottomInsetPadding = when {
                    isFullScreen -> 0.dp
                    controlsVisible -> navBottomPadding + 114.dp
                    else -> navBottomPadding + 8.dp
                },
                paperBackdropColor = paperBackdropColor,
                colorFilter = pdfColorFilter,
                getCachedPdfPage = getCachedPdfPage,
                loadPdfPage = loadPdfPage,
                onTapPage = { controlsVisible = !controlsVisible },
            )
        }

        // Top Floating Chrome Bar (hidden completely in Full Screen mode so only ON/OFF buttons show on tap)
        AnimatedVisibility(
            visible = !isFullScreen && controlsVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = palette.primary.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = palette.onPrimary,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showPageJumpDialog = true }
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = currentTitleText,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = currentSubtitleText,
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 11.sp,
                            color = palette.onPrimary.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = {
                            onBookmarkPage(currentPdfPage)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(
                                        R.string.bookmark_saved_toast,
                                        displayPageTitleUrdu(currentPdfPage),
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("reader_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdded,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = palette.heroAccentColor,
                        )
                    }

                    IconButton(
                        onClick = onOpenThemes,
                        modifier = Modifier.testTag("reader_theme_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = stringResource(R.string.action_themes),
                            tint = palette.onPrimary,
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("reader_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                            tint = palette.onPrimary,
                        )
                    }
                }
            }
        }

        // Bottom Controls Bar (Full Screen ON / OFF + Prev/Jump/Next)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = palette.surface.copy(alpha = 0.97f),
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Row 1: Full Screen ON / Full Screen OFF explicit options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Full Screen ON button ("فل اسکرین آن")
                        Surface(
                            color = if (isFullScreen) {
                                palette.primary
                            } else {
                                palette.surfaceVariant
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = if (isFullScreen) {
                                BorderStroke(1.dp, palette.secondary)
                            } else {
                                BorderStroke(1.dp, palette.outline.copy(alpha = 0.45f))
                            },
                            onClick = {
                                if (isFullScreen) {
                                    controlsVisible = false
                                } else {
                                    isFullScreen = true
                                    controlsVisible = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reader_fullscreen_on_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = stringResource(R.string.fullscreen_on),
                                    tint = if (isFullScreen) palette.onPrimary else palette.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.fullscreen_on),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isFullScreen) palette.onPrimary else palette.onSurfaceVariant,
                                )
                            }
                        }

                        // Full Screen OFF button ("فل اسکرین آف")
                        Surface(
                            color = if (isFullScreen) {
                                palette.secondary
                            } else {
                                palette.secondaryContainer
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.85f)),
                            onClick = {
                                isFullScreen = false
                                controlsVisible = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reader_fullscreen_off_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FullscreenExit,
                                    contentDescription = stringResource(R.string.fullscreen_off),
                                    tint = if (isFullScreen) palette.onSecondary else palette.onSecondaryContainer,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.fullscreen_off),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isFullScreen) palette.onSecondary else palette.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    // Row 2: Shown ONLY in normal mode — in Full Screen mode, tapping reveals ONLY ON / OFF
                    if (!isFullScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(
                                onClick = {
                                    if (pagerState.currentPage > 0) {
                                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                    }
                                },
                                enabled = pagerState.currentPage > 0,
                                modifier = Modifier.testTag("reader_prev_page_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.action_prev_page),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Surface(
                                color = palette.primaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                onClick = { showPageJumpDialog = true },
                                modifier = Modifier.testTag("reader_page_jump_chip"),
                            ) {
                                Text(
                                    text = if (currentPrintedPage != null) {
                                        "${currentPrintedPage.toUrduDigits()} / ${TOTAL_MUSHAF_PAGES.toUrduDigits()}"
                                    } else {
                                        displayPageNumberUrdu(currentPdfPage)
                                    },
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = palette.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }

                            TextButton(
                                onClick = {
                                    if (pagerState.currentPage < safePageCount - 1) {
                                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                    }
                                },
                                enabled = pagerState.currentPage < safePageCount - 1,
                                modifier = Modifier.testTag("reader_next_page_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.action_next_page),
                                    fontFamily = NotoNaskhFontFamily,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Snackbar for bookmark confirmations
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (controlsVisible) 124.dp else 20.dp),
        )
    }

    if (showPageJumpDialog) {
        PageJumpDialog(
            currentPdfPage = currentPdfPage,
            onDismiss = { showPageJumpDialog = false },
            onJumpPdfPage = { targetPdfPage ->
                showPageJumpDialog = false
                scope.launch {
                    pagerState.animateScrollToPage((targetPdfPage - 1).coerceIn(0, safePageCount - 1))
                }
            },
        )
    }
}

@Composable
private fun PdfMushafPage(
    pdfPage: Int,
    isFullScreen: Boolean,
    topInsetPadding: Dp,
    bottomInsetPadding: Dp,
    paperBackdropColor: Color,
    colorFilter: ColorFilter?,
    getCachedPdfPage: (Int) -> Bitmap?,
    loadPdfPage: suspend (Int) -> Bitmap?,
    onTapPage: () -> Unit,
) {
    val palette = QuranTheme.palette
    var retryToken by remember(pdfPage) { mutableIntStateOf(0) }
    var isFailed by remember(pdfPage, retryToken) { mutableStateOf(false) }

    val bitmapState = produceState<Bitmap?>(
        initialValue = getCachedPdfPage(pdfPage),
        key1 = pdfPage,
        key2 = retryToken,
    ) {
        if (value == null) {
            val loaded = loadPdfPage(pdfPage)
            value = loaded
            isFailed = loaded == null
        }
    }

    val sidePadding = if (isFullScreen) 0.dp else 6.dp
    val cornerRadius = if (isFullScreen) 0.dp else 12.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topInsetPadding, bottom = bottomInsetPadding, start = sidePadding, end = sidePadding),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isFullScreen) Modifier else Modifier.widthIn(max = 760.dp))
                .clip(RoundedCornerShape(cornerRadius))
                .background(paperBackdropColor)
                .then(
                    if (isFullScreen) {
                        Modifier
                    } else {
                        Modifier.border(
                            width = 1.dp,
                            color = palette.pageBorderOuter.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(cornerRadius),
                        )
                    }
                )
                .pointerInput(pdfPage) {
                    detectTapGestures(
                        onTap = { onTapPage() },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            val renderedBitmap = bitmapState.value
            when {
                renderedBitmap != null -> {
                    Image(
                        bitmap = renderedBitmap.asImageBitmap(),
                        contentDescription = stringResource(
                            R.string.mushaf_page_desc,
                            displayPageTitleUrdu(pdfPage),
                        ),
                        contentScale = if (isFullScreen) {
                            ContentScale.FillBounds
                        } else {
                            ContentScale.Fit
                        },
                        colorFilter = colorFilter,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                isFailed -> {
                    PageErrorView(onRetry = { retryToken += 1 })
                }

                else -> {
                    PageLoadingIndicator(pdfPage = pdfPage)
                }
            }
        }
    }
}

private fun colorFilterForTheme(theme: AppColorTheme): ColorFilter? = when (theme) {
    AppColorTheme.EMERALD -> null // Original pristine King Fahd Complex scan colors
    AppColorTheme.PARCHMENT -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.96f, 0f, 0f, 0f, 0f,
                0f, 0.91f, 0f, 0f, 0f,
                0f, 0f, 0.80f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
    )
    AppColorTheme.NIGHT -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                -0.88f, 0f, 0f, 0f, 236f,
                0f, -0.86f, 0f, 0f, 234f,
                0f, 0f, -0.82f, 0f, 222f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
    )
    AppColorTheme.SAPPHIRE -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.95f, 0f, 0f, 0f, 0f,
                0f, 0.97f, 0f, 0f, 0f,
                0f, 0f, 1.00f, 0f, 2f,
                0f, 0f, 0f, 1f, 0f,
            )
        )
    )
}

private fun paperBackdropForTheme(theme: AppColorTheme): Color = when (theme) {
    AppColorTheme.EMERALD -> Color.White
    AppColorTheme.PARCHMENT -> Color(0xFFF5E8CC)
    AppColorTheme.NIGHT -> Color(0xFF0C1110)
    AppColorTheme.SAPPHIRE -> Color(0xFFF2F7FF)
}

@Composable
private fun PageLoadingIndicator(pdfPage: Int) {
    val palette = QuranTheme.palette
    val para = paraForPdfPage(pdfPage)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        CircularProgressIndicator(
            color = palette.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(38.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.reader_loading),
            fontFamily = NotoNaskhFontFamily,
            fontSize = 14.sp,
            color = palette.onSurfaceVariant,
        )
        Text(
            text = if (printedMushafPage(pdfPage) != null) {
                "${stringResource(R.string.para_label)} ${para.number.toUrduDigits()} • ${displayPageTitleUrdu(pdfPage)}"
            } else {
                displayPageTitleUrdu(pdfPage)
            },
            fontFamily = NotoNaskhFontFamily,
            fontSize = 12.sp,
            color = palette.onSurfaceVariant.copy(alpha = 0.78f),
        )
    }
}

@Composable
private fun PageErrorView(
    onRetry: () -> Unit,
) {
    val palette = QuranTheme.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Surface(
            color = palette.surfaceVariant,
            shape = CircleShape,
            modifier = Modifier.size(60.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.reader_error_offline),
            fontFamily = NotoNaskhFontFamily,
            fontSize = 14.sp,
            color = palette.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
            ),
            modifier = Modifier.testTag("reader_retry_button"),
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_retry),
                fontFamily = NotoNaskhFontFamily,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun PageJumpDialog(
    currentPdfPage: Int,
    onDismiss: () -> Unit,
    onJumpPdfPage: (Int) -> Unit,
) {
    val palette = QuranTheme.palette
    val initialDisplay = printedMushafPage(currentPdfPage)?.toString() ?: "2"
    var input by remember { mutableStateOf(initialDisplay) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = stringResource(R.string.reader_page_jump_title),
                fontFamily = NotoNaskhFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = palette.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        isError = false
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.reader_page_jump_hint),
                            fontFamily = NotoNaskhFontFamily,
                        )
                    },
                    isError = isError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("page_jump_input"),
                )
                if (isError) {
                    Text(
                        text = stringResource(R.string.reader_page_jump_error),
                        fontFamily = NotoNaskhFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                // Quick shortcuts to special pages included inside the attached PDF
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { onJumpPdfPage(PDF_PAGE_COVER) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("jump_cover_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.quick_cover),
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = { onJumpPdfPage(PDF_PAGE_SURAH_INDEX) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("jump_index_button"),
                    ) {
                        Text(
                            text = "سورتیں",
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = { onJumpPdfPage(PDF_PAGE_WAQF_SIGNS) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("jump_waqf_button"),
                    ) {
                        Text(
                            text = "اوقاف",
                            fontFamily = NotoNaskhFontFamily,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = input.trim().normalizeDigitsToAscii().toIntOrNull()
                    if (parsed != null && parsed in 2..TOTAL_MUSHAF_PAGES) {
                        onJumpPdfPage(pdfPageFromPrintedPage(parsed))
                    } else {
                        isError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                ),
                modifier = Modifier.testTag("page_jump_confirm_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_jump_page),
                    fontFamily = NotoNaskhFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    fontFamily = NotoNaskhFontFamily,
                    color = palette.onSurfaceVariant,
                )
            }
        },
    )
}
