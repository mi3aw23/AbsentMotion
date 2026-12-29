package app.absentmotion.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import app.absentmotion.library.ProjectInfo
import app.absentmotion.ui.theme.Am
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ProjectCarousel(
    projects: List<ProjectInfo>,
    thumb: @Composable (ProjectInfo) -> ImageBitmap?,
    onOpen: (ProjectInfo) -> Unit,
    onHold: (ProjectInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pager = rememberPagerState(initialPage = (projects.size - 1).coerceAtLeast(0)) { projects.size }
    val scope = rememberCoroutineScope()
    var picked by remember { mutableStateOf<String?>(null) }
    app.absentmotion.platform.BackHandler(picked != null) { picked = null }
    LaunchedEffect(pager.isScrollInProgress) { if (pager.isScrollInProgress) picked = null }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val card = minOf(maxWidth * 0.6f, maxHeight * 0.6f)
            HorizontalPager(
                pager,
                Modifier.fillMaxWidth().height(card * 1.6f),
                pageSize = PageSize.Fixed(card),
                pageSpacing = -(card / 2),
                contentPadding = PaddingValues(horizontal = (maxWidth - card) / 2),
                beyondViewportPageCount = 2,
                verticalAlignment = Alignment.CenterVertically,
                key = { projects[it].id },
            ) { page ->
                val info = projects[page]
                val chosen = picked == info.id
                val scale by animateFloatAsState(if (chosen) 1.25f else 1f, spring(0.65f, 300f))
                val blur by animateDpAsState(if (picked != null && !chosen) 8.dp else 0.dp)
                val dim by animateFloatAsState(if (picked != null && !chosen) 0.55f else 1f)
                val shape = RoundedCornerShape(18.dp)
                Box(Modifier.fillMaxSize().zIndex(if (chosen) 10_000f else page.toFloat()), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(card, card * 1.3f)
                            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = dim }
                            .blur(blur)
                            .shadow(12.dp, shape)
                            .clip(shape)
                            .background(Am.Card)
                            .border(2.dp, Am.Accent, shape)
                            .combinedClickable(
                                onLongClick = { onHold(info) },
                                onClick = {
                                    if (chosen) onOpen(info) else {
                                        picked = info.id
                                        scope.launch { pager.animateScrollToPage(page) }
                                    }
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        thumb(info)?.let { Image(it, info.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                        Text(
                            info.title,
                            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xB3000000)).padding(10.dp),
                            color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        AnimatedVisibility(chosen, enter = scaleIn(spring(0.5f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
                            Box(Modifier.size(64.dp).background(Am.Accent, CircleShape), contentAlignment = Alignment.Center) {
                                Text("▶\uFE0E", color = Color.White, fontSize = 26.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
