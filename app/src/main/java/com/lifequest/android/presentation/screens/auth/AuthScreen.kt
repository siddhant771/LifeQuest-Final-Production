
package com.lifequest.android.presentation.screens.auth

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel

private val NavyBackground = Color(0xFF071426)
private val NavyCard = Color(0xFF10233D)
private val BluePrimary = Color(0xFF398BFF)
private val BlueLight = Color(0xFF72B5FF)
private val TextWhite = Color(0xFFF4F7FF)
private val TextMuted = Color(0xFF9AADC6)
private val InputBackground = Color(0xFF172D49)

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Hide Android navigation bar on the authentication screen.
    val view = LocalView.current
    val activity = view.context as? Activity

    DisposableEffect(activity) {
        val controller = activity?.let {
            WindowInsetsControllerCompat(it.window, view)
        }

        controller?.hide(WindowInsetsCompat.Type.navigationBars())
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            controller?.show(WindowInsetsCompat.Type.navigationBars())
        }
    }

    LaunchedEffect(state) {
        if (state is AuthUiState.LoggedIn) {
            onAuthenticated()
        }
    }

    when (val current = state) {
        AuthUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NavyBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BluePrimary)
            }
        }

        AuthUiState.LoggedOut -> {
            LoginRegisterContent(
                onLogin = viewModel::login,
                onRegister = viewModel::register
            )
        }

        is AuthUiState.LoggedIn -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NavyBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BluePrimary)
            }
        }

        is AuthUiState.Error -> {
            ErrorContent(
                message = current.message,
                onBack = viewModel::checkSession
            )
        }
    }
}

@Composable
private fun LoginRegisterContent(
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF102C50),
                        NavyBackground,
                        Color(0xFF050E1B)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                horizontal = 24.dp,
                vertical = 32.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // One scrollable item containing the complete auth UI.
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // App logo
                    Surface(
                        modifier = Modifier.size(68.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = BluePrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "LQ",
                                color = Color.White,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "LIFEQUEST",
                        color = BlueLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "Become better.\nEvery single day.",
                        color = TextWhite,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 36.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Set goals. Complete missions.\nBuild the life you want.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        lineHeight = 23.sp
                    )

                    Spacer(Modifier.height(34.dp))

                    // Authentication card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = NavyCard
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 8.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp)
                        ) {

                            AnimatedContent(
                                targetState = isRegister,
                                label = "auth_title"
                            ) { register ->
                                Column {
                                    Text(
                                        text = if (register) {
                                            "Create account"
                                        } else {
                                            "Welcome back"
                                        },
                                        color = TextWhite,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.height(7.dp))

                                    Text(
                                        text = if (register) {
                                            "Start your personal growth journey."
                                        } else {
                                            "Sign in and continue your progress."
                                        },
                                        color = TextMuted,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Spacer(Modifier.height(26.dp))

                            if (isRegister) {
                                AuthTextField(
                                    value = name,
                                    onValueChange = {
                                        name = it
                                        validationError = null
                                    },
                                    label = "Full name",
                                    placeholder = "Enter your name",
                                    keyboardType = KeyboardType.Text
                                )

                                Spacer(Modifier.height(16.dp))
                            }

                            AuthTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    validationError = null
                                },
                                label = "Email address",
                                placeholder = "you@example.com",
                                keyboardType = KeyboardType.Email
                            )

                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    validationError = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Password") },
                                placeholder = { Text("Enter your password") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password
                                ),
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailingIcon = {
                                    TextButton(
                                        onClick = {
                                            passwordVisible = !passwordVisible
                                        }
                                    ) {
                                        Text(
                                            text = if (passwordVisible) "Hide" else "Show",
                                            color = BlueLight
                                        )
                                    }
                                },
                                colors = authTextFieldColors()
                            )

                            if (validationError != null) {
                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = validationError.orEmpty(),
                                    color = Color(0xFFFF7777),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Spacer(Modifier.height(25.dp))

                            Button(
                                onClick = {
                                    val cleanEmail = email.trim()

                                    when {
                                        isRegister && name.isBlank() -> {
                                            validationError =
                                                "Please enter your name."
                                        }

                                        cleanEmail.isBlank() ||
                                                !android.util.Patterns.EMAIL_ADDRESS
                                                    .matcher(cleanEmail).matches() -> {
                                            validationError =
                                                "Enter a valid email address."
                                        }

                                        password.isBlank() -> {
                                            validationError =
                                                "Please enter your password."
                                        }

                                        isRegister && password.length < 8 -> {
                                            validationError =
                                                "Password must contain at least 8 characters."
                                        }

                                        else -> {
                                            validationError = null

                                            if (isRegister) {
                                                onRegister(
                                                    name.trim(),
                                                    cleanEmail,
                                                    password
                                                )
                                            } else {
                                                onLogin(cleanEmail, password)
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BluePrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = if (isRegister) {
                                        "Create account"
                                    } else {
                                        "Sign in"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isRegister) {
                                        "Already have an account?"
                                    } else {
                                        "New to LifeQuest?"
                                    },
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                TextButton(
                                    onClick = {
                                        isRegister = !isRegister
                                        validationError = null
                                    }
                                ) {
                                    Text(
                                        text = if (isRegister) {
                                            "Sign in"
                                        } else {
                                            "Create account"
                                        },
                                        color = BlueLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    Text(
                        text = "YOUR GOALS. YOUR JOURNEY. YOUR PROGRESS.",
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        colors = authTextFieldColors()
    )
}

@Composable
private fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedBorderColor = BluePrimary,
    unfocusedBorderColor = Color(0xFF38516F),
    focusedLabelColor = BlueLight,
    unfocusedLabelColor = TextMuted,
    focusedPlaceholderColor = TextMuted,
    unfocusedPlaceholderColor = TextMuted,
    cursorColor = BluePrimary,
    focusedContainerColor = InputBackground,
    unfocusedContainerColor = InputBackground
)

@Composable
private fun ErrorContent(
    message: String,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = NavyCard
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Something went wrong",
                    color = TextWhite,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = message,
                    textAlign = TextAlign.Center,
                    color = TextMuted
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BluePrimary
                    )
                ) {
                    Text("Try again")
                }
            }
        }
    }
}
