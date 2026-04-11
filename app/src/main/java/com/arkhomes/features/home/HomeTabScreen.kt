package com.arkhomes.features.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.arkhomes.R
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.RedHatDisplayFontFamily

private val Zinc900 = Color(0xFF111114)
private val Zinc800 = Color(0xFF1C1C20)
private val Zinc700 = Color(0xFF2A2A30)
private val Zinc400 = Color(0xFF8E8E99)
private val SkyBlue = Color(0xFF43B0F1)

private data class PropertyCard(
    val title: String,
    val area: String,
    val price: String,
    val tag: String,
    val imageUrl: String,
)

private val nearbyProperties = listOf(
    PropertyCard("Ushirika Towers", "Salhiya, Mweni Rd · Nairobi", "KSh 35,000/mo", "Rent", "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600"),
    PropertyCard("Vantage Residences", "Westlands, Nairobi", "KSh 65,000/mo", "Rent", "https://images.unsplash.com/photo-1515263487990-61b07816b324?w=600"),
    PropertyCard("The Greens", "Karen, Nairobi", "KSh 120,000/mo", "Luxury", "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=600"),
)

private val featuredProperties = listOf(
    PropertyCard("Kilimani Studio", "Kilimani, Nairobi", "KSh 28,000/mo", "Studio", "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=600"),
    PropertyCard("CBD Exec Suite", "CBD, Nairobi", "KSh 55,000/mo", "Buy", "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=600"),
    PropertyCard("Lavington Flat", "Lavington, Nairobi", "KSh 80,000/mo", "New Dev", "https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=600"),
)

@Composable
fun HomeTabScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc900),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Top spacing (behind the top bar) — it's a Box layout so topbar floats above
        item { Spacer(Modifier.statusBarsPadding().height(80.dp)) }

        // ── Map / hero banner ──────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Zinc800)
            ) {
                AsyncImage(
                    model = "https://api.mapbox.com/styles/v1/mapbox/dark-v11/static/-1.2921,36.8219,12,0/600x400?access_token=pk.placeholder",
                    contentDescription = "Map",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.map_icon)
                )
                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Zinc900.copy(alpha = 0.85f))
                            )
                        )
                )
                // Map hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Zinc800.copy(alpha = 0.9f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.map_icon),
                            contentDescription = null,
                            tint = SkyBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Explore on map",
                            color = Color.White,
                            fontFamily = RedHatDisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // ── Near by ────────────────────────────────────────────────────────────
        item {
            SectionHeader(title = "Near by", actionLabel = "See all")
        }

        item { Spacer(Modifier.height(12.dp)) }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(nearbyProperties) { prop ->
                    NearbyCard(prop)
                }
            }
        }

        item { Spacer(Modifier.height(28.dp)) }

        // ── Featured ───────────────────────────────────────────────────────────
        item {
            SectionHeader(title = "Featured", actionLabel = "See all")
        }

        item { Spacer(Modifier.height(12.dp)) }

        items(featuredProperties) { prop ->
            FeaturedCard(prop)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color.White
        )
        Text(
            text = actionLabel,
            fontFamily = RedHatDisplayFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = SkyBlue,
            modifier = Modifier.clickable { }
        )
    }
}

@Composable
private fun NearbyCard(prop: PropertyCard) {
    Box(
        modifier = Modifier
            .width(220.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Zinc800)
            .clickable { }
    ) {
        AsyncImage(
            model = prop.imageUrl,
            contentDescription = prop.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.building)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )
        // Tag chip
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(SkyBlue)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = prop.tag,
                color = Color.White,
                fontFamily = RedHatDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = prop.title,
                color = Color.White,
                fontFamily = RedHatDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = prop.area,
                color = Zinc400,
                fontFamily = RedHatDisplayFontFamily,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FeaturedCard(prop: PropertyCard) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Zinc800)
            .clickable { }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Zinc700)
        ) {
            AsyncImage(
                model = prop.imageUrl,
                contentDescription = prop.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.building)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = prop.title,
                color = Color.White,
                fontFamily = RedHatDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.locate),
                    contentDescription = null,
                    tint = Zinc400,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = prop.area,
                    color = Zinc400,
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = prop.price,
                    color = SkyBlue,
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Zinc700)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = prop.tag,
                        color = Color.White,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

