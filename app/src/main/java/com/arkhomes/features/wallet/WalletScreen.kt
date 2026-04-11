package com.arkhomes.features.wallet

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
private val Zinc400 = Color(0xFF8E8E99)
private val SkyBlue = Color(0xFF43B0F1)
private val ArkGreen = Color(0xFF22C55E)
private val ArkRed   = Color(0xFFEF4444)

private data class Txn(val label: String, val date: String, val amount: String, val credit: Boolean)

private val txns = listOf(
    Txn("Rent — Nov 2025",       "01 Nov 2025", "- KSh 35,000", false),
    Txn("Deposit Received",      "28 Oct 2025", "+ KSh 10,000", true),
    Txn("Maintenance Refund",    "20 Oct 2025", "+ KSh 2,500",  true),
    Txn("Rent — Oct 2025",       "01 Oct 2025", "- KSh 35,000", false),
    Txn("Water Bill",            "15 Sep 2025", "- KSh 800",    false),
    Txn("Agent Commission",      "02 Sep 2025", "- KSh 3,500",  false),
)

@Composable
fun WalletScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Zinc900),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(80.dp))
                Text(
                    text = "Wallet",
                    fontFamily = AgrandirFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(20.dp))

                // Balance card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F2744), SkyBlue.copy(alpha = 0.55f))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Available Balance",
                            color = Color.White.copy(alpha = 0.7f),
                            fontFamily = RedHatDisplayFontFamily,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "KSh 12,500",
                            color = Color.White,
                            fontFamily = AgrandirFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp
                        )
                        Spacer(Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf("Top Up", "Pay Rent", "Withdraw").forEach { action ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .clickable { }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = action,
                                        color = Color.White,
                                        fontFamily = RedHatDisplayFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text(
                    text = "Transactions",
                    fontFamily = AgrandirFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        items(txns) { txn ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Zinc800)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (txn.credit) ArkGreen.copy(alpha = 0.12f)
                            else ArkRed.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.payrent),
                        contentDescription = null,
                        tint = if (txn.credit) ArkGreen else ArkRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = txn.label,
                        color = Color.White,
                        fontFamily = RedHatDisplayFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Text(
                        text = txn.date,
                        color = Zinc400,
                        fontFamily = RedHatDisplayFontFamily,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = txn.amount,
                    color = if (txn.credit) ArkGreen else ArkRed,
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

