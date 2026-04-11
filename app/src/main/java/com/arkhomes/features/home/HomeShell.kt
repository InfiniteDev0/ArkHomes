package com.arkhomes.features.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkhomes.R
import com.arkhomes.features.account.AccountScreen
import com.arkhomes.features.services.ServicesScreen
import com.arkhomes.features.wallet.WalletScreen
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.RedHatDisplayFontFamily

// ─── Colour tokens ────────────────────────────────────────────────────────────
private val Zinc900 = Color(0xFF111114)
private val Zinc800 = Color(0xFF1C1C20)
private val Zinc700 = Color(0xFF2A2A30)
private val Zinc400 = Color(0xFF8E8E99)
private val SkyBlue = Color(0xFF43B0F1)

// ─── Tab model ────────────────────────────────────────────────────────────────
private enum class HomeTab(
    val label: String,
    val iconRes: Int,
) {
    HOME("Home", R.drawable.home_icon),
    SERVICES("Services", R.drawable.services_icon),
    WALLET("Wallet", R.drawable.wallet_icon),
    PROFILE("Profile", R.drawable.user_icon),
}

// ─── Shell ────────────────────────────────────────────────────────────────────
@Composable
fun HomeShell() {
    var selectedTab    by remember { mutableStateOf(HomeTab.HOME) }
    var drawerOpen     by remember { mutableStateOf(false) }
    var searchQuery    by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    Box(modifier = Modifier.fillMaxSize().background(Zinc900)) {

        // ── Main content (fills everything; bottom pad so content clears pill) ─
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (drawerOpen) 0.dp else 130.dp)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "tab_switch",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    HomeTab.HOME     -> HomeTabScreen()
                    HomeTab.SERVICES -> ServicesScreen()
                    HomeTab.WALLET   -> WalletScreen()
                    HomeTab.PROFILE  -> AccountScreen()
                }
            }
        }

        // ── Top bar — always on top ────────────────────────────────────────────
        ArkTopBar(hasNotification = true)

        // ── Scrim — dismiss drawer by tapping outside ──────────────────────────
        if (drawerOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        drawerOpen = false
                        searchQuery = ""
                    }
            )
        }

        // ── Bottom layer: pill + nav (or drawer when open) ─────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            AnimatedVisibility(
                visible = drawerOpen,
                enter = slideInVertically(
                    spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium)
                ) { it },
                exit = slideOutVertically(tween(260)) { it }
            ) {
                SearchDrawerSheet(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onDismiss = { drawerOpen = false; searchQuery = "" },
                    focusRequester = focusRequester
                )
            }

            if (!drawerOpen) {
                // Floating search pill
                SearchPill(
                    onClick = {
                        drawerOpen = true
                    }
                )
            } else {
                // When drawer is open, show an active search pill INSIDE the drawer top
                // (drawer already contains it — just a spacer here)
            }

            if (!drawerOpen) {
                // Bottom nav bar
                ArkBottomNav(selected = selectedTab, onSelect = { selectedTab = it })
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

// ─── Top bar ──────────────────────────────────────────────────────────────────
@Composable
private fun ArkTopBar(hasNotification: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good morning 👋",
                fontFamily = RedHatDisplayFontFamily,
                fontSize = 13.sp,
                color = Zinc400
            )
            Text(
                text = "Find your Ark",
                fontFamily = AgrandirFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
        }

        // Notification bell
        Box {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Zinc800)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.bell_icon),
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (hasNotification) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(SkyBlue)
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                )
            }
        }
    }
}

// ─── Floating search pill (collapsed state) ───────────────────────────────────
@Composable
private fun SearchPill(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(Zinc800)
            .clickable { onClick() }
            .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.search_icon),
            contentDescription = null,
            tint = SkyBlue,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "What are you Looking for?",
            color = Zinc400,
            fontFamily = RedHatDisplayFontFamily,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        // Later chip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Zinc700)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.clock_icon),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Later",
                color = Color.White,
                fontFamily = RedHatDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }
    }
}

// ─── Search drawer sheet (rises from below, hides navbar) ────────────────────
@Composable
private fun SearchDrawerSheet(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    focusRequester: FocusRequester
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Zinc800)
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Zinc700)
            )
        }

        Spacer(Modifier.height(14.dp))

        // Active search pill inside drawer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(Zinc700)
                .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.search_icon),
                contentDescription = null,
                tint = SkyBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onDismiss() }),
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(SkyBlue),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            "Search properties, areas…",
                            color = Zinc400,
                            fontFamily = RedHatDisplayFontFamily,
                            fontSize = 15.sp
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
        }

        Spacer(Modifier.height(20.dp))

        // Quick category chips
        val categories = listOf("🏠 Rent", "🏢 Buy", "🏨 Short Stay", "🏗 New Dev")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Zinc900)
                        .clickable { onQueryChange(cat.drop(3)) }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = cat,
                        color = Color.White,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Trending label
        Text(
            text = "Trending searches",
            color = Zinc400,
            fontFamily = RedHatDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(10.dp))

        val trending = listOf(
            "2-bedroom in Westlands",
            "Affordable Nairobi CBD",
            "Studios in Kilimani",
            "Furnished apartments"
        )
        trending.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onQueryChange(item); onDismiss() }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.search_icon),
                    contentDescription = null,
                    tint = Zinc400,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = item,
                    color = Color.White,
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// ─── Bottom navigation bar ────────────────────────────────────────────────────
@Composable
private fun ArkBottomNav(selected: HomeTab, onSelect: (HomeTab) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .drawBehind {
                drawLine(
                    color = Zinc800,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HomeTab.entries.forEach { tab ->
            val isSelected = selected == tab
            
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(tab.iconRes),
                    contentDescription = tab.label,
                    tint = if (isSelected) Color.White else Zinc400,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = tab.label,
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    color = if (isSelected) Color.White else Zinc400
                )
            }
        }
    }
}

