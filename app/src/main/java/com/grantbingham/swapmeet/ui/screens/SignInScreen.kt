package com.grantbingham.swapmeet.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(modifier: Modifier = Modifier) {
    var isSignUp by rememberSaveable { mutableStateOf(true) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotPassword by remember { mutableStateOf(false) }
    var resetEmail by rememberSaveable { mutableStateOf("") }
    var resetMessage by remember { mutableStateOf<String?>(null) }
    var isResetting by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val isValid = if (isSignUp) {
        name.isNotBlank() && email.contains("@") && password.length >= 6
    } else {
        email.contains("@") && password.length >= 6
    }

    if (showForgotPassword) {
        AlertDialog(
            onDismissRequest = {
                showForgotPassword = false
                resetMessage = null
            },
            title = { Text(text = "Reset Password") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(text = "Enter your email address and we'll send you a reset link.")
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = {
                            resetEmail = it
                            // Editing the address invalidates the last result;
                            // drop the stale message so a fresh send is obvious.
                            resetMessage = null
                        },
                        label = { Text(text = "Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (resetMessage != null) {
                        Text(
                            text = resetMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (resetMessage?.startsWith("Check") == true) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isResetting = true
                            val result = UserSession.sendPasswordResetEmail(resetEmail)
                            isResetting = false
                            result.onSuccess {
                                resetMessage = "Check your email for a reset link."
                            }
                            result.onFailure { e ->
                                resetMessage = e.localizedMessage
                            }
                        }
                    },
                    enabled = resetEmail.contains("@") && !isResetting,
                ) {
                    Text(text = if (isResetting) "Sending..." else "Send Reset Link")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showForgotPassword = false
                    resetMessage = null
                }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(96.dp))

        Text(
            text = "SwapMeet",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(56.dp))

        if (isSignUp) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = "Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(text = "Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(text = "Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }, content = {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    )
                })
            },
            supportingText = if (isSignUp) {
                { Text(text = "At least 6 characters") }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (isSignUp) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(text = "Phone (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (!isSignUp) {
            TextButton(
                onClick = {
                    // Prefill from the sign-in field but never wipe an address
                    // the user already typed into the reset dialog.
                    if (resetEmail.isBlank()) {
                        resetEmail = email
                    }
                    resetMessage = null
                    showForgotPassword = true
                },
                modifier = Modifier.align(Alignment.End),
                content = {
                    Text(text = "Forgot password?")
                },
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    val result = if (isSignUp) {
                        UserSession.signUp(name, email, phone, password)
                    } else {
                        UserSession.signIn(email, password)
                    }
                    isLoading = false
                    result.onFailure { errorMessage = it.localizedMessage }
                }
            },
            enabled = isValid && !isLoading,
            modifier = Modifier.fillMaxWidth(),
            content = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(text = if (isSignUp) "Create Account" else "Sign In")
                }
            },
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = {
                isSignUp = !isSignUp
                errorMessage = null
            },
            content = {
                Text(
                    text = if (isSignUp) "Already have an account? Sign In" else "Need an account? Sign Up",
                )
            },
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignInScreenPreview() {
    SwapMeetTheme {
        SignInScreen()
    }
}

