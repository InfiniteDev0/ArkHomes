package com.arkhomes.features.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.arkhomes.R
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.Black
import com.arkhomes.ui.theme.RedHatDisplayFontFamily
import com.arkhomes.ui.theme.White

@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    fun proceed() {
        viewModel.completeOnboarding()
        onOnboardingComplete()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Full-screen background image
        Image(
            painter = painterResource(R.drawable.onboard),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark gradient overlay — light at top, heavy at bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Black.copy(alpha = 0.10f),
                            0.40f to Black.copy(alpha = 0.30f),
                            0.70f to Black.copy(alpha = 0.72f),
                            1.0f to Black.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        // Content pinned to bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.Start
        ) {

            // Headline: mixed colour, two-part
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = White,
                            fontFamily = AgrandirFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 40.sp
                        )
                    ) {
                        append("The Fastest Way\nto ")
                    }
                    withStyle(
                        SpanStyle(
                            color = Color(0xFF43B0F1),
                            fontFamily = AgrandirFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 40.sp
                        )
                    ) {
                        append("Find\nYour Ark")
                    }
                },
                lineHeight = 52.sp
            )

            Spacer(Modifier.height(32.dp))

            // Primary CTA
            Button(
                onClick = ::proceed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF43B0F1),
                    contentColor = White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    text = "Find an Ark",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
            }

            Spacer(Modifier.height(22.dp))

            // Already a member row
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
    text = buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        ) {
            append("Already a member? ")
        }
        withStyle(
            style = SpanStyle(
                color = Color(0xFF43B0F1),
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline // underline only "Log in"
            )
        ) {
            append("Log in")
        }
    },
    fontSize = 15.sp,
    modifier = Modifier.clickable { onLoginClick() }
)

            }
        }
    }
}
