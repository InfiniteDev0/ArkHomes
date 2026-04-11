package com.arkhomes.features.setup

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.arkhomes.R
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.RedHatDisplayFontFamily
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

// ─── Brand token ──────────────────────────────────────────────────────────────
private val SkyBlue = Color(0xFF43B0F1)

private enum class SetupStep {
    GOAL,
    DISCOVERY,
    PHONE,
    OTP,
    LOCATION
}

// ─── Entry point ──────────────────────────────────────────────────────────────
@Composable
fun SetupFlowScreen(onSetupComplete: () -> Unit) {
    var currentStep by rememberSaveable { mutableStateOf(SetupStep.GOAL) }

    Box(modifier = Modifier.fillMaxSize()) {

        // Shared background across all steps
        Box(modifier = Modifier.fillMaxSize().background(Color.White))

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            StepProgressBar(currentStep = currentStep)

            Spacer(Modifier.height(24.dp))

            // Steps slide up from the bottom; outgoing step fades/slides up
            AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        (slideInVertically(tween(360)) { it / 3 } + fadeIn(tween(360))) togetherWith
                                (slideOutVertically(tween(220)) { -it / 6 } + fadeOut(tween(220)))
                    },
                    label = "setup_step",
                    modifier = Modifier.fillMaxWidth().weight(1f)
            ) { step ->
                when (step) {
                    SetupStep.GOAL -> GoalStep { currentStep = SetupStep.DISCOVERY }
                    SetupStep.DISCOVERY -> DiscoveryStep { currentStep = SetupStep.PHONE }
                    SetupStep.PHONE -> PhoneStep { currentStep = SetupStep.OTP }
                    SetupStep.OTP -> OtpStep { currentStep = SetupStep.LOCATION }
                    SetupStep.LOCATION -> LocationStep { onSetupComplete() }
                }
            }

            Spacer(Modifier.height(36.dp))
        }
    }
}

// ─── Top progress bar ─────────────────────────────────────────────────────────
@Composable
private fun StepProgressBar(currentStep: SetupStep) {
    val steps = SetupStep.entries
    val currentIndex = steps.indexOf(currentStep)
    Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, _ ->
            val active = index == currentIndex
            val done = index < currentIndex
            Box(
                    modifier =
                            Modifier.weight(if (active) 2.2f else 1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                            if (done || active) Color.Black
                                            else Color.Gray.copy(alpha = 0.22f)
                                    )
            )
        }
    }
}

// ─── Step 1: Goal ─────────────────────────────────────────────────────────────
@Composable
private fun GoalStep(onNext: () -> Unit) {
    val selectedOptions = remember { mutableStateListOf<String>() }
    val options = listOf(
        "I wanna find better housing",
        "Live in a safe neighbourhood",
        "Manage my home from one app",
        "Deal with reliable agents",
        "I'm moving out soon",
        "Planning a future move",
        "Find affordable housing",
        "Buy my future home"
    )
    val visible = remember {
        mutableStateListOf<Boolean>().apply { repeat(options.size) { add(false) } }
    }
    LaunchedEffect(Unit) {
        visible.indices.forEach { i ->
            delay(i * 60L)
            visible[i] = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp)) {
        Spacer(Modifier.height(4.dp))
        StepTitle("What brings\nyou to Ark?")
        Spacer(Modifier.height(8.dp))
        StepSubtitle("Tell us how you'd like to use the app")
        Spacer(Modifier.height(28.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(options.size) { index ->
                val option = options[index]
                AnimatedVisibility(
                    visible = visible.getOrElse(index) { false },
                    enter = slideInVertically(tween(300)) { it / 2 } + fadeIn(tween(300))
                ) {
                    SimpleOptionPill(
                        label = option,
                        selected = selectedOptions.contains(option),
                        onClick = {
                            if (selectedOptions.contains(option)) selectedOptions.remove(option)
                            else selectedOptions.add(option)
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = selectedOptions.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column {
                Spacer(Modifier.height(16.dp))
                ContinueButton(onClick = onNext)
            }
        }
    }
}

// ─── Step 2: Discovery ────────────────────────────────────────────────────────
@Composable
private fun DiscoveryStep(onNext: () -> Unit) {
    val selectedOptions = remember { mutableStateListOf<String>() }
    val options = listOf(
        "Friend or Family",
        "Instagram / TikTok",
        "Google Search",
        "App Store",
        "Agent or Broker",
        "Other"
    )
    val visible = remember {
        mutableStateListOf<Boolean>().apply { repeat(options.size) { add(false) } }
    }
    LaunchedEffect(Unit) {
        visible.indices.forEach { i ->
            delay(i * 60L)
            visible[i] = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp)) {
        Spacer(Modifier.height(4.dp))
        StepTitle("How did you\nhear about us?")
        Spacer(Modifier.height(8.dp))
        StepSubtitle("This helps us grow the right way")
        Spacer(Modifier.height(28.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(options.size) { index ->
                val option = options[index]
                AnimatedVisibility(
                    visible = visible.getOrElse(index) { false },
                    enter = slideInVertically(tween(300)) { it / 2 } + fadeIn(tween(300))
                ) {
                    SimpleOptionPill(
                        label = option,
                        selected = selectedOptions.contains(option),
                        onClick = {
                            if (selectedOptions.contains(option)) selectedOptions.remove(option)
                            else selectedOptions.add(option)
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = selectedOptions.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column {
                Spacer(Modifier.height(16.dp))
                ContinueButton(onClick = onNext)
            }
        }
    }
}

// ─── Step 3: Phone number ─────────────────────────────────────────────────────
@Composable
private fun PhoneStep(onNext: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    val isValid = phone.length == 9

    StepContainer(bottomContent = { ContinueButton(text = "Send Code", onClick = onNext, enabled = isValid) }) {
        StepTitle("What's your\nnumber?")
        Spacer(Modifier.height(8.dp))
        StepSubtitle("We'll send a 5-digit code to verify you")
        Spacer(Modifier.height(32.dp))

        // Kenyan phone row
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.05f))
                                .border(
                                        1.dp,
                                        Color.Black.copy(alpha = 0.1f),
                                        RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = "🇰🇪  +254",
                    color = Color.Black,
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
            )
            // Divider
            Box(
                    modifier =
                            Modifier.padding(horizontal = 14.dp)
                                    .height(22.dp)
                                    .width(1.dp)
                                    .background(Color.Black.copy(alpha = 0.15f))
            )
            BasicTextField(
                    value = phone,
                    onValueChange = {
                        if (it.length <= 9 && it.all { c -> c.isDigit() }) phone = it
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    textStyle =
                            TextStyle(
                                    color = Color.Black,
                                    fontSize = 16.sp,
                                    fontFamily = RedHatDisplayFontFamily
                            ),
                    cursorBrush = SolidColor(SkyBlue),
                    decorationBox = { innerField ->
                        if (phone.isEmpty()) {
                            Text(
                                    "712 345 678",
                                    color = Color.Gray,
                                    fontSize = 16.sp,
                                    fontFamily = RedHatDisplayFontFamily
                            )
                        }
                        innerField()
                    },
                    modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

// ─── Step 4: OTP ──────────────────────────────────────────────────────────────
@Composable
private fun OtpStep(onNext: () -> Unit) {
    var digits by remember { mutableStateOf("") }
    val isComplete = digits.length == 6

    StepContainer(
        bottomContent = {
            ContinueButton(
                text = "Verify",
                enabled = isComplete,
                onClick = onNext
            )
        }
    ) {
        StepTitle("We just sent you an SMS")
        Spacer(Modifier.height(16.dp))
        Text(
                text = "Enter the security code we sent to\n******* 123",
                fontFamily = RedHatDisplayFontFamily,
                fontSize = 16.sp,
                color = Color.DarkGray
        )
        Spacer(Modifier.height(36.dp))

        // 6 separate boxes rendered on top of an invisible BasicTextField
        BasicTextField(
                value = digits,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) digits = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(Color.Transparent),
                textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
                decorationBox = {
                    Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                    ) {
                        (0..5).forEach { i ->
                            val isCurrent = i == digits.length
                            Box(
                                    modifier =
                                            Modifier.weight(1f)
                                                    .height(60.dp)
                                                    .background(Color.White, RoundedCornerShape(12.dp))
                                                    .border(
                                                            width = if (isCurrent) 2.dp else 1.dp,
                                                            color =
                                                                    if (isCurrent) Color(0xFF173518)
                                                                    else
                                                                            Color.Gray.copy(alpha = 0.5f),
                                                            shape = RoundedCornerShape(12.dp)
                                                    ),
                                    contentAlignment = Alignment.Center
                            ) {
                                Text(
                                        text = digits.getOrNull(i)?.toString() ?: "",
                                        color = Color.Black,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = RedHatDisplayFontFamily
                                )
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(36.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                    text = "Didn't receive a code?",
                    color = Color(0xFF173518),
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { /* resend */}
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

// ─── Step 5: Location ─────────────────────────────────────────────────────────
@Composable
private fun LocationStep(onGoHome: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var locationLabel by remember { mutableStateOf("") }
    var locationCaptured by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted =
            results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            isLoading = true
            permissionDenied = false
            scope.launch {
                val label = fetchCurrentAddress(context, fusedClient)
                isLoading = false
                if (label != null) {
                    locationLabel = label
                    locationCaptured = true
                }
            }
        } else {
            isLoading = false
            permissionDenied = true
        }
    }

    StepContainer(bottomContent = {}) {
        StepTitle("Find Your Current Ark?")
        Spacer(Modifier.height(8.dp))
        StepSubtitle("Connect to your current home to begin.")
        Spacer(Modifier.height(32.dp))

        // ── Location input row ───────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.5.dp, Color.Black, RoundedCornerShape(8.dp))
                .clickable {
                    if (isLoading || locationCaptured) return@clickable
                    permissionDenied = false
                    val fine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    )
                    val coarse = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                    if (fine == PackageManager.PERMISSION_GRANTED ||
                        coarse == PackageManager.PERMISSION_GRANTED
                    ) {
                        isLoading = true
                        scope.launch {
                            val label = fetchCurrentAddress(context, fusedClient)
                            isLoading = false
                            if (label != null) {
                                locationLabel = label
                                locationCaptured = true
                            }
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.Black
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.locate),
                    contentDescription = "Detect my location",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Black
                )
            }

            Spacer(Modifier.width(12.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (locationLabel.isEmpty()) {
                    Text(
                        text = if (isLoading) "Detecting location\u2026" else "Tap to detect your location",
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontFamily = RedHatDisplayFontFamily
                    )
                } else {
                    Text(
                        text = locationLabel,
                        color = Color.Black,
                        fontSize = 16.sp,
                        fontFamily = RedHatDisplayFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // ── Permission denied message ────────────────────────────
        AnimatedVisibility(
            visible = permissionDenied,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Location access is needed to connect to your Ark. Enable it in Settings.",
                    fontFamily = RedHatDisplayFontFamily,
                    fontSize = 13.sp,
                    color = Color(0xFFEF4444),
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Open Settings",
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Connect button: appears only after location is captured ──
        AnimatedVisibility(
            visible = locationCaptured,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1A1A))
                    .clickable { onGoHome() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Connect to your Ark",
                    color = Color.White,
                    fontFamily = RedHatDisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}
// ─── Shared composables ───────────────────────────────────────────────────────

@Composable
private fun StepContainer(
        modifier: Modifier = Modifier.verticalScroll(rememberScrollState()),
        bottomContent: @Composable () -> Unit,
        content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp)) {
        Column(modifier = Modifier.weight(1f).then(modifier), content = content)
        bottomContent()
    }
}

@Composable
private fun StepTitle(text: String) {
    Text(
            text = text,
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            color = Color.Black
    )
}

@Composable
private fun StepSubtitle(text: String) {
    Text(text = text, fontFamily = RedHatDisplayFontFamily, fontSize = 14.sp, color = Color.Gray)
}

@Composable
private fun ContinueButton(
    onClick: () -> Unit,
    text: String = "Continue",
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(50.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White,
            disabledContainerColor = Color.Black.copy(alpha = 0.25f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = text,
            fontFamily = RedHatDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
    }
}

// ─── Option Pill variants ─────────────────────────────────────────────────────

@Composable
private fun SimpleOptionPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Using a specific corner radius instead of full rounded "pill" shape
            .clip(RoundedCornerShape(8.dp)) 
            .background(
                if (selected) Color.Black else Color(0xFFF1F5F9) // Black when active, Light Grayish when inactive
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 20.dp), // Adjusted padding to match the image height
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = RedHatDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = if (selected) Color.White else Color(0xFF0F172A) // White text when selected
        )
    }
}

// ─── Location helpers ─────────────────────────────────────────────────────────

@SuppressLint("MissingPermission")
private suspend fun fetchCurrentAddress(
    context: Context,
    fusedClient: FusedLocationProviderClient
): String? {
    val location: Location? = try {
        suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            fusedClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
            cont.invokeOnCancellation { cts.cancel() }
        }
    } catch (e: SecurityException) {
        null
    }
    location ?: return null
    return try {
        geocodeAddress(context, location.latitude, location.longitude)
    } catch (e: Exception) {
        null
    }
}

private suspend fun geocodeAddress(
    context: Context,
    lat: Double,
    lon: Double
): String? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, Locale.getDefault())
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { cont ->
            geocoder.getFromLocation(lat, lon, 1) { addresses ->
                cont.resume(addresses.firstOrNull()?.toLocationDisplayName())
            }
        }
    } else {
        withContext(Dispatchers.IO) {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.toLocationDisplayName()
        }
    }
}

private fun Address.toLocationDisplayName(): String {
    val parts = listOfNotNull(subLocality, locality, adminArea)
    return parts.take(2).joinToString(", ").ifBlank { countryName ?: "Unknown location" }
}