package com.arkhomes.features.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.RedHatDisplayFontFamily
import com.arkhomes.ui.theme.White
import kotlinx.coroutines.delay

// ─── Local colour tokens ───────────────────────────────────────────────────────
private val Zinc900 = Color(0xFF18181B)
private val Zinc800 = Color(0xFF27272A)
private val Zinc700 = Color(0xFF3F3F46)
private val Zinc400 = Color(0xFFA1A1AA)
private val SkyBlue = Color(0xFF43B0F1)

// ─── Entry point ──────────────────────────────────────────────────────────────
@Composable
fun MapScreen(onBack: () -> Unit) {
    var topBarVisible  by remember { mutableStateOf(false) }
    var drawerVisible  by remember { mutableStateOf(false) }
    var searchText     by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val focusRequester  = remember { FocusRequester() }

    // Staggered entrance: top bar → drawer → keyboard
    LaunchedEffect(Unit) {
        delay(100)
        topBarVisible = true
        delay(200)
        drawerVisible = true
        delay(350)
        runCatching { focusRequester.requestFocus() }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Map canvas (immediate, no animation) ─────────────────────────────
        MapCanvasPlaceholder()

        // Decorative location pins on the map canvas
        MapPins()

        // ── Top search bar — slides down from above ───────────────────────────
        AnimatedVisibility(
            visible  = topBarVisible,
            enter    = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness    = Spring.StiffnessMedium
                )
            ) { -it } + fadeIn(tween(350)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            TopSearchBar(
                searchText     = searchText,
                onSearchChange = { searchText = it },
                onBack         = onBack,
                focusRequester = focusRequester
            )
        }

        // ── Bottom drawer — slides up from below ──────────────────────────────
        AnimatedVisibility(
            visible  = drawerVisible,
            enter    = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness    = 260f
                )
            ) { it } + fadeIn(tween(450, delayMillis = 60)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            SearchDrawer(
                selectedFilter = selectedFilter,
                onFilterSelect = { selectedFilter = it }
            )
        }
    }
}

// ─── Stylised dark map canvas ─────────────────────────────────────────────────
@Composable
private fun MapCanvasPlaceholder() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Base
        drawRect(Color(0xFF0C1520))

        // Minor road grid
        val cellW  = 130.dp.toPx()
        val cellH  = 95.dp.toPx()
        val roadW  = 10.dp.toPx()
        val roadH  = 8.dp.toPx()
        val roadClr = Color(0xFF172232)

        var y = 0f
        while (y < size.height) {
            drawRect(roadClr, topLeft = Offset(0f, y), size = Size(size.width, roadH))
            y += cellH
        }
        var x = 0f
        while (x < size.width) {
            drawRect(roadClr, topLeft = Offset(x, 0f), size = Size(roadW, size.height))
            x += cellW
        }

        // Major horizontal roads
        val majorClr = Color(0xFF1C2F44)
        drawRect(majorClr, Offset(0f, size.height * 0.38f - 14), Size(size.width, 28f))
        drawRect(majorClr, Offset(0f, size.height * 0.67f - 10), Size(size.width, 20f))

        // Major vertical road
        drawRect(majorClr, Offset(size.width * 0.36f - 12, 0f), Size(24f, size.height))

        // Curvy river / green space (dark teal strip)
        val riverPath = Path().apply {
            moveTo(size.width * 0.58f, 0f)
            cubicTo(
                size.width * 0.65f, size.height * 0.25f,
                size.width * 0.50f, size.height * 0.50f,
                size.width * 0.60f, size.height
            )
            lineTo(size.width * 0.66f, size.height)
            cubicTo(
                size.width * 0.56f, size.height * 0.50f,
                size.width * 0.71f, size.height * 0.25f,
                size.width * 0.64f, 0f
            )
            close()
        }
        drawPath(riverPath, Color(0xFF0A1C12))

        // Block fills (slightly lighter than base)
        val blockClr = Color(0xFF111E2D)
        val bW = cellW - roadW
        val bH = cellH - roadH
        var by = roadH
        while (by + bH < size.height) {
            var bx = roadW
            while (bx + bW < size.width) {
                drawRect(blockClr, Offset(bx, by), Size(bW, bH))
                bx += cellW
            }
            by += cellH
        }

        // SkyBlue route highlight
        val routeClr = Color(0x6043B0F1)
        drawLine(routeClr, Offset(size.width * 0.36f, size.height * 0.38f),
            Offset(size.width * 0.36f, size.height * 0.67f), strokeWidth = 8f)
        drawLine(routeClr, Offset(size.width * 0.36f, size.height * 0.67f),
            Offset(size.width * 0.70f, size.height * 0.67f), strokeWidth = 8f)

        // Current-location pulse ring
        val cx = size.width * 0.36f
        val cy = size.height * 0.50f
        drawCircle(SkyBlue.copy(alpha = 0.15f), radius = 38.dp.toPx(), center = Offset(cx, cy))
        drawCircle(SkyBlue.copy(alpha = 0.30f), radius = 22.dp.toPx(), center = Offset(cx, cy))
        drawCircle(White,                        radius =  8.dp.toPx(), center = Offset(cx, cy))
        drawCircle(SkyBlue,                      radius =  8.dp.toPx(), center = Offset(cx, cy),
            style = Stroke(width = 2.5.dp.toPx()))
    }
}

// ─── Decorative map pins ──────────────────────────────────────────────────────
@Composable
private fun MapPins() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Approx positions matching the canvas rendering
        MapPinBubble(label = "KSh 45k", modifier = Modifier.align(Alignment.TopStart).offset(x = 120.dp, y = 220.dp))
        MapPinBubble(label = "KSh 80k", modifier = Modifier.align(Alignment.TopEnd).offset(x = (-60).dp, y = 310.dp))
        MapPinBubble(label = "KSh 32k", modifier = Modifier.align(Alignment.BottomStart).offset(x = 55.dp, y = (-300).dp))
    }
}

@Composable
private fun MapPinBubble(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(SkyBlue)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = label,
            color      = White,
            fontFamily = RedHatDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 11.sp
        )
    }
}

// ─── Top search bar ───────────────────────────────────────────────────────────
@Composable
private fun TopSearchBar(
    searchText:     String,
    onSearchChange: (String) -> Unit,
    onBack:         () -> Unit,
    focusRequester: FocusRequester
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Zinc800.copy(alpha = 0.92f))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint               = White,
                modifier           = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        // Expanded search pill
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(Zinc800.copy(alpha = 0.96f))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector        = Icons.Filled.Search,
                contentDescription = null,
                tint               = SkyBlue,
                modifier           = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value          = searchText,
                onValueChange  = onSearchChange,
                singleLine     = true,
                textStyle      = TextStyle(
                    color      = White,
                    fontSize   = 14.sp,
                    fontFamily = RedHatDisplayFontFamily
                ),
                cursorBrush    = SolidColor(SkyBlue),
                decorationBox  = { inner ->
                    if (searchText.isEmpty()) {
                        Text(
                            "Search arks, areas, agents…",
                            color      = Zinc400,
                            fontSize   = 14.sp,
                            fontFamily = RedHatDisplayFontFamily
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
        }
    }
}

// ─── Bottom search / filter drawer ───────────────────────────────────────────
@Composable
private fun SearchDrawer(selectedFilter: String, onFilterSelect: (String) -> Unit) {
    val filters = listOf("All", "For Rent", "For Sale", "Commercial", "Land")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Zinc900)
            .navigationBarsPadding()
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(width = 40.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Zinc700)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text       = "Explore Nearby",
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize   = 20.sp,
            color      = White,
            modifier   = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(14.dp))

        // Filter chips
        LazyRow(
            contentPadding        = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                val isSelected = filter == selectedFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(if (isSelected) SkyBlue else Zinc800)
                        .border(
                            width  = if (isSelected) 0.dp else 1.dp,
                            color  = Zinc700,
                            shape  = RoundedCornerShape(50.dp)
                        )
                        .clickable { onFilterSelect(filter) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = filter,
                        color      = if (isSelected) White else Zinc400,
                        fontSize   = 13.sp,
                        fontFamily = RedHatDisplayFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        HorizontalDivider(
            color    = Zinc800,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(18.dp))

        // Empty placeholder text
        Text(
            text       = "Results will appear here",
            color      = Zinc400,
            fontSize   = 13.sp,
            fontFamily = RedHatDisplayFontFamily,
            modifier   = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(32.dp))
    }
}
