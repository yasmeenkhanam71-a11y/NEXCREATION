package com.example.ui.screens.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.DeviceAccountRecognizer
import com.example.auth.DeviceAccountRecognizer.findActivity
import com.example.auth.NativeSignInOutcome
import com.example.auth.RecognizedDeviceAccount
import com.example.data.repository.AuthRepository
import com.example.ui.components.AppleLogo
import com.example.ui.components.GoogleGLogo
import com.example.ui.components.NexoraFuturisticAuthFrontHero
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SwissBorder
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissCoralWash
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissEmeraldWash
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissPrimaryButtonGradient
import com.example.ui.theme.SwissSurface
import com.example.ui.theme.SwissSurfaceSubtle
import com.example.ui.theme.SwissTextMuted
import com.example.ui.theme.SwissTextPrimary
import com.example.ui.theme.SwissTextSecondary
import com.example.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            onAuthSuccess()
        }
    }

    LaunchedEffect(Unit) {
        if (authViewModel.hasActiveSession()) {
            onAuthSuccess()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: Log In, 1: Sign Up
    var showGoogleFallbackSheet by rememberSaveable { mutableStateOf(false) }
    var showAppleFallbackSheet by rememberSaveable { mutableStateOf(false) }
    var showSecretVipDialog by rememberSaveable { mutableStateOf(false) }
    var isGoogleRecognizing by remember { mutableStateOf(false) }
    var isAppleRecognizing by remember { mutableStateOf(false) }

    val recognizedAccounts = remember { authViewModel.getRecognizedDeviceAccounts() }

    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") } // Memory-only
    var confirmPassword by remember { mutableStateOf("") } // Memory-only
    var name by rememberSaveable { mutableStateOf("") }
    var acceptedTerms by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isForgotPassword by rememberSaveable { mutableStateOf(false) }
    var newPasswordReset by remember { mutableStateOf("") } // Memory-only
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Native Android System Account Picker for Google (zero-permission, recognizes device Gmail accounts)
    val googleAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isGoogleRecognizing = false
        if (result.resultCode == Activity.RESULT_OK) {
            val recognized = DeviceAccountRecognizer.parseAccountPickerResult(result.data, provider = "google")
            if (recognized != null) {
                localValidationError = null
                authViewModel.googleSignIn(
                    name = recognized.displayName,
                    email = recognized.email,
                    avatarUrl = recognized.avatarUrl
                )
            } else {
                showGoogleFallbackSheet = true
            }
        } else {
            // If the device has no Google accounts or user dismissed system sheet, offer instant fallback picker
            if (result.data == null) {
                showGoogleFallbackSheet = true
            }
        }
    }

    // Native Android System Account Picker for Apple (recognizes any email/iCloud account on the device)
    val appleAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isAppleRecognizing = false
        if (result.resultCode == Activity.RESULT_OK) {
            val recognized = DeviceAccountRecognizer.parseAccountPickerResult(result.data, provider = "apple")
            if (recognized != null) {
                localValidationError = null
                authViewModel.appleSignIn(
                    name = recognized.displayName,
                    email = recognized.email
                )
            } else {
                showAppleFallbackSheet = true
            }
        } else {
            if (result.data == null) {
                showAppleFallbackSheet = true
            }
        }
    }

    fun startGoogleDeviceSignIn() {
        if (isGoogleRecognizing || uiState.isLoading) return
        localValidationError = null
        authViewModel.clearMessages()
        val activity = context.findActivity()
        if (activity == null) {
            showGoogleFallbackSheet = true
            return
        }
        isGoogleRecognizing = true
        scope.launch {
            when (val outcome = DeviceAccountRecognizer.tryGoogleCredentialManagerSignIn(activity)) {
                is NativeSignInOutcome.Success -> {
                    isGoogleRecognizing = false
                    authViewModel.googleSignIn(
                        name = outcome.account.displayName,
                        email = outcome.account.email,
                        avatarUrl = outcome.account.avatarUrl
                    )
                }
                is NativeSignInOutcome.Cancelled -> {
                    isGoogleRecognizing = false
                }
                is NativeSignInOutcome.NeedsAccountPicker -> {
                    try {
                        googleAccountPickerLauncher.launch(DeviceAccountRecognizer.createGoogleAccountPickerIntent())
                    } catch (_: Throwable) {
                        isGoogleRecognizing = false
                        showGoogleFallbackSheet = true
                    }
                }
            }
        }
    }

    fun startAppleDeviceSignIn() {
        if (isAppleRecognizing || uiState.isLoading) return
        localValidationError = null
        authViewModel.clearMessages()
        val activity = context.findActivity()
        if (activity == null) {
            showAppleFallbackSheet = true
            return
        }
        isAppleRecognizing = true
        scope.launch {
            when (val outcome = DeviceAccountRecognizer.tryFirebaseAppleSignIn(activity)) {
                is NativeSignInOutcome.Success -> {
                    isAppleRecognizing = false
                    authViewModel.appleSignIn(
                        name = outcome.account.displayName,
                        email = outcome.account.email
                    )
                }
                is NativeSignInOutcome.Cancelled -> {
                    isAppleRecognizing = false
                }
                is NativeSignInOutcome.NeedsAccountPicker -> {
                    try {
                        appleAccountPickerLauncher.launch(DeviceAccountRecognizer.createAppleAccountPickerIntent())
                    } catch (_: Throwable) {
                        isAppleRecognizing = false
                        showAppleFallbackSheet = true
                    }
                }
            }
        }
    }

    val isEmailValid = AuthRepository.isValidEmail(email)

    val activePassword = if (isForgotPassword) newPasswordReset else password
    val hasMinLength = activePassword.length >= 8
    val hasUpper = activePassword.any { it.isUpperCase() }
    val hasLower = activePassword.any { it.isLowerCase() }
    val hasDigit = activePassword.any { it.isDigit() }
    val hasSpecial = activePassword.any { !it.isLetterOrDigit() }
    val isPasswordStrictlyValid = hasMinLength && hasUpper && hasLower && hasDigit && hasSpecial
    val passwordsMatch = confirmPassword.isNotEmpty() && password == confirmPassword

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SwissPrimaryBlue,
        unfocusedBorderColor = SwissBorder,
        errorBorderColor = SwissCoral,
        focusedLabelColor = SwissPrimaryBlue,
        unfocusedLabelColor = SwissTextSecondary,
        focusedLeadingIconColor = SwissPrimaryBlue,
        unfocusedLeadingIconColor = SwissTextMuted,
        focusedContainerColor = SwissSurface,
        unfocusedContainerColor = SwissSurface,
        focusedTextColor = SwissTextPrimary,
        unfocusedTextColor = SwissTextPrimary,
        cursorColor = SwissPrimaryBlue
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NexoraFuturisticAuthFrontHero(
                selectedTab = selectedTab,
                onSelectTab = { newTab ->
                    selectedTab = newTab
                    isForgotPassword = false
                    localValidationError = null
                    authViewModel.clearMessages()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Real Error / Success Banners
            val displayedError = localValidationError ?: uiState.errorMessage
            AnimatedVisibility(visible = displayedError != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = SwissCoralWash,
                    border = BorderStroke(1.dp, SwissCoral.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = displayedError.orEmpty(),
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissCoral,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            AnimatedVisibility(visible = uiState.successMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = SwissEmeraldWash,
                    border = BorderStroke(1.dp, SwissEmerald.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = uiState.successMessage.orEmpty(),
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = SwissEmerald,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            // ChatGPT-style Pro Sign-In: Instant Device-Recognized Google & Apple buttons FIRST
            if (!isForgotPassword) {
                // One-tap recognized device account quick-resume card (if previously signed in on device)
                val primarySaved = recognizedAccounts.firstOrNull()
                if (primarySaved != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SwissSurface,
                        border = BorderStroke(1.dp, SwissPrimaryBlue.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !uiState.isLoading) {
                                if (primarySaved.provider == "apple") {
                                    authViewModel.appleSignIn(primarySaved.displayName, primarySaved.email)
                                } else {
                                    authViewModel.googleSignIn(primarySaved.displayName, primarySaved.email)
                                }
                            }
                            .testTag("auth_one_tap_recognized_account")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SwissPrimaryBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = primarySaved.displayName.take(1).uppercase(),
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SwissPrimaryBlue
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Continue as ${primarySaved.displayName}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwissTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = primarySaved.email,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = SwissTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Recognized device account",
                                tint = SwissEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Continue with Google (ChatGPT-style crisp pill with instant device account recognition)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SwissSurface,
                    border = BorderStroke(1.dp, SwissBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = !isGoogleRecognizing && !uiState.isLoading) {
                            startGoogleDeviceSignIn()
                        }
                        .testTag("auth_google_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isGoogleRecognizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SwissPrimaryBlue
                            )
                        } else {
                            GoogleGLogo(size = 20.dp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isGoogleRecognizing) "Recognizing Google account…" else "Continue with Google",
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SwissTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Continue with Apple (ChatGPT-style sleek high-contrast pill with device email recognition)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF0A0D14),
                    border = BorderStroke(1.dp, SwissBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = !isAppleRecognizing && !uiState.isLoading) {
                            startAppleDeviceSignIn()
                        }
                        .testTag("auth_apple_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isAppleRecognizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            AppleLogo(size = 19.dp, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isAppleRecognizing) "Recognizing Apple email…" else "Continue with Apple",
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Divider "OR"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SwissBorder)
                    Text(
                        text = "OR",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SwissTextMuted,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = SwissBorder)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Form Area with Smooth Transition
            AnimatedContent(
                targetState = Triple(isForgotPassword, selectedTab, Unit),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "swiss_auth_form"
            ) { (forgotMode, tab, _) ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (forgotMode) {
                        Text(
                            text = "Reset your password",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SwissTextPrimary
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("Email Address", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            isError = email.isNotEmpty() && !isEmailValid,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_reset_email_input")
                        )

                        OutlinedTextField(
                            value = newPasswordReset,
                            onValueChange = {
                                newPasswordReset = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("New Strong Password", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility",
                                        tint = SwissTextMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_reset_password_input")
                        )

                        if (newPasswordReset.isNotEmpty()) {
                            SwissPasswordStrengthChecklist(
                                hasMinLength = hasMinLength,
                                hasUpper = hasUpper,
                                hasLower = hasLower,
                                hasDigit = hasDigit,
                                hasSpecial = hasSpecial
                            )
                        }

                        SwissPrimaryGradientButton(
                            text = "Update Password",
                            isLoading = uiState.isLoading,
                            enabled = !uiState.isLoading && isEmailValid && isPasswordStrictlyValid,
                            onClick = { authViewModel.resetPassword(email.trim(), newPasswordReset) },
                            modifier = Modifier.testTag("auth_reset_submit_button")
                        )

                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(
                                onClick = {
                                    isForgotPassword = false
                                    localValidationError = null
                                    authViewModel.clearMessages()
                                }
                            ) {
                                Text(
                                    text = "Back to Log In",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwissPrimaryBlue
                                )
                            }
                        }
                    } else if (tab == 1) {
                        // SIGN UP FORM
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                localValidationError = null
                            },
                            placeholder = { Text("Full Name", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("Email Address", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            isError = email.isNotEmpty() && !isEmailValid,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("Password", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility",
                                        tint = SwissTextMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            isError = password.isNotEmpty() && !isPasswordStrictlyValid,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                localValidationError = null
                            },
                            placeholder = { Text("Confirm Password", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle confirm password visibility",
                                        tint = SwissTextMuted
                                    )
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            isError = confirmPassword.isNotEmpty() && !passwordsMatch,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_confirm_password_input")
                        )

                        if (password.isNotEmpty()) {
                            SwissPasswordStrengthChecklist(
                                hasMinLength = hasMinLength,
                                hasUpper = hasUpper,
                                hasLower = hasLower,
                                hasDigit = hasDigit,
                                hasSpecial = hasSpecial
                            )
                        }

                        // Terms & Privacy Policy checkbox
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { acceptedTerms = !acceptedTerms },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = acceptedTerms,
                                onCheckedChange = { acceptedTerms = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SwissPrimaryBlue,
                                    uncheckedColor = SwissBorder,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.testTag("auth_terms_checkbox")
                            )
                            Text(
                                text = buildAnnotatedString {
                                    append("I agree to the ")
                                    withStyle(SpanStyle(color = SwissPrimaryBlue, fontWeight = FontWeight.SemiBold)) {
                                        append("Terms")
                                    }
                                    append(" & ")
                                    withStyle(SpanStyle(color = SwissPrimaryBlue, fontWeight = FontWeight.SemiBold)) {
                                        append("Privacy Policy")
                                    }
                                },
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = SwissTextSecondary
                            )
                        }

                        SwissPrimaryGradientButton(
                            text = "Create Account",
                            isLoading = uiState.isLoading,
                            enabled = !uiState.isLoading,
                            onClick = {
                                when {
                                    name.isBlank() -> localValidationError = "Please enter your full name."
                                    !isEmailValid -> localValidationError = "Please enter a valid email address."
                                    !isPasswordStrictlyValid -> localValidationError = "Password must be 8+ characters with upper, lower, number, and symbol."
                                    !passwordsMatch -> localValidationError = "Passwords do not match."
                                    !acceptedTerms -> localValidationError = "Please accept the Terms & Privacy Policy to continue."
                                    else -> {
                                        localValidationError = null
                                        authViewModel.signUp(
                                            name = name.trim(),
                                            email = email.trim(),
                                            phone = "",
                                            pass = password
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.testTag("auth_submit_button")
                        )
                    } else {
                        // LOG IN FORM
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("Email Address", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            isError = email.isNotEmpty() && !isEmailValid,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localValidationError = null
                                authViewModel.clearMessages()
                            },
                            placeholder = { Text("Password", color = SwissTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility",
                                        tint = SwissTextMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(
                                onClick = {
                                    isForgotPassword = true
                                    localValidationError = null
                                    authViewModel.clearMessages()
                                },
                                modifier = Modifier.testTag("auth_forgot_password_button")
                            ) {
                                Text(
                                    text = "Forgot password?",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SwissPrimaryBlue
                                )
                            }
                        }

                        SwissPrimaryGradientButton(
                            text = "Continue with Email",
                            isLoading = uiState.isLoading,
                            enabled = !uiState.isLoading,
                            onClick = {
                                when {
                                    !isEmailValid -> localValidationError = "Please enter a valid email address."
                                    password.isBlank() -> localValidationError = "Please enter your password."
                                    else -> {
                                        localValidationError = null
                                        authViewModel.login(email.trim(), password)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("auth_submit_button")
                        )
                    }
                }
            }

            if (!isForgotPassword) {
                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Account Switch Link
                TextButton(
                    onClick = {
                        selectedTab = if (selectedTab == 1) 0 else 1
                        localValidationError = null
                        authViewModel.clearMessages()
                    }
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append(if (selectedTab == 1) "Already have an account? " else "New to Nexora AI? ")
                            withStyle(SpanStyle(color = SwissPrimaryBlue, fontWeight = FontWeight.SemiBold)) {
                                append(if (selectedTab == 1) "Log In" else "Sign Up")
                            }
                        },
                        fontFamily = InterFontFamily,
                        fontSize = 13.5.sp,
                        color = SwissTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Discreet Secret Lifetime VIP Access Entry
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF10192F),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showSecretVipDialog = true }
                        .testTag("auth_secret_vip_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Secret Lifetime VIP Access",
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (authViewModel.isSecretVipConfigured()) {
                                "Secret Lifetime VIP Login"
                            } else {
                                "Activate Secret Lifetime VIP Email"
                            },
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
            }
        }
    }

    if (showSecretVipDialog) {
        var vipEmail by remember { mutableStateOf("") }
        var vipPass by remember { mutableStateOf("") }
        var vipError by remember { mutableStateOf<String?>(null) }
        val alreadyConfigured = authViewModel.isSecretVipConfigured()

        Dialog(onDismissRequest = { showSecretVipDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0E1629),
                border = BorderStroke(1.2.dp, Color(0xFFD4AF37).copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("secret_vip_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (alreadyConfigured) "⚡ Secret Lifetime VIP Login" else "⚡ Activate Secret Lifetime VIP",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color(0xFFFDE68A)
                    )
                    Text(
                        text = if (alreadyConfigured) {
                            "Sign in with your Secret VIP Email & Password to unlock Unlimited Lifetime Access across Coding Studio, Python System, Plugin Hub, Code Academy, and all AI tools."
                        } else {
                            "Set your one-time Secret VIP Email & Password (PBKDF2 encrypted). Anyone who logs in with these exact credentials gets Unlimited Lifetime Access to everything."
                        },
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFCBD5E1)
                    )
                    OutlinedTextField(
                        value = vipEmail,
                        onValueChange = { vipEmail = it; vipError = null },
                        placeholder = { Text("Secret VIP Email", color = SwissTextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("secret_vip_email_input")
                    )
                    OutlinedTextField(
                        value = vipPass,
                        onValueChange = { vipPass = it; vipError = null },
                        placeholder = { Text("Secret VIP Password (8+ chars, Aa1!)", color = SwissTextMuted) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("secret_vip_password_input")
                    )
                    if (!vipError.isNullOrBlank()) {
                        Text(
                            text = vipError!!,
                            color = SwissCoral,
                            fontSize = 12.sp,
                            fontFamily = InterFontFamily
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = { showSecretVipDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancel", color = Color(0xFF94A3B8))
                        }
                        Button(
                            onClick = {
                                if (alreadyConfigured) {
                                    if (!AuthRepository.isValidEmail(vipEmail) || vipPass.isBlank()) {
                                        vipError = "Enter your valid Secret VIP email and password."
                                    } else {
                                        showSecretVipDialog = false
                                        authViewModel.login(vipEmail.trim(), vipPass)
                                    }
                                } else {
                                    authViewModel.activateFirstRunSecretVip(vipEmail.trim(), vipPass) { ok, msg ->
                                        if (ok) {
                                            showSecretVipDialog = false
                                        } else {
                                            vipError = msg
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color(0xFF0A0F1D)
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("secret_vip_submit_button")
                        ) {
                            Text(
                                text = if (alreadyConfigured) "Unlock Lifetime VIP" else "Activate & Login",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoogleFallbackSheet) {
        val (hintEmail, _) = remember { authViewModel.getRememberedAccountHint() }
        ChatGptAccountChooserDialog(
            providerName = "Google",
            recognizedAccounts = recognizedAccounts,
            initialEmail = hintEmail,
            onDismiss = { showGoogleFallbackSheet = false },
            onSelectAccount = { pickedName, pickedEmail ->
                showGoogleFallbackSheet = false
                authViewModel.googleSignIn(name = pickedName, email = pickedEmail)
            }
        )
    }

    if (showAppleFallbackSheet) {
        val (hintEmail, _) = remember { authViewModel.getRememberedAccountHint() }
        ChatGptAccountChooserDialog(
            providerName = "Apple",
            recognizedAccounts = recognizedAccounts,
            initialEmail = hintEmail,
            onDismiss = { showAppleFallbackSheet = false },
            onSelectAccount = { pickedName, pickedEmail ->
                showAppleFallbackSheet = false
                authViewModel.appleSignIn(name = pickedName, email = pickedEmail)
            }
        )
    }
}

@Composable
private fun SwissPrimaryGradientButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (enabled) SwissPrimaryButtonGradient
                else androidx.compose.ui.graphics.SolidColor(SwissPrimaryBlue.copy(alpha = 0.45f))
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent,
        shadowElevation = if (enabled) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = text,
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SwissPasswordStrengthChecklist(
    hasMinLength: Boolean,
    hasUpper: Boolean,
    hasLower: Boolean,
    hasDigit: Boolean,
    hasSpecial: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SwissSurface,
        border = BorderStroke(1.dp, SwissBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "PASSWORD REQUIREMENTS",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = SwissTextMuted,
                letterSpacing = 0.9.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwissCheckItem("8+ chars", hasMinLength, Modifier.weight(1f))
                SwissCheckItem("Uppercase", hasUpper, Modifier.weight(1f))
                SwissCheckItem("Lowercase", hasLower, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwissCheckItem("Number", hasDigit, Modifier.weight(1f))
                SwissCheckItem("Symbol", hasSpecial, Modifier.weight(1f))
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SwissCheckItem(label: String, satisfied: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (satisfied) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = if (satisfied) SwissEmerald else SwissTextMuted,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 11.5.sp,
            color = if (satisfied) SwissEmerald else SwissTextSecondary,
            fontWeight = if (satisfied) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/**
 * ChatGPT-style Account Picker Sheet shown only if the device has no configured system Google/Apple
 * accounts or the user dismissed the system picker. Offers instant one-tap sign-in for recognized
 * accounts and a fast single-field email entry that derives the display name automatically.
 */
@Composable
private fun ChatGptAccountChooserDialog(
    providerName: String,
    recognizedAccounts: List<RecognizedDeviceAccount>,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSelectAccount: (name: String, email: String) -> Unit
) {
    var modalEmail by remember { mutableStateOf(initialEmail) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SwissSurface,
            border = BorderStroke(1.dp, SwissBorder),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (providerName == "Google") {
                        GoogleGLogo(size = 22.dp)
                    } else {
                        AppleLogo(size = 22.dp, tint = SwissTextPrimary)
                    }
                    Text(
                        text = "Choose an account",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwissTextPrimary
                    )
                }

                Text(
                    text = "Tap a recognized email or enter your $providerName email to continue directly into Nexora AI.",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = SwissTextSecondary
                )

                if (recognizedAccounts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recognizedAccounts.take(4).forEach { acc ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SwissSurfaceSubtle,
                                border = BorderStroke(1.dp, SwissBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectAccount(acc.displayName, acc.email)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(SwissPrimaryBlue.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acc.displayName.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = SwissPrimaryBlue
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = acc.displayName,
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SwissTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = acc.email,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.sp,
                                            color = SwissTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Tap to sign in",
                                        tint = SwissPrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = SwissBorder)
                }

                OutlinedTextField(
                    value = modalEmail,
                    onValueChange = { modalEmail = it; errorText = null },
                    label = { Text("$providerName Email Address") },
                    placeholder = {
                        Text(
                            if (providerName == "Apple") "name@icloud.com" else "name@gmail.com",
                            color = SwissTextMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SwissPrimaryBlue,
                        unfocusedBorderColor = SwissBorder,
                        focusedTextColor = SwissTextPrimary,
                        unfocusedTextColor = SwissTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                errorText?.let { err ->
                    Text(text = err, fontSize = 12.sp, color = SwissCoral)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = SwissTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanEmail = modalEmail.trim()
                            if (!AuthRepository.isValidEmail(cleanEmail)) {
                                errorText = "Please enter a valid email address."
                            } else {
                                val derivedName = DeviceAccountRecognizer.deriveDisplayNameFromEmail(
                                    email = cleanEmail,
                                    fallback = "$providerName User"
                                )
                                onSelectAccount(derivedName, cleanEmail)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SwissPrimaryBlue)
                    ) {
                        Text("Continue", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
