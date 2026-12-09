package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.FastBitmapVault
import com.example.ui.components.FastDrawableImage
import com.example.ui.components.RgbNeonCard
import com.example.ui.components.rememberRealtimeElapsedMs
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.OnBackgroundMuted
import com.example.ui.theme.SaiyanGold
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceLighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

@Immutable
data class DbzGymPhysique(
    val id: String,
    val name: String,
    val formTitle: String,
    val physiqueFocus: String,
    val signatureLift: String,
    val motivationQuote: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    @DrawableRes val imageRes: Int
)

private val DBZ_GYM_ROSTER: List<DbzGymPhysique> = listOf(
    DbzGymPhysique(
        id = "goku",
        name = "Goku",
        formTitle = "SUPER SAIYAN BLUE",
        physiqueFocus = "Aesthetic V-Taper · Full-Body Strength",
        signatureLift = "Heavy Barbell Deadlift",
        motivationQuote = "Your limits only exist until you grab the iron and shatter them.",
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFFFF9100),
        imageRes = R.drawable.img_gym_goku_1796745912671
    ),
    DbzGymPhysique(
        id = "vegeta",
        name = "Vegeta",
        formTitle = "SUPER SAIYAN PRINCE",
        physiqueFocus = "Striated Delts · Gravity-Chamber Arms",
        signatureLift = "500x Gravity Dumbbell Curls",
        motivationQuote = "Push past every ounce of pain — royalty is forged under crushing weight.",
        primaryColor = Color(0xFFFFD600),
        secondaryColor = Color(0xFF1D6BFF),
        imageRes = R.drawable.img_gym_vegeta_1796745918652
    ),
    DbzGymPhysique(
        id = "broly",
        name = "Broly",
        formTitle = "LEGENDARY SUPER SAIYAN",
        physiqueFocus = "Colossal Mass · Raw Traps & Back",
        signatureLift = "Bar-Bending Monster Deadlift",
        motivationQuote = "Bend the steel. Crack the floor. Let unstoppable primal power take over.",
        primaryColor = Color(0xFF00E676),
        secondaryColor = Color(0xFFEEFF41),
        imageRes = R.drawable.img_gym_broly_1796745915323
    ),
    DbzGymPhysique(
        id = "gohan",
        name = "Gohan",
        formTitle = "BEAST MODE",
        physiqueFocus = "Explosive Upper Body · Razor Core",
        signatureLift = "Heavy Power Rack Pull",
        motivationQuote = "Stop holding back — awaken the beast hidden inside every final rep.",
        primaryColor = Color(0xFFFF1E38),
        secondaryColor = Color(0xFFE0E7FF),
        imageRes = R.drawable.img_gym_gohan_1796745919330
    ),
    DbzGymPhysique(
        id = "trunks",
        name = "Future Trunks",
        formTitle = "SUPER SAIYAN FUTURE",
        physiqueFocus = "Chiseled Six-Pack · Athletic Aesthetics",
        signatureLift = "Weighted Iron-Chain Pull-Ups",
        motivationQuote = "The physique you want tomorrow is built in the iron you refuse to drop today.",
        primaryColor = Color(0xFF7C4DFF),
        secondaryColor = Color(0xFFFFD600),
        imageRes = R.drawable.img_gym_trunks_1796745945045
    ),
    DbzGymPhysique(
        id = "piccolo",
        name = "Piccolo",
        formTitle = "ORANGE NAMEKIAN",
        physiqueFocus = "Towering Shoulders · Titan Forearms",
        signatureLift = "Blazing Overhead Barbell Press",
        motivationQuote = "Silent focus. Relentless heavy sets. Let your body speak for itself.",
        primaryColor = Color(0xFFFF9100),
        secondaryColor = Color(0xFFFF3D00),
        imageRes = R.drawable.img_gym_piccolo_1796745941947
    ),
    DbzGymPhysique(
        id = "tien",
        name = "Tien",
        formTitle = "TRICLOPS DISCIPLINE",
        physiqueFocus = "Boulder Shoulders · Vascular Arms",
        signatureLift = "Heavy Iron Dumbbell Hypertrophy",
        motivationQuote = "Outwork natural talent every single dawn until heavy iron feels weightless.",
        primaryColor = Color(0xFF00E676),
        secondaryColor = Color(0xFF00E5FF),
        imageRes = R.drawable.img_gym_tien_1796745945335
    ),
    DbzGymPhysique(
        id = "roshi",
        name = "Master Roshi",
        formTitle = "MAX POWER HERMIT",
        physiqueFocus = "Old-School Striated Chest & Power",
        signatureLift = "Max Power Overhead Barbell",
        motivationQuote = "Age is an excuse for the weak — train hard, stay jacked, respect the iron.",
        primaryColor = Color(0xFFFFC107),
        secondaryColor = Color(0xFFFF5722),
        imageRes = R.drawable.img_gym_roshi_1796745944672
    ),
    DbzGymPhysique(
        id = "beerus",
        name = "Beerus",
        formTitle = "GOD OF DESTRUCTION",
        physiqueFocus = "Razor-Lean Conditioning · Deep Cuts",
        signatureLift = "Obsidian Kettlebell Destruction",
        motivationQuote = "Erase every trace of softness. Mediocre effort is beneath a destroyer.",
        primaryColor = Color(0xFFB517FF),
        secondaryColor = Color(0xFFFF1E38),
        imageRes = R.drawable.img_gym_beerus_1796745969340
    ),
    DbzGymPhysique(
        id = "jiren",
        name = "Jiren",
        formTitle = "FULL POWER TITAN",
        physiqueFocus = "Monumental Boulder Delts & Density",
        signatureLift = "Chained Iron Plate Hold",
        motivationQuote = "Strength is absolute. Excuses mean nothing. Load more plates.",
        primaryColor = Color(0xFFFF1744),
        secondaryColor = Color(0xFFFF9100),
        imageRes = R.drawable.img_gym_jiren_1796745944298
    ),
    DbzGymPhysique(
        id = "baki",
        name = "Baki Hanma",
        formTitle = "DEMON BACK GRAPPLER",
        physiqueFocus = "Razor-Shredded Core · Explosive Grappler Conditioning",
        signatureLift = "Heavy Iron Dumbbell Curls",
        motivationQuote = "Outtrain every scar. Push your body until even gravity hesitates.",
        primaryColor = Color(0xFFFF2A44),
        secondaryColor = Color(0xFFFF8A65),
        imageRes = R.drawable.img_gym_baki_1796795584561
    ),
    DbzGymPhysique(
        id = "jack",
        name = "Jack Hanma",
        formTitle = "CYBORG TITAN",
        physiqueFocus = "Gargantuan Mass · Vascular Arms & Traps",
        signatureLift = "Bar-Bending Raw Deadlift",
        motivationQuote = "Eat the iron. Bite through the pain. Grow bigger than every limit.",
        primaryColor = Color(0xFFFFAB00),
        secondaryColor = Color(0xFFFF1744),
        imageRes = R.drawable.img_gym_jack_1796795584859
    ),
    DbzGymPhysique(
        id = "yujiro",
        name = "Yujiro Hanma",
        formTitle = "THE OGRE",
        physiqueFocus = "Apex Demon Back · Absolute Physical Dominance",
        signatureLift = "Colossal Iron Overhead Press",
        motivationQuote = "Strength asks no permission — crush the weight until the room trembles.",
        primaryColor = Color(0xFFFF1744),
        secondaryColor = Color(0xFFD50000),
        imageRes = R.drawable.img_gym_yujiro_1796795583788
    ),
    DbzGymPhysique(
        id = "toji",
        name = "Toji Fushiguro",
        formTitle = "HEAVENLY RESTRICTION",
        physiqueFocus = "Peak-Human V-Taper · Lethal Athletic Aesthetics",
        signatureLift = "Chained Heavy Iron Plate Carry",
        motivationQuote = "Zero shortcuts, zero excuses — just pure lethal physical perfection.",
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFF7C4DFF),
        imageRes = R.drawable.img_gym_toji_1796795584685
    )
)

/**
 * Quietly decodes downsampled Gym thumbnails & initial posters on Dispatchers.IO so opening
 * the Gym tab and swiping through all 14 warriors is 0ms instant at locked 120fps.
 */
suspend fun prewarmGymAssets(context: Context) {
    val thumbIds = DBZ_GYM_ROSTER.map { it.imageRes }
    FastBitmapVault.prewarm(context, thumbIds, maxPx = 160, opaque = true)
    FastBitmapVault.prewarm(context, thumbIds.take(3), maxPx = 760, opaque = true)
}

@Composable
fun SaiyanGymScreen(
    isTabActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val roster = DBZ_GYM_ROSTER
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { roster.size })
    val rosterListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var liveAuraMotion by remember { mutableStateOf(true) }
    var autoCycleEnabled by remember { mutableStateOf(false) }
    var fullScreenIndex by remember { mutableStateOf<Int?>(null) }

    val activeWarrior = roster[pagerState.currentPage]
    val activeAccent by animateColorAsState(
        targetValue = activeWarrior.primaryColor,
        label = "gym_active_accent"
    )

    // Keep thumbnail strip synced + proactively pre-decode adjacent posters off the main thread
    LaunchedEffect(pagerState.currentPage) {
        val current = pagerState.currentPage
        rosterListState.animateScrollToItem(
            index = (current - 1).coerceAtLeast(0)
        )
        val nearbyIds = buildList {
            for (delta in -1..2) {
                val idx = current + delta
                if (idx in roster.indices) add(roster[idx].imageRes)
            }
        }
        FastBitmapVault.prewarm(context, nearbyIds, maxPx = 760, opaque = true)
    }

    // Optional hands-free gym bench slideshow mode (auto-pauses when off-tab)
    LaunchedEffect(autoCycleEnabled, isTabActive) {
        while (autoCycleEnabled && isTabActive) {
            delay(4800L)
            val nextPage = (pagerState.currentPage + 1) % roster.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    // Single shared 120fps vsync clock (pauses automatically when Gym tab is not visible)
    val gymElapsedMs = rememberRealtimeElapsedMs(isActive = isTabActive && liveAuraMotion)
    val zoomValueProvider = remember(gymElapsedMs) {
        {
            val period = 6200L
            val pos = gymElapsedMs.value % (period * 2L)
            val raw = if (pos <= period) pos.toFloat() / period else 1f - ((pos - period).toFloat() / period)
            1.0f + 0.08f * FastOutSlowInEasing.transform(raw.coerceIn(0f, 1f))
        }
    }
    val emberPhaseProvider = remember(gymElapsedMs) {
        { (gymElapsedMs.value % 2400L).toFloat() / 2400f }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("saiyan_gym_screen"),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar with Auto-Cycle & Live Aura controls
        item(key = "gym_header", contentType = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = SaiyanGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "SAIYAN GYM",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp
                            ),
                            color = Color.White
                        )
                    }
                    Text(
                        text = "${pagerState.currentPage + 1} / ${roster.size} · TITAN PHYSIQUE MOTIVATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = activeAccent
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Auto-Cycle Hands-Free Gym Slideshow Toggle
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (autoCycleEnabled) activeAccent.copy(alpha = 0.22f)
                                else SurfaceDark
                            )
                            .border(
                                width = 1.2.dp,
                                color = if (autoCycleEnabled) activeAccent else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { autoCycleEnabled = !autoCycleEnabled }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("gym_auto_cycle_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (autoCycleEnabled) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = "Toggle auto carousel",
                            tint = if (autoCycleEnabled) activeAccent else OnBackgroundMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (autoCycleEnabled) "AUTO ON" else "AUTO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = if (autoCycleEnabled) activeAccent else OnBackgroundMuted
                        )
                    }

                    // Live Ki Aura Motion Toggle
                    IconButton(
                        onClick = { liveAuraMotion = !liveAuraMotion },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (liveAuraMotion) CyberCyan.copy(alpha = 0.16f) else SurfaceDark
                            )
                            .border(
                                width = 1.2.dp,
                                color = if (liveAuraMotion) CyberCyan.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.16f),
                                shape = CircleShape
                            )
                            .testTag("gym_motion_toggle")
                    ) {
                        Icon(
                            imageVector = if (liveAuraMotion) Icons.Default.MotionPhotosOn else Icons.Default.PauseCircleOutline,
                            contentDescription = "Toggle live aura motion",
                            tint = if (liveAuraMotion) CyberCyan else OnBackgroundMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Main 120fps DBZ Physique Carousel (HorizontalPager with GPU cover-flow depth scaling)
        item(key = "gym_physique_carousel", contentType = "carousel") {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 28.dp),
                pageSpacing = 14.dp,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gym_physique_carousel")
            ) { page ->
                val warrior = roster[page]
                val isCurrentPage = page == pagerState.currentPage

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val pageOffset = (
                                (pagerState.currentPage - page) +
                                    pagerState.currentPageOffsetFraction
                                ).absoluteValue.coerceIn(0f, 1f)
                            val scale = lerp(0.91f, 1.0f, 1f - pageOffset)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(0.55f, 1.0f, 1f - pageOffset)
                        }
                ) {
                    DbzPhysiquePosterCard(
                        warrior = warrior,
                        isCurrentPage = isCurrentPage,
                        liveAuraMotion = liveAuraMotion && isTabActive,
                        zoomValueProvider = zoomValueProvider,
                        emberPhaseProvider = emberPhaseProvider,
                        onExpandFullScreen = { fullScreenIndex = page }
                    )
                }
            }
        }

        // Active Page Indicator Dots
        item(key = "gym_page_dots", contentType = "dots") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                roster.forEachIndexed { index, warrior ->
                    val isSelected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (isSelected) 22.dp else 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (isSelected) warrior.primaryColor
                                else Color.White.copy(alpha = 0.22f)
                            )
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }
        }

        // Quick-Jump DBZ Character Avatar Thumbnail Strip
        item(key = "gym_character_roster_strip", contentType = "roster_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ALL WARRIORS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = OnBackgroundMuted,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    state = rosterListState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = roster,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "warrior_thumb" }
                    ) { index, warrior ->
                        val isSelected = index == pagerState.currentPage
                        val borderColor by animateColorAsState(
                            targetValue = if (isSelected) warrior.primaryColor else Color.White.copy(alpha = 0.14f),
                            label = "roster_thumb_border"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .width(70.dp)
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                                .testTag("gym_warrior_${warrior.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.2.dp else 1.dp,
                                        color = borderColor,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            ) {
                                FastDrawableImage(
                                    resId = warrior.imageRes,
                                    contentDescription = warrior.name,
                                    maxPx = 160,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (!isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.32f))
                                    )
                                }
                            }
                            Text(
                                text = warrior.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                                ),
                                color = if (isSelected) warrior.primaryColor else OnBackgroundMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Active Warrior Training Blueprint Card
        item(key = "gym_warrior_blueprint", contentType = "blueprint") {
            RgbNeonCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                cornerRadius = 18.dp,
                borderWidth = 1.6.dp,
                accentHint = activeWarrior.primaryColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    activeWarrior.primaryColor.copy(alpha = 0.14f),
                                    SurfaceDark,
                                    activeWarrior.secondaryColor.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = activeWarrior.primaryColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "PHYSIQUE BLUEPRINT · ${activeWarrior.name.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = activeWarrior.primaryColor
                            )
                        }
                        Text(
                            text = activeWarrior.physiqueFocus,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Signature Lift: ${activeWarrior.signatureLift}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = OnBackgroundMuted
                        )
                    }
                }
            }
        }

        item(key = "gym_bottom_spacer", contentType = "spacer") {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Full-Screen Swipeable Poster Lightbox
    fullScreenIndex?.let { startIndex ->
        Dialog(
            onDismissRequest = { fullScreenIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val modalPagerState = rememberPagerState(
                initialPage = startIndex,
                pageCount = { roster.size }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark)
            ) {
                HorizontalPager(
                    state = modalPagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val warrior = roster[page]
                    Box(modifier = Modifier.fillMaxSize()) {
                        FastDrawableImage(
                            resId = warrior.imageRes,
                            contentDescription = "${warrior.name} gym physique",
                            maxPx = 1080,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (liveAuraMotion && page == modalPagerState.currentPage) {
                                        val z = zoomValueProvider()
                                        scaleX = z
                                        scaleY = z
                                    }
                                }
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.78f),
                                            Color.Black.copy(alpha = 0.95f)
                                        )
                                    )
                                )
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${warrior.name.uppercase()} · ${warrior.formTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = warrior.primaryColor
                            )
                            Text(
                                text = "“${warrior.motivationQuote}”",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 23.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { fullScreenIndex = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 42.dp, end = 16.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.70f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close full screen poster",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DbzPhysiquePosterCard(
    warrior: DbzGymPhysique,
    isCurrentPage: Boolean,
    liveAuraMotion: Boolean,
    zoomValueProvider: () -> Float,
    emberPhaseProvider: () -> Float,
    onExpandFullScreen: () -> Unit
) {
    RgbNeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gym_poster_${warrior.id}"),
        cornerRadius = 22.dp,
        borderWidth = 2.dp,
        accentHint = warrior.primaryColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .background(SurfaceLighter)
                .clickable { onExpandFullScreen() }
        ) {
            // Bundled 3:4 DBZ Physique Artwork (off-main-thread RGB_565 decoded) with 120fps GPU zoom
            FastDrawableImage(
                resId = warrior.imageRes,
                contentDescription = "${warrior.name} ${warrior.formTitle} gym physique",
                maxPx = 760,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (liveAuraMotion && isCurrentPage) {
                            val z = zoomValueProvider()
                            scaleX = z
                            scaleY = z
                        }
                    }
            )

            // 120fps Floating Ki Embers & Power Aura Rim Glow on active carousel card
            if (liveAuraMotion && isCurrentPage) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val phase = emberPhaseProvider()
                    for (i in 0 until 14) {
                        val rise = (phase + i * 0.143f) % 1f
                        val x = size.width * (((i * 0.293f) % 0.88f) + 0.06f) +
                            sin((rise * 2.0 * PI + i)).toFloat() * 10.dp.toPx()
                        val y = size.height * (1.02f - rise * 1.04f)
                        val alpha = sin(rise * PI).toFloat().coerceIn(0f, 1f) * 0.58f
                        val color = if (i % 2 == 0) warrior.primaryColor else warrior.secondaryColor
                        drawCircle(
                            color = color.copy(alpha = alpha),
                            radius = (1.5f + (i % 3) * 0.8f).dp.toPx(),
                            center = Offset(x, y),
                            blendMode = BlendMode.Plus
                        )
                    }
                }
            }

            // Top Pill Bar: Form Title + Expand Fullscreen Button
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .border(
                            width = 1.dp,
                            color = warrior.primaryColor.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = warrior.formTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = warrior.primaryColor
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, Color.White.copy(alpha = 0.26f), RoundedCornerShape(10.dp))
                        .clickable { onExpandFullScreen() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Expand ${warrior.name} poster",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Bottom Cinematic Scrim with Warrior Name + Gym Motivation Quote
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.68f),
                                Color.Black.copy(alpha = 0.93f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = warrior.name.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = warrior.primaryColor
                )
                Text(
                    text = "“${warrior.motivationQuote}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}
