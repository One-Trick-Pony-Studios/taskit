package me.bhaad.taskit.ui.screens

import android.app.StatusBarManager
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.AdsClick
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.bhaad.taskit.R
import me.bhaad.taskit.ui.theme.OnboardingBgBottom
import me.bhaad.taskit.ui.theme.OnboardingBgTop
import me.bhaad.taskit.ui.theme.TaskItGreen

data class OnboardingStep(
    @param:DrawableRes val imageRes: Int? = null,
    val title: String,
    val description: String,
    val highlightRect: Rect? = null, // Proportional coordinates (0f..1f)
    val tip: String? = null,
    val isTextOnly: Boolean = false,
    val isEnableTileStep: Boolean = false,
    val icon: ImageVector? = null
)

@Composable
fun OnboardingScreen(
    onRequestAddTile: ((Int) -> Unit) -> Unit,
    onExit: () -> Unit
) {
    val isApi33Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val getStartedTitle = stringResource(R.string.get_started)
    val welcomeDesc = stringResource(R.string.welcome_description)
    val method1Title = stringResource(R.string.method_1title)
    val method1Desc = stringResource(R.string.method_1description)
    val enableTileTitle = stringResource(R.string.enable_tile_title)
    val enableTileDesc = stringResource(R.string.enable_tile_description)
    val editQsTitle = stringResource(R.string.edit_quick_settings_title)
    val editQsDesc = stringResource(R.string.edit_quick_settings_description)
    val dragTileTitle = stringResource(R.string.drag_tile_title)
    val dragTileDesc = stringResource(R.string.drag_tile_description)
    val tileTitle = stringResource(R.string.tile_title)
    val tileDesc = stringResource(R.string.tile_description)
    val tileTip = stringResource(R.string.tile_tip)
    val copyTextTitle = stringResource(R.string.copy_text_title)
    val copyTextDesc = stringResource(R.string.copy_text_description)
    val tapTileTitle = stringResource(R.string.tap_tile_title)
    val tapTileDesc = stringResource(R.string.tap_tile_description)
    val eventCreatedTitle = stringResource(R.string.event_created_title)
    val eventCreatedDesc = stringResource(R.string.event_created_description)
    val backToWorkTitle = stringResource(R.string.back_to_work_title)
    val backToWorkDesc = stringResource(R.string.back_to_work_description)
    val method2Title = stringResource(R.string.method_2title)
    val method2Desc = stringResource(R.string.method_2description)
    val shareTextTitle = stringResource(R.string.share_text_title)
    val shareTextDesc = stringResource(R.string.share_text_description)
    val shareViaTitle = stringResource(R.string.share_via_title)
    val shareViaDesc = stringResource(R.string.share_via_description)
    val method3Title = stringResource(R.string.method_3title)
    val method3Desc = stringResource(R.string.method_3description)
    val contextMenuTitle = stringResource(R.string.context_menu_title)
    val contextMenuDesc = stringResource(R.string.context_menu_description)
    val method4Title = stringResource(R.string.method_4title)
    val method4Desc = stringResource(R.string.method_4description)
    val appLaunchTitle = stringResource(R.string.app_launch_title)
    val appLaunchDesc = stringResource(R.string.app_launch_description)
    val createFromAppTitle = stringResource(R.string.create_from_app_title)
    val createFromAppDesc = stringResource(R.string.create_from_app_description)

    val steps = remember(isApi33Plus, getStartedTitle) {
        buildList {
            add(
                OnboardingStep(
                    isTextOnly = true,
                    title = getStartedTitle,
                    description = welcomeDesc
                )
            )
            add(
                OnboardingStep(
                    isTextOnly = true,
                    title = method1Title,
                    description = method1Desc,
                    icon = Icons.Default.Bolt
                )
            )
            if (isApi33Plus) {
                add(
                    OnboardingStep(
                        imageRes = R.drawable.onboarding_main_page,
                        title = enableTileTitle,
                        description = enableTileDesc,
                        highlightRect = Rect(0.18f, 0.83f, 0.82f, 0.90f),
                        isEnableTileStep = true
                    )
                )
            } else {
                add(
                    OnboardingStep(
                        imageRes = R.drawable.onboarding_quick_settings,
                        title = editQsTitle,
                        description = editQsDesc,
                        highlightRect = Rect(0.84f, 0.625f, 0.955f, 0.675f)
                    )
                )
                add(
                    OnboardingStep(
                        imageRes = R.drawable.onboarding_quick_settings_edit,
                        title = dragTileTitle,
                        description = dragTileDesc,
                        highlightRect = Rect(0.038f, 0.504f, 0.488f, 0.594f)
                    )
                )
            }
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_quick_settings,
                    title = tileTitle,
                    description = tileDesc,
                    highlightRect = Rect(0.04f, 0.36f, 0.49f, 0.44f),
                    tip = tileTip
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_copy_text,
                    title = copyTextTitle,
                    description = copyTextDesc,
                    highlightRect = Rect(0.04f, 0.44f, 0.96f, 0.59f)
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_quick_settings,
                    title = tapTileTitle,
                    description = tapTileDesc,
                    highlightRect = Rect(0.04f, 0.36f, 0.49f, 0.44f)
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_calendar,
                    title = eventCreatedTitle,
                    description = eventCreatedDesc,
                    highlightRect = Rect(0.04f, 0.10f, 0.96f, 0.35f)
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_content_page,
                    title = backToWorkTitle,
                    description = backToWorkDesc,
                    highlightRect = Rect(0.04f, 0.25f, 0.96f, 0.72f)
                )
            )
            add(
                OnboardingStep(
                    isTextOnly = true,
                    title = method2Title,
                    description = method2Desc,
                    icon = Icons.Outlined.Share
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_copy_text,
                    title = shareTextTitle,
                    description = shareTextDesc,
                    highlightRect = Rect(0.04f, 0.44f, 0.96f, 0.59f)
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_share_via,
                    title = shareViaTitle,
                    description = shareViaDesc,
                    highlightRect = Rect(0.20f, 0.85f, 0.39f, 0.98f)
                )
            )
            add(
                OnboardingStep(
                    isTextOnly = true,
                    title = method3Title,
                    description = method3Desc,
                    icon = Icons.Outlined.AdsClick
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_context_menu,
                    title = contextMenuTitle,
                    description = contextMenuDesc,
                    highlightRect = Rect(0.40f, 0.33f, 0.76f, 0.38f)
                )
            )
            add(
                OnboardingStep(
                    isTextOnly = true,
                    title = method4Title,
                    description = method4Desc,
                    icon = Icons.Outlined.Smartphone
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_copy_text,
                    title = appLaunchTitle,
                    description = appLaunchDesc,
                    highlightRect = Rect(0.04f, 0.44f, 0.96f, 0.59f)
                )
            )
            add(
                OnboardingStep(
                    imageRes = R.drawable.onboarding_main_page,
                    title = createFromAppTitle,
                    description = createFromAppDesc,
                    highlightRect = Rect(0.14f, 0.72f, 0.86f, 0.79f)
                )
            )
        }
    }

    val pagerState = rememberPagerState(pageCount = { steps.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val tileAddedMsg = stringResource(R.string.tile_added_success)
    val tileAlreadyAddedMsg = stringResource(R.string.tile_already_added)

    val currentStep = steps[pagerState.currentPage]
    val showCardAtTop = currentStep.highlightRect != null && currentStep.highlightRect.top >= 0.5f

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(OnboardingBgTop, OnboardingBgBottom)
                    )
                )
                .safeDrawingPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val s = steps[page]
                if (s.isTextOnly) {
                    OnboardingTextSlide(
                        step = s,
                        index = page,
                        total = steps.size,
                        onNext = {
                            if (page < steps.size - 1) {
                                scope.launch { pagerState.animateScrollToPage(page + 1) }
                            } else {
                                onExit()
                            }
                        },
                        onBack = {
                            scope.launch { pagerState.animateScrollToPage(page - 1) }
                        },
                        onSkip = onExit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 80.dp, bottom = 80.dp, start = 24.dp, end = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .shadow(elevation = 16.dp, shape = RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .aspectRatio(1008f / 2244f)
                        ) {
                            Image(
                                painter = painterResource(id = s.imageRes!!),
                                contentDescription = s.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            OnboardingMaskOverlay(
                                highlightRect = s.highlightRect,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            if (!currentStep.isTextOnly) {
                Box(
                    modifier = Modifier
                        .align(if (showCardAtTop) Alignment.TopCenter else Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    InstructionCard(
                        step = currentStep,
                        index = pagerState.currentPage,
                        total = steps.size,
                        onAddNow = {
                            onRequestAddTile { statusCode ->
                                val msg = when (statusCode) {
                                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> tileAddedMsg
                                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> tileAlreadyAddedMsg
                                    else -> null
                                }
                                if (msg != null) {
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            }
                        },
                        onBack = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        onNext = {
                            if (pagerState.currentPage < steps.size - 1) {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            } else {
                                onExit()
                            }
                        },
                        onSkip = onExit
                    )
                }
            }
        }
    }
}

@Composable
private fun InstructionCard(
    step: OnboardingStep,
    index: Int,
    total: Int,
    onAddNow: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = step.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TaskItGreen,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.step_info, index + 1, total),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = step.description,
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = 0.87f),
                lineHeight = 20.sp
            )

            if (step.tip != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1F01A414))
                        .border(1.dp, Color(0x3301A414), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = TaskItGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = step.tip,
                        fontSize = 12.sp,
                        color = TaskItGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (step.isEnableTileStep && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAddNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TaskItGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.add_now),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OnboardingNavRow(
                index = index,
                total = total,
                onBack = onBack,
                onNext = onNext,
                onSkip = onSkip,
                nextHorizontalPadding = 16.dp,
                nextVerticalPadding = 8.dp
            )
        }
    }
}

@Composable
private fun OnboardingNavRow(
    index: Int,
    total: Int,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    nextHorizontalPadding: androidx.compose.ui.unit.Dp,
    nextVerticalPadding: androidx.compose.ui.unit.Dp
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (index > 0) {
            TextButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TaskItGreen
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.back), color = TaskItGreen)
            }
        } else {
            TextButton(onClick = onSkip) {
                Text(text = stringResource(R.string.skip), color = Color.Gray)
            }
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(
                containerColor = TaskItGreen,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = nextHorizontalPadding, vertical = nextVerticalPadding)
        ) {
            Icon(
                imageVector = if (index == total - 1) Icons.Default.Done else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(if (index == total - 1) R.string.done else R.string.next),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OnboardingTextSlide(
    step: OnboardingStep,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val isFirst = index == 0
    val icon: ImageVector = step.icon ?: Icons.Outlined.RocketLaunch

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            border = BorderStroke(1.dp, Color(0x1F01A414)),
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isFirst) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon),
                        contentDescription = "TaskIt logo",
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "TaskIt",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = TaskItGreen,
                        letterSpacing = 1.2.sp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x1F01A414))
                            .border(2.dp, Color(0x4D01A414), CircleShape)
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = TaskItGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = step.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TaskItGreen,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = if (isFirst) Alignment.CenterStart else Alignment.Center
                ) {
                    Text(
                        text = step.description,
                        fontSize = 16.sp,
                        color = Color.Black.copy(alpha = 0.87f),
                        lineHeight = 26.sp,
                        textAlign = if (isFirst) TextAlign.Start else TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OnboardingNavRow(
                    index = index,
                    total = total,
                    onBack = onBack,
                    onNext = onNext,
                    onSkip = onSkip,
                    nextHorizontalPadding = 20.dp,
                    nextVerticalPadding = 10.dp
                )
            }
        }
    }
}

@Composable
private fun OnboardingMaskOverlay(
    highlightRect: Rect?,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maskColor = Color(0x99000000)
        if (highlightRect == null) {
            drawRect(color = maskColor)
            return@Canvas
        }

        val left = highlightRect.left * size.width
        val top = highlightRect.top * size.height
        val right = highlightRect.right * size.width
        val bottom = highlightRect.bottom * size.height
        val cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())

        val fullPath = Path().apply {
            addRect(Rect(Offset.Zero, size))
        }
        val holePath = Path().apply {
            addRoundRect(RoundRect(left, top, right, bottom, cornerRadius))
        }
        val maskPath = Path().apply {
            op(fullPath, holePath, PathOperation.Difference)
        }

        drawPath(path = maskPath, color = maskColor)
        drawRoundRect(
            color = TaskItGreen,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            cornerRadius = cornerRadius,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
