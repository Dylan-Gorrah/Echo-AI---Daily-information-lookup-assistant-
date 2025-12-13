package com.echoai.echoai.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.rounded.Add
import androidx.compose.material3.icons.rounded.Article
import androidx.compose.material3.icons.rounded.AutoAwesome
import androidx.compose.material3.icons.rounded.Bolt
import androidx.compose.material3.icons.rounded.ChevronLeft
import androidx.compose.material3.icons.rounded.ChevronRight
import androidx.compose.material3.icons.rounded.Cloud
import androidx.compose.material3.icons.rounded.MoreVert
import androidx.compose.material3.icons.rounded.Podcasts
import androidx.compose.material3.icons.rounded.Schedule
import androidx.compose.material3.icons.rounded.Settings
import androidx.compose.material3.icons.rounded.SsidChart
import androidx.compose.material3.icons.rounded.SportsEsports
import androidx.compose.material3.icons.rounded.Timeline
import androidx.compose.material3.icons.rounded.Widgets
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp

private val SandLight = Color(0xFFECD1B4)
private val SandMid = Color(0xFFF5E6D3)
private val SandSoft = Color(0xFFFAF0E6)
private val Cocoa = Color(0xFF9E7758)
private val Truffle = Color(0xFF705748)
private val Espresso = Color(0xFF4A4240)
private val Ink = Color(0xFF302D2E)

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun EchoHomeScreen(
    viewModel: EchoHomeViewModel = viewModel(),
    onCreateEcho: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onEchoSelected: (EchoCardData) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val gridState = rememberLazyGridState()
    val showFab by remember {
        androidx.compose.runtime.derivedStateOf {
            gridState.firstVisibleItemScrollOffset < 250
        }
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        onRefresh = { viewModel.refresh() }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(SandLight, SandMid, SandSoft)))
            .pullRefresh(pullRefreshState)
    ) {
        AmbientBlobs()

        if (state.selectedEcho != null) {
            EchoDetailSheet(
                echo = state.selectedEcho,
                onBack = viewModel::closeDetail
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp)
            ) {
                HomeHeader(
                    hasEchoes = state.hasEchoes,
                    echoCount = state.echoes.count { it.isActive },
                    newCount = state.echoes.count { it.hasNew },
                    todayCount = state.newsFeed.size.coerceAtLeast(1) * 6,
                    onSettingsClick = onOpenSettings
                )

                if (!state.hasEchoes) {
                    EmptyEchoState(onCreateEcho = {
                        viewModel.toggleHasEchoes()
                        onCreateEcho()
                    })
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 24.dp, bottom = 160.dp)
                    ) {
                        itemsIndexed(
                            items = state.echoes,
                            span = { _, item ->
                                if (state.expandedCardId == item.id) GridItemSpan(2) else GridItemSpan(1)
                            },
                            key = { _, item -> item.id }
                        ) { index, echo ->
                            EchoCard(
                                data = echo,
                                expanded = state.expandedCardId == echo.id,
                                onCardClick = {
                                    viewModel.onEchoCardClick(echo)
                                },
                                animationDelay = 150L + (index * 40L)
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            DividerLabel()
                        }

                        if (state.newsFeed.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                IntelligenceWaitingCard()
                            }
                        } else {
                            itemsIndexed(state.newsFeed, span = { _, _ -> GridItemSpan(maxLineSpan) }) { idx, news ->
                                NewsCard(news, animationDelay = 500L + idx * 80L)
                            }
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = state.isRefreshing,
            state = pullRefreshState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp),
            contentColor = Cocoa
        )

        AnimatedVisibility(
            visible = state.hasNewNotification,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp)
        ) {
            NotificationBanner()
        }

        AnimatedVisibility(
            visible = showFab && state.selectedEcho == null,
            enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = spring()),
            exit = slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            CreateEchoFab(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                onClick = onCreateEcho
            )
        }
    }
}

@Composable
private fun HomeHeader(
    hasEchoes: Boolean,
    echoCount: Int,
    newCount: Int,
    todayCount: Int,
    onSettingsClick: () -> Unit
) {
    Surface(
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(32.dp),
        color = Color.White.copy(alpha = 0.65f),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(text = "My Echoes", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text(
                        text = if (hasEchoes) "$echoCount active automations" else "Get started",
                        fontSize = 14.sp,
                        color = Truffle,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp))
                        .border(1.dp, Cocoa.copy(alpha = 0.25f), shape = RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = Truffle
                    )
                }
            }

            if (hasEchoes) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StatPill(value = echoCount.toString(), label = "ACTIVE", delayMs = 0L)
                    StatPill(value = newCount.toString(), label = "NEW", delayMs = 80L)
                    StatPill(value = todayCount.toString(), label = "TODAY", delayMs = 160L)
                }
            }
        }
    }
}

@Composable
private fun StatPill(value: String, label: String, delayMs: Long) {
    val targetAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "statAlpha"
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .graphicsLayer {
                alpha = targetAlpha
            }
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Espresso)
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Truffle, letterSpacing = 1.sp)
    }
}

@Composable
private fun EchoCard(
    data: EchoCardData,
    expanded: Boolean,
    onCardClick: () -> Unit,
    animationDelay: Long
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (expanded) 1.0f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "cardScale"
    )

    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCardClick
            )
    ) {
        if (data.justRan) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Cocoa.copy(alpha = 0.12f))
                    .blur(40.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White.copy(alpha = 0.75f),
            tonalElevation = 0.dp,
            modifier = Modifier
                .border(
                    width = if (data.justRan) 2.dp else 1.dp,
                    color = if (data.justRan) Cocoa else Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .heightIn(min = when (data.height) {
                        CardHeight.Short -> 120.dp
                        CardHeight.Medium -> 150.dp
                        CardHeight.Tall -> 180.dp
                    })
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(data.gradient)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = null,
                        tint = SandLight,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = data.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (data.justRan) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null, tint = Cocoa, modifier = Modifier.size(12.dp))
                        Text(text = "Just ran • ${data.lastRun}", fontSize = 10.sp, color = Cocoa, fontWeight = FontWeight.Bold)
                    }
                }

                if (data.height != CardHeight.Short || expanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = data.preview,
                        fontSize = 12.sp,
                        color = Truffle,
                        lineHeight = 16.sp,
                        maxLines = if (expanded) 4 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = data.summary, fontSize = 12.sp, color = Ink, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        data.keyPoints.forEach { point ->
                            Text(
                                text = point,
                                fontSize = 10.sp,
                                color = Espresso,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap again for full view →",
                        fontSize = 10.sp,
                        color = Truffle,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Rounded.Schedule, contentDescription = null, tint = Truffle, modifier = Modifier.size(14.dp))
                        Text(text = data.scheduleTime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Truffle)
                    }
                    if (data.hasNew) {
                        Text(
                            text = "NEW",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(Cocoa, Espresso)), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DividerLabel() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Cocoa.copy(alpha = 0.3f), Color.Transparent)
                    )
                )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = Truffle, modifier = Modifier.size(16.dp))
            Text(text = "LATEST INTELLIGENCE", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Truffle)
        }
    }
}

@Composable
private fun NewsCard(news: NewsFeedItem, animationDelay: Long) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.75f)
    ) {
        Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(news.gradient)
                    .padding(12.dp)
            ) {
                Icon(imageVector = news.icon, contentDescription = null, tint = SandLight, modifier = Modifier.align(Alignment.Center))
            }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(news.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(news.time, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Truffle)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(news.summary, fontSize = 13.sp, color = Truffle, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    news.keyPoints.take(3).forEach { point ->
                        Text(
                            text = point,
                            fontSize = 11.sp,
                            color = Espresso,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationBanner() {
    Surface(
        color = Brush.linearGradient(listOf(Cocoa, Espresso)).toColor(),
        shape = RoundedCornerShape(50),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color.White, CircleShape)
            )
            Text(
                text = "New results available",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun CreateEchoFab(modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Cocoa, Truffle, Espresso)), RoundedCornerShape(24.dp))
            .padding(horizontal = 28.dp, vertical = 0.dp)
    ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "New Echo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun EmptyEchoState(onCreateEcho: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Cocoa, Truffle, Espresso))),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Rounded.Podcasts, contentDescription = null, tint = SandLight, modifier = Modifier.size(64.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Your Intelligence Hub Awaits", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Create your first Echo in 30 seconds. Automate your daily information gathering.",
            fontSize = 14.sp,
            color = Truffle,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onCreateEcho,
            colors = ButtonDefaults.buttonColors(containerColor = Brush.linearGradient(listOf(Cocoa, Truffle, Espresso)).toColor()),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Create First Echo", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EchoDetailSheet(echo: EchoCardData?, onBack: () -> Unit) {
    if (echo == null) return
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black.copy(alpha = 0.2f)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White.copy(alpha = 0.7f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = Color.White.copy(alpha = 0.75f),
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = Truffle)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(echo.gradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = echo.icon, contentDescription = null, tint = SandLight, modifier = Modifier.size(30.dp))
                            }
                            Column {
                                Text(text = echo.title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink)
                                Text(text = "Daily at ${echo.scheduleTime}", fontSize = 14.sp, color = Truffle)
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White.copy(alpha = 0.75f),
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .shadow(12.dp, RoundedCornerShape(28.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                    ) {
                        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "LATEST RESULT", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Truffle)
                                Text(
                                    text = "TODAY ${echo.scheduleTime}",
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(Brush.linearGradient(listOf(Cocoa, Truffle)), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(text = echo.summary, fontSize = 15.sp, color = Ink, lineHeight = 22.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "KEY POINTS", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Truffle)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                echo.keyPoints.forEach { point ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(Brush.linearGradient(listOf(Cocoa, Truffle)), CircleShape)
                                        )
                                        Text(point, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun AmbientBlobs() {
    Box(modifier = Modifier.fillMaxSize()) {
        Blob(color = Cocoa, size = 240.dp, offsetX = (-60).dp, offsetY = 80.dp, alpha = 0.15f)
        Blob(color = Espresso, size = 420.dp, offsetX = 60.dp, offsetY = 200.dp, alpha = 0.07f)
        Blob(color = Truffle, size = 320.dp, offsetX = (50).dp, offsetY = (-40).dp, alpha = 0.1f)
    }
}

@Composable
private fun Blob(color: Color, size: Dp, offsetX: Dp, offsetY: Dp, alpha: Float) {
    Box(
        modifier = Modifier
            .size(size)
            .offset(x = offsetX, y = offsetY)
            .background(color.copy(alpha = alpha), shape = CircleShape)
            .blur(80.dp)
    )
}

private fun Brush.toColor(): Color = Color.Unspecified
