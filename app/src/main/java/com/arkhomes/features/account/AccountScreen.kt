package com.arkhomes.features.account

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
private val ArkRed  = Color(0xFFEF4444)

private data class ProfileMenuItem(val label: String, val subtitle: String, val iconRes: Int)

private val menuItems = listOf(
    ProfileMenuItem("My Properties",   "2 active listings",        R.drawable.home_icon),
    ProfileMenuItem("Notifications",   "3 unread",                 R.drawable.bell_icon),
    ProfileMenuItem("My Documents",    "Lease, ID & receipts",     R.drawable.checkcircle),
    ProfileMenuItem("Payment Methods", "M-Pesa · Bank",            R.drawable.wallet_icon),
    ProfileMenuItem("Help & Support",  "Chat with us",             R.drawable.chat_icon),
    ProfileMenuItem("Settings",        "Account & privacy",        R.drawable.activity_icon),
)

@Composable
fun AccountScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc900),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(80.dp))

                // Avatar
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(2.dp, SkyBlue, CircleShape)
                ) {
                    AsyncImage(
                        model = null,
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.defaultavatar)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "James Kamau",
                    fontFamily = AgrandirFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "james.kamau@gmail.com",
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 14.sp,
                    color = Zinc400
                )

                Spacer(Modifier.height(20.dp))

                // Stats row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Zinc800)
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        Triple("2", "Properties", R.drawable.home_icon),
                        Triple("5", "Reviews",    R.drawable.checkcircle),
                        Triple("1", "Saved",      R.drawable.activity_icon),
                    ).forEach { (value, label, icon) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                painter = painterResource(icon),
                                contentDescription = null,
                                tint = SkyBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = value,
                                color = Color.White,
                                fontFamily = AgrandirFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                text = label,
                                color = Zinc400,
                                fontFamily = RedHatDisplayFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
            }
        }

        // Menu items
        items(menuItems.size) { i ->
            val item = menuItems[i]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Zinc800)
                    .clickable { }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SkyBlue.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label,
                        tint = SkyBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.label,
                        color = Color.White,
                        fontFamily = RedHatDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = item.subtitle,
                        color = Zinc400,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 12.sp
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.back_arrow),
                    contentDescription = null,
                    tint = Zinc400,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Sign out
        item {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ArkRed.copy(alpha = 0.10f))
                    .clickable { }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign Out",
                    color = ArkRed,
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

