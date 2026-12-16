
package com.lifequest.android.presentation.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    when (val current = state) {
        AuthUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        AuthUiState.LoggedOut -> {
            LoginRegisterContent(
                onLogin = viewModel::login,
                onRegister = viewModel::register
            )
        }

        is AuthUiState.LoggedIn -> {
            ProfileContent(
                name = current.profile.name,
                email = current.profile.email,
                bio = current.profile.bio.orEmpty(),
                onUpdate = viewModel::updateProfile,
                onLogout = viewModel::logout
            )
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

    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.primary.copy(alpha = 0.10f),
                        colors.background,
                        colors.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Brand

            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(20.dp),
                color = colors.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "LQ",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "LIFEQUEST",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.dp.value.let { it }.let {
                    androidx.compose.ui.unit.TextUnit(it, androidx.compose.ui.unit.TextUnitType.Sp)
                }
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Build a better version\nof yourself.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = colors.onBackground
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Set meaningful goals. Stay consistent.\nMake progress every single day.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
            )

            Spacer(Modifier.height(32.dp))

            // Authentication Card

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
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
                                    "Create your account"
                                } else {
                                    "Welcome back"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = if (register) {
                                    "Start your personal growth journey."
                                } else {
                                    "Sign in to continue your journey."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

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
                        placeholder = {
                            Text("Enter your password")
                        },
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
                                    if (passwordVisible) "Hide" else "Show"
                                )
                            }
                        }
                    )

                    if (validationError != null) {
                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = validationError.orEmpty(),
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val cleanEmail = email.trim()

                            when {
                                isRegister && name.isBlank() -> {
                                    validationError = "Please enter your name."
                                }

                                cleanEmail.isBlank() ||
                                        !android.util.Patterns.EMAIL_ADDRESS
                                            .matcher(cleanEmail).matches() -> {
                                    validationError = "Enter a valid email address."
                                }

                                password.isBlank() -> {
                                    validationError = "Please enter your password."
                                }

                                isRegister && password.length < 8 -> {
                                    validationError = "Password must contain at least 8 characters."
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isRegister) {
                                "Create account"
                            } else {
                                "Sign in"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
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
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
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
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "YOUR GOALS. YOUR JOURNEY. YOUR PROGRESS.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                letterSpacing = androidx.compose.ui.unit.TextUnit(
                    1f,
                    androidx.compose.ui.unit.TextUnitType.Sp
                )
            )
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
        )
    )
}

@Composable
private fun ProfileContent(
    name: String,
    email: String,
    bio: String,
    onUpdate: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var editedName by remember(name) {
        mutableStateOf(name)
    }

    var editedBio by remember(bio) {
        mutableStateOf(bio)
    }

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Your profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Manage your personal information.",
            color = colors.onSurfaceVariant
        )

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = colors.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = name.firstOrNull()
                                ?.uppercase() ?: "U",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Email address",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = editedBio,
                    onValueChange = { editedBio = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("About me") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        onUpdate(editedName.trim(), editedBio.trim())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save changes")
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Sign out")
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Something went wrong",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = message,
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Try again")
                }
            }
        }
    }
}
