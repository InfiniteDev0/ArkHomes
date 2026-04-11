package com.arkhomes.features.services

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkhomes.R
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.RedHatDisplayFontFamily

private val Zinc900 = Color(0xFF111114)
private val Zinc800 = Color(0xFF1C1C20)
private val Zinc700 = Color(0xFF2A2A30)
private val Zinc400 = Color(0xFF8E8E99)
private val SkyBlue = Color(0xFF43B0F1)

private data class Service(val title: String, val subtitle: String, val iconRes: Int, val tag: String)

private val services = listOf(
    Service("Pay Rent", "Settle rent instantly via M-Pesa", R.drawable.payrent, "Finance"),
    Service("Maintenance", "Log and track repair requests", R.drawable.activity_icon, "Support"),
    Service("Chat Agent", "Talk directly to your agent", R.drawable.chat_icon, "Comms"),
    Service("Find Movers", "Book trusted moving companies", R.drawable.building, "Logistics"),
    Service("Utility Bills", "Manage water, electricity & more", R.drawable.wallet_icon, "Finance"),
    Service("Legal Help", "Tenancy agreements & disputes", R.drawable.checkcircle, "Legal"),
)

@Composable
fun ServicesScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc900),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Spacer(Modifier.height(80.dp))
                Text(
                    text = "Services",
                    fontFamily = AgrandirFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Everything your home needs, in one place.",
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 14.sp,
                    color = Zinc400
                )
            }
        }

        items(services) { service ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Zinc800)
                    .clickable { }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SkyBlue.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(service.iconRes),
                        contentDescription = service.title,
                        tint = SkyBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = service.title,
                        color = Color.White,
                        fontFamily = RedHatDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = service.subtitle,
                        color = Zinc400,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Zinc700)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = service.tag,
                        color = Zinc400,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

