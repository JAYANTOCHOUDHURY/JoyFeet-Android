package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.UserRepository
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGNUP,
    LOGIN,
    FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    userRepository: UserRepository,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Signup / Forgot Password OTP State
    var otpSent by remember { mutableStateOf(false) }
    var otpVerified by remember { mutableStateOf(false) }
    var enteredOtp by remember { mutableStateOf("") }
    var resendCountdown by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successBannerMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Countdown effect
    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown--
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Logo & Brand Header
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(SlateSurfaceElevated, CircleShape)
                .border(2.5.dp, MintPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsWalk,
                contentDescription = "JoyFeet Logo",
                tint = MintPrimary,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "JoyFeet",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Step Joyfully • Move Confidently • Nourish Naturally",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Success message banner if any
        AnimatedVisibility(visible = successBannerMessage != null) {
            successBannerMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MintPrimary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MintPrimary),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = MintPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = it, color = MintPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Error message banner if any
        AnimatedVisibility(visible = errorMessage != null) {
            errorMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CoralAccent.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CoralAccent),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text(text = it, color = CoralAccent, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // Mode Navigation Bar (Sign Up vs Log In)
        if (authMode != AuthMode.FORGOT_PASSWORD) {
            Row(
                modifier = Modifier
                    .background(SlateSurfaceElevated, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (authMode == AuthMode.LOGIN) MintPrimary else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            authMode = AuthMode.LOGIN
                            errorMessage = null
                            successBannerMessage = null
                        }
                        .padding(vertical = 10.dp)
                        .testTag("tab_login"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log In",
                        color = if (authMode == AuthMode.LOGIN) SlateBg else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (authMode == AuthMode.SIGNUP) MintPrimary else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            authMode = AuthMode.SIGNUP
                            errorMessage = null
                            successBannerMessage = null
                            otpSent = false
                            otpVerified = false
                        }
                        .padding(vertical = 10.dp)
                        .testTag("tab_signup"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign Up",
                        color = if (authMode == AuthMode.SIGNUP) SlateBg else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        when (authMode) {
            AuthMode.LOGIN -> {
                // === LOGIN FORM ===
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = TextSecondary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = MintPrimary,
                        unfocusedContainerColor = SlateSurface,
                        focusedContainerColor = SlateSurface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = TextSecondary) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility",
                                tint = TextSecondary
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = MintPrimary,
                        unfocusedContainerColor = SlateSurface,
                        focusedContainerColor = SlateSurface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                )

                // Forgot Password link
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Forgot Password?",
                        color = MintPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable {
                                authMode = AuthMode.FORGOT_PASSWORD
                                errorMessage = null
                                successBannerMessage = null
                                otpSent = false
                                otpVerified = false
                            }
                            .testTag("forgot_password_link")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Please enter your registered email and password."
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            val success = userRepository.login(email, password)
                            isLoading = false
                            if (success) {
                                onAuthSuccess()
                            } else {
                                errorMessage = "Account not found or password incorrect. Please sign up or reset your password."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_btn"),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Log In to JoyFeet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AuthMode.SIGNUP -> {
                // === SIGN UP WITH SERVER-DELIVERED EMAIL OTP ===
                if (!otpSent) {
                    Text(
                        text = "Enter your email to receive a secure 6-digit verification code.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = TextSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("signup_email_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (!email.contains("@") || !email.contains(".")) {
                                errorMessage = "Please enter a valid email address."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    userRepository.requestOtp(email)
                                    otpSent = true
                                    enteredOtp = ""
                                    resendCountdown = 45
                                    errorMessage = null
                                    successBannerMessage = "Verification email sent to $email. Check your inbox and spam folder."
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "We couldn't send the verification email. Please try again."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_otp_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Send Verification Code to Email", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                } else if (!otpVerified) {
                    // Enter 6-digit Code sent to Email
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurfaceElevated),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MintPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MailOutline, contentDescription = "Email sent", tint = MintPrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Verification Code Sent", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("We sent a 6-digit code to $email", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // Quick button to open email app
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_MAIN).apply {
                                            addCategory(Intent.CATEGORY_APP_EMAIL)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://mail.google.com"))
                                        context.startActivity(webIntent)
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Email, contentDescription = "Mail", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Email Inbox", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = enteredOtp,
                        onValueChange = {
                            if (it.length <= 6) {
                                enteredOtp = it
                                errorMessage = null
                            }
                        },
                        label = { Text("Enter 6-Digit Code") },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = "Code", tint = TextSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("otp_code_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (enteredOtp.length != 6) {
                                errorMessage = "Please enter the complete 6-digit code."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val valid = userRepository.verifySignupOtp(email, enteredOtp)
                                    if (valid) {
                                        otpVerified = true
                                        errorMessage = null
                                        successBannerMessage = "Email verified! Now create your account password."
                                    } else {
                                        errorMessage = "Invalid or expired code. Please check your inbox or request a new code."
                                    }
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Unable to verify this code. Please try again."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("verify_otp_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Verify Code & Proceed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                isLoading = true
                                scope.launch {
                                    try {
                                        userRepository.requestOtp(email)
                                        enteredOtp = ""
                                        resendCountdown = 45
                                        errorMessage = null
                                        successBannerMessage = "A new verification email was sent to $email. Check your inbox and spam folder."
                                    } catch (error: Exception) {
                                        errorMessage = error.message ?: "Unable to resend the verification email."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            enabled = resendCountdown == 0 && !isLoading
                        ) {
                            Text(
                                text = if (resendCountdown > 0) "Resend in ${resendCountdown}s" else "Resend Code",
                                color = if (resendCountdown > 0) TextMuted else MintPrimary
                            )
                        }
                    }

                } else {
                    // Password Creation
                    Text(
                        text = "Create a secure password for your JoyFeet account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Password (min 8 characters)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = TextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = TextSecondary
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("create_password_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMessage = null },
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm", tint = TextSecondary) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("confirm_password_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (password.length < 8) {
                                errorMessage = "Password must be at least 8 characters."
                                return@Button
                            }
                            if (password != confirmPassword) {
                                errorMessage = "Passwords do not match."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    userRepository.createAccount(email, password)
                                    errorMessage = null
                                    onAuthSuccess()
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Unable to create your account. Please try again."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finalize_signup_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Create Account & Start JoyFeet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AuthMode.FORGOT_PASSWORD -> {
                // === FORGOT PASSWORD FLOW ===
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            authMode = AuthMode.LOGIN
                            errorMessage = null
                            successBannerMessage = null
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to login", tint = TextPrimary)
                    }
                    Text(
                        text = "Reset Password",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!otpSent) {
                    Text(
                        text = "Enter your registered email address. We will send a 6-digit recovery code.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("Registered Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = TextSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("reset_email_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (email.isBlank()) {
                                errorMessage = "Please enter your registered email."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    userRepository.requestPasswordReset(email)
                                    otpSent = true
                                    enteredOtp = ""
                                    resendCountdown = 45
                                    errorMessage = null
                                    successBannerMessage = "If an account exists for $email, a password reset email has been sent. Check your inbox and spam folder."
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Unable to request a password reset. Please try again."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_reset_code_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Send Password Reset Code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                } else if (!otpVerified) {
                    Text(
                        text = "Enter the 6-digit code dispatched to $email.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = enteredOtp,
                        onValueChange = { if (it.length <= 6) { enteredOtp = it; errorMessage = null } },
                        label = { Text("6-Digit Recovery Code") },
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = "Code", tint = TextSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("reset_otp_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (enteredOtp.length != 6) {
                                errorMessage = "Please enter the complete 6-digit code."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val valid = userRepository.verifyPasswordResetOtp(email, enteredOtp)
                                    if (valid) {
                                        otpVerified = true
                                        errorMessage = null
                                        successBannerMessage = "Code verified! Enter your new password."
                                    } else {
                                        errorMessage = "Invalid or expired recovery code."
                                    }
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Unable to verify this recovery code."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("verify_reset_code_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Verify Code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                } else {
                    // Set New Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("New Password (min 8 characters)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = TextSecondary) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("new_password_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMessage = null },
                        label = { Text("Confirm New Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm", tint = TextSecondary) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = MintPrimary,
                            unfocusedContainerColor = SlateSurface,
                            focusedContainerColor = SlateSurface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("confirm_new_password_input")
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (password.length < 8) {
                                errorMessage = "Password must be at least 8 characters."
                                return@Button
                            }
                            if (password != confirmPassword) {
                                errorMessage = "Passwords do not match."
                                return@Button
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val reset = userRepository.resetPassword(email, password)
                                    if (reset) {
                                        authMode = AuthMode.LOGIN
                                        otpSent = false
                                        otpVerified = false
                                        enteredOtp = ""
                                        password = ""
                                        confirmPassword = ""
                                        errorMessage = null
                                        successBannerMessage = "Password reset successfully! Please log in."
                                    } else {
                                        errorMessage = "Please verify the recovery code again before resetting your password."
                                    }
                                } catch (error: Exception) {
                                    errorMessage = error.message ?: "Unable to reset your password. Please try again."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_new_password_btn"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = SlateBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Save New Password & Log In", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
