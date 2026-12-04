package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.data.AuthState
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.User
import com.grantbingham.swapmeet.ui.previews.previewUser
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onShowTerms: (() -> Unit)? = null,
) {
    val authState by UserSession.authState.collectAsState()
    val user = (authState as? AuthState.SignedIn)?.user ?: return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var profileError by remember { mutableStateOf<String?>(null) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var isChangingPassword by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showPasswordChanged by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                isUploadingPhoto = true
                scope.launch {
                    UserSession.updatePhotoUrl(context, uri)
                    isUploadingPhoto = false
                }
            }
        },
    )

    if (showEditDialog) {
        EditProfileDialog(
            user = user,
            onDismiss = {
                showEditDialog = false
                profileError = null
            },
            onSave = { name, email, phone ->
                scope.launch {
                    isSavingProfile = true
                    profileError = null
                    val result = UserSession.updateProfile(name, email, phone)
                    isSavingProfile = false
                    result.onSuccess {
                        showEditDialog = false
                    }
                    result.onFailure { e ->
                        profileError = e.localizedMessage
                    }
                }
            },
            error = profileError,
            isSaving = isSavingProfile,
        )
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = {
                showChangePasswordDialog = false
                passwordError = null
            },
            onChangePassword = { currentPassword, newPassword ->
                scope.launch {
                    isChangingPassword = true
                    passwordError = null
                    val result = UserSession.changePassword(currentPassword, newPassword)
                    isChangingPassword = false
                    result.onSuccess {
                        showChangePasswordDialog = false
                        showPasswordChanged = true
                    }
                    result.onFailure { e ->
                        passwordError = e.localizedMessage ?: "Could not change password"
                    }
                }
            },
            error = passwordError,
            isChanging = isChangingPassword,
        )
    }

    if (showPasswordChanged) {
        AlertDialog(
            onDismissRequest = { showPasswordChanged = false },
            title = { Text(text = "Password Updated") },
            text = { Text(text = "Your password has been changed.") },
            confirmButton = {
                TextButton(onClick = { showPasswordChanged = false }) {
                    Text(text = "OK")
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            contentAlignment = Alignment.BottomEnd,
        ) {
            if (user.photoUrl != null) {
                AsyncImage(
                    model = user.photoUrl,
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isUploadingPhoto) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(96.dp)
                        .clickable(enabled = !isUploadingPhoto) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (isUploadingPhoto) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change photo",
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .padding(4.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(modifier = Modifier.height(4.dp))

        RatingBar(rating = user.rating, totalRatings = user.totalRatings)

        Spacer(modifier = Modifier.height(24.dp))

        ContactCard(user = user)

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showEditDialog = true },
            modifier = Modifier.fillMaxWidth(),
            content = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Edit Profile")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { showChangePasswordDialog = true },
            modifier = Modifier.fillMaxWidth(),
            content = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "Change Password")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { UserSession.signOut() },
            modifier = Modifier.fillMaxWidth(),
            content = { Text(text = "Sign Out") },
        )

        if (onShowTerms != null) {
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onShowTerms,
                content = { Text(text = "Terms & Conditions") },
            )
        }
    }
}

@Composable
internal fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String) -> Unit,
    error: String? = null,
    isChanging: Boolean = false,
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val isValid = currentPassword.isNotBlank() &&
        newPassword.length >= 6 &&
        confirmPassword == newPassword

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Change Password") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text(text = "Current password") },
                    singleLine = true,
                    enabled = !isChanging,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text(text = "New password") },
                    singleLine = true,
                    enabled = !isChanging,
                    visualTransformation = PasswordVisualTransformation(),
                    supportingText = { Text(text = "At least 6 characters") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text(text = "Confirm new password") },
                    singleLine = true,
                    enabled = !isChanging,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = confirmPassword.isNotEmpty() && confirmPassword != newPassword,
                    supportingText = if (confirmPassword.isNotEmpty() && confirmPassword != newPassword) {
                        { Text(text = "Passwords don't match") }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onChangePassword(currentPassword, newPassword) },
                enabled = isValid && !isChanging,
            ) {
                Text(text = if (isChanging) "Changing..." else "Change")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isChanging,
            ) {
                Text(text = "Cancel")
            }
        },
    )
}

@Composable
internal fun EditProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, phone: String) -> Unit,
    error: String? = null,
    isSaving: Boolean = false,
) {
    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }

    val isValid = name.isNotBlank() && email.contains("@")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Profile") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = "Name") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(text = "Email") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(text = "Phone") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, email, phone) },
                enabled = isValid && !isSaving,
            ) {
                Text(text = if (isSaving) "Saving..." else "Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
            ) {
                Text(text = "Cancel")
            }
        },
    )
}

@Composable
fun RatingBar(rating: Float, totalRatings: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (i in 1..5) {
            val icon = when {
                i <= rating.toInt() -> Icons.Default.Star
                i - 0.5f <= rating -> Icons.Default.StarHalf
                else -> Icons.Default.StarBorder
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = "($totalRatings)",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
fun RatingDialog(
    otherUserName: String,
    onRate: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedRating by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Rate $otherUserName") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "How was your trading experience?")
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (i in 1..5) {
                        IconButton(
                            onClick = { selectedRating = i },
                            content = {
                                Icon(
                                    imageVector = if (i <= selectedRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$i stars",
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onRate(selectedRating.toFloat()) },
                enabled = selectedRating > 0,
            ) {
                Text(text = "Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Skip")
            }
        },
    )
}

@Composable
fun ContactCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Contact",
                style = MaterialTheme.typography.titleMedium,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = user.email)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = user.phone)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    SwapMeetTheme {
        ProfileScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileDialogPreview() {
    SwapMeetTheme {
        EditProfileDialog(
            user = previewUser,
            onDismiss = {},
            onSave = { _, _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChangePasswordDialogPreview() {
    SwapMeetTheme {
        ChangePasswordDialog(
            onDismiss = {},
            onChangePassword = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ContactCardPreview() {
    SwapMeetTheme {
        ContactCard(user = previewUser)
    }
}

@Preview(showBackground = true)
@Composable
fun RatingBarPreview() {
    SwapMeetTheme {
        RatingBar(rating = 4.5f, totalRatings = 12)
    }
}

@Preview(showBackground = true)
@Composable
fun RatingDialogPreview() {
    SwapMeetTheme {
        RatingDialog(
            otherUserName = "Alex Rivera",
            onRate = {},
            onDismiss = {},
        )
    }
}

