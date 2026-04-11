package com.arkhomes.features.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.arkhomes.R
import com.arkhomes.ui.theme.AgrandirFontFamily
import com.arkhomes.ui.theme.ArkGold500
import com.arkhomes.ui.theme.ArkSlate900
import com.arkhomes.ui.theme.Black
import com.arkhomes.ui.theme.RedHatDisplayFontFamily
import com.arkhomes.ui.theme.White

// ─── Colour tokens local to auth ──────────────────────────────────────────────
// Glassy dark tones
private val SheetTop    = Color(0xCC000000)   // light black, ~80% opacity
private val SheetBottom = Color(0xE6000000)   // deeper black, ~90% opacity
 // deep teal
private val ButtonBg    = Color(0xFF1A2E3D)   // dark navy button
private val ButtonText  = White

// ─── Entry point ──────────────────────────────────────────────────────────────
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onSocialLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Which mode is the user in: choose-method, email-login, email-register
    var mode by remember { mutableStateOf(AuthMode.CHOOSE) }

    // Social login loading — brief visual feedback before navigating to setup flow
    var socialLoading by remember { mutableStateOf(false) }
    LaunchedEffect(socialLoading) {
        if (socialLoading) {
            kotlinx.coroutines.delay(1_400L)
            onSocialLogin()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onAuthSuccess()
    }
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Top: background photo ────────────────────────────────────────────
        Image(
            painter = painterResource(R.drawable.onboard),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.58f)   // photo occupies top 58 %
        )

        // Scrim to blend photo → sheet
        Box(
    modifier = Modifier
        .fillMaxWidth()
        .fillMaxSize(0.65f)
        .align(Alignment.BottomCenter)
        .background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.55f to SheetTop,
                    1.0f to SheetBottom
                )
            )
        )
)



        // ── Bottom: rounded sheet ────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to SheetTop,
                            1.0f to SheetBottom
                        )
                    )
                )
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "auth_mode"
            ) { currentMode ->

                when (currentMode) {
                    AuthMode.CHOOSE -> ChooseMethodContent(
                        onGoogleClick   = { socialLoading = true },
                        onFacebookClick = { socialLoading = true },
                        onEmailClick    = { mode = AuthMode.EMAIL_LOGIN },
                        onLoginClick    = { mode = AuthMode.EMAIL_LOGIN },
                        socialLoading   = socialLoading
                    )
                    AuthMode.EMAIL_LOGIN -> EmailLoginContent(
                        isLoading = uiState.isLoading,
                        onLogin = { email, pw -> viewModel.login(email, pw) },
                        onSwitchToRegister = { mode = AuthMode.EMAIL_REGISTER },
                        onBack = { mode = AuthMode.CHOOSE }
                    )
                    AuthMode.EMAIL_REGISTER -> EmailRegisterContent(
                        isLoading = uiState.isLoading,
                        onRegister = { fn, ln, email, pw ->
                            viewModel.register(fn, ln, email, pw)
                        },
                        onSwitchToLogin = { mode = AuthMode.EMAIL_LOGIN },
                        onBack = { mode = AuthMode.CHOOSE }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ArkSlate900,
                contentColor = White,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

private enum class AuthMode { CHOOSE, EMAIL_LOGIN, EMAIL_REGISTER }

// ─── Choose-method sheet ───────────────────────────────────────────────────────
@Composable
private fun ChooseMethodContent(
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
    onLoginClick: () -> Unit,
    socialLoading: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "Let's get you in",
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Choose how you want to join",
            fontFamily = RedHatDisplayFontFamily,
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.55f)
        )

        Spacer(Modifier.height(28.dp))

        if (socialLoading) {
            // Brief loading state while the app transitions to setup flow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF43B0F1),
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(36.dp)
                )
            }
        } else {
            SocialButton(
                iconRes = R.drawable.ic_google,
                label = "Continue with Google",
                onClick = onGoogleClick
            )

            Spacer(Modifier.height(12.dp))

            SocialButton(
                iconRes = R.drawable.ic_facebook,
                label = "Continue with Facebook",
                onClick = onFacebookClick
            )

            Spacer(Modifier.height(12.dp))

            SocialButton(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = "Continue with Email",
                onClick = onEmailClick
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.SemiBold)) {
                    append("Already a member? ")
                }
                withStyle(SpanStyle(color = Color(0xFF43B0F1), fontWeight = FontWeight.Bold)) {
                    append("Log in")
                }
            },
            fontSize = 16.sp,
            modifier = Modifier.clickable { onLoginClick() }
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = White.copy(alpha = 0.55f), fontSize = 13.sp)) {
                    append("By continuing you agree to Ark's\n")
                }
                withStyle(SpanStyle(color = White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)) {
                    append("Terms & Conditions")
                }
                withStyle(SpanStyle(color = White.copy(alpha = 0.55f), fontSize = 13.sp)) {
                    append(" and ")
                }
                withStyle(SpanStyle(color = White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)) {
                    append("Privacy Policy")
                }
            },
            textAlign = TextAlign.Center
        )
    }
}

// ─── Email login sheet ─────────────────────────────────────────────────────────
@Composable
private fun EmailLoginContent(
    isLoading: Boolean,
    onLogin: (String, String) -> Unit,
    onSwitchToRegister: () -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "Welcome back",
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sign in to your account",
            fontFamily = RedHatDisplayFontFamily,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.55f)
        )

        Spacer(Modifier.height(28.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            leadingIcon = { Icon(Icons.Default.Email, null, tint = White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) }
        )

        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { onLogin(email, password) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF43B0F1),
                contentColor = White,
                disabledContainerColor = ArkGold500.copy(alpha = 0.5f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Black, strokeWidth = 2.dp)
            } else {
                Text("Sign In", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.SemiBold)) { append("Don't have an account? ") }
                withStyle(SpanStyle(color = Color(0xFF43B0F1), fontWeight = FontWeight.Bold)) { append("Sign Up") }
            },
            fontSize = 15.sp,
            modifier = Modifier.clickable { onSwitchToRegister() }
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Back",
            color = White.copy(alpha = 0.6f),
            fontSize = 13.sp,
            modifier = Modifier.clickable { onBack() }
        )
    }
}

// ─── Email register sheet ──────────────────────────────────────────────────────
@Composable
private fun EmailRegisterContent(
    isLoading: Boolean,
    onRegister: (String, String, String, String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onBack: () -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text(
            text = "Create account",
            fontFamily = AgrandirFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = Color.White
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Join millions finding their Ark",
            fontFamily = RedHatDisplayFontFamily,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.55f)
        )

        Spacer(Modifier.height(28.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            AuthTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = "First Name",
                leadingIcon = { Icon(Icons.Default.Person, null, tint = White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            AuthTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = "Last Name",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            leadingIcon = { Icon(Icons.Default.Email, null, tint = White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) }
        )

        Spacer(Modifier.height(12.dp))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { onRegister(firstName, lastName, email, password) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF43B0F1),
                contentColor = White,
                disabledContainerColor = ArkGold500.copy(alpha = 0.5f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Black, strokeWidth = 2.dp)
            } else {
                Text("Create Account", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = White, fontWeight = FontWeight.SemiBold)) { append("Already a member? ") }
                withStyle(SpanStyle(color = Color(0xFF43B0F1), fontWeight = FontWeight.Bold)) { append("Log in") }
            },
            fontSize = 15.sp,
            modifier = Modifier.clickable { onSwitchToLogin() }
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Back",
            color = White.copy(alpha = 0.6f),
            fontSize = 13.sp,
            modifier = Modifier.clickable { onBack() }
        )
    }
}

// ─── Shared composables ────────────────────────────────────────────────────────
@Composable
private fun SocialButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ButtonBg,
            contentColor = ButtonText
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        } else {
            icon?.invoke()
        }
        Spacer(Modifier.width(14.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White.copy(alpha = 0.85f),
            focusedBorderColor = ArkGold500,
            unfocusedBorderColor = White.copy(alpha = 0.25f),
            focusedLabelColor = ArkGold500,
            unfocusedLabelColor = White.copy(alpha = 0.55f),
            cursorColor = ArkGold500,
            focusedContainerColor = ButtonBg.copy(alpha = 0.7f),
            unfocusedContainerColor = ButtonBg.copy(alpha = 0.5f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}
