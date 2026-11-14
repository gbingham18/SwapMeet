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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.GeocodingResult
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.ui.previews.previewCoiloverListing
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateListingScreen(
    onBack: () -> Unit,
    onSave: (Listing) -> Unit,
    modifier: Modifier = Modifier,
    existingListing: Listing? = null,
    isSaving: Boolean = false,
    saveFailed: Boolean = false,
    onErrorShown: () -> Unit = {},
) {
    val isEditing = existingListing != null

    var title by rememberSaveable { mutableStateOf(existingListing?.title ?: "") }
    var description by rememberSaveable { mutableStateOf(existingListing?.description ?: "") }
    var condition by rememberSaveable { mutableStateOf(existingListing?.condition ?: Condition.Good) }
    var location by rememberSaveable { mutableStateOf(existingListing?.location ?: "") }
    var lookingForInput by rememberSaveable { mutableStateOf("") }
    var lookingFor by rememberSaveable { mutableStateOf(existingListing?.lookingFor ?: listOf<String>()) }
    var conditionExpanded by remember { mutableStateOf(false) }
    var photoUris by rememberSaveable { mutableStateOf(existingListing?.photoUrls ?: listOf<String>()) }

    val context = LocalContext.current
    val geocodingRepository = remember { GeocodingRepository() }
    var locationResult by remember { mutableStateOf<GeocodingResult?>(null) }
    var isCheckingLocation by remember { mutableStateOf(false) }
    var locationInvalid by remember { mutableStateOf(false) }

    LaunchedEffect(location) {
        locationResult = null
        locationInvalid = false
        if (location.isBlank()) {
            isCheckingLocation = false
        } else {
            isCheckingLocation = true
            // Debounce so we don't geocode on every keystroke
            delay(600)
            val result = geocodingRepository.geocode(context, location)
            locationResult = result
            locationInvalid = result == null
            isCheckingLocation = false
        }
    }

    var videoRejectionMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
        onResult = { uris ->
            val videos = uris.filter { uri ->
                context.contentResolver.getType(uri)?.startsWith("video/") == true
            }
            val tooLong = videos.filter { uri -> StorageRepository.isVideoTooLong(context, uri) }
            val tooLarge = (videos - tooLong).filter { uri ->
                StorageRepository.mediaSizeBytes(context, uri) > StorageRepository.MAX_VIDEO_BYTES
            }
            // Length is the limit users are told about; the size cap only bites
            // on short clips recorded at very high quality (e.g. 4K).
            if (tooLong.isNotEmpty()) {
                videoRejectionMessage =
                    "Videos must be ${StorageRepository.MAX_VIDEO_SECONDS} seconds or shorter."
            } else if (tooLarge.isNotEmpty()) {
                videoRejectionMessage =
                    "That video's quality is too high to upload. Try recording at a lower resolution."
            }
            val accepted = uris - tooLong - tooLarge
            photoUris = (photoUris + accepted.map { it.toString() }).take(5)
        },
    )

    val isValid = title.isNotBlank() && locationResult != null

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(videoRejectionMessage) {
        val rejection = videoRejectionMessage
        if (rejection != null) {
            snackbarHostState.showSnackbar(message = rejection)
            videoRejectionMessage = null
        }
    }

    LaunchedEffect(saveFailed) {
        if (saveFailed) {
            snackbarHostState.showSnackbar(
                message = "Couldn't save your listing. Check your connection and try again.",
            )
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = if (isEditing) "Edit Listing" else "Create Listing") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isSaving, content = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    })
                },
            )
        },
        modifier = modifier,
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Photos (${photoUris.size}/5)",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 8.dp),
                        content = {
                            items(photoUris) { uri ->
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                ) {
                                    AsyncImage(
                                        model = Uri.parse(uri),
                                        contentDescription = "Listing photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                    IconButton(
                                        onClick = { photoUris = photoUris - uri },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(24.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                                CircleShape,
                                            ),
                                        content = {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove photo",
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    )
                                }
                            }
                            if (photoUris.size < 5) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageAndVideo,
                                                    )
                                                )
                                            },
                                        contentAlignment = Alignment.Center,
                                        content = {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                content = {
                                                    Icon(
                                                        imageVector = Icons.Default.AddPhotoAlternate,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(32.dp),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                    Text(
                                                        text = "Add Photos",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(text = "Title") },
                        singleLine = true,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(text = "Description (optional)") },
                        minLines = 3,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ExposedDropdownMenuBox(
                        expanded = conditionExpanded,
                        onExpandedChange = { conditionExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = condition.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(text = "Condition") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = conditionExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = conditionExpanded,
                            onDismissRequest = { conditionExpanded = false },
                        ) {
                            Condition.entries.forEach { entry ->
                                DropdownMenuItem(
                                    text = { Text(text = entry.name) },
                                    onClick = {
                                        condition = entry
                                        conditionExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text(text = "Location") },
                        singleLine = true,
                        enabled = !isSaving,
                        isError = locationInvalid,
                        supportingText = {
                            when {
                                isCheckingLocation -> Text(text = "Checking location…")
                                locationInvalid -> Text(text = "Couldn't find this location. Try an address, city, or state.")
                                locationResult != null -> {
                                    val found = locationResult?.displayName ?: ""
                                    if (found.isNotBlank() && found != location) {
                                        Text(
                                            text = "Found: $found — tap to use",
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable(
                                                enabled = !isSaving,
                                                onClick = { location = found },
                                            ),
                                        )
                                    } else {
                                        Text(text = "Found: $found")
                                    }
                                }
                            }
                        },
                        trailingIcon = {
                            when {
                                isCheckingLocation -> CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                )
                                locationResult != null -> Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Location verified",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = lookingForInput,
                            onValueChange = { lookingForInput = it },
                            label = { Text(text = "Looking for") },
                            singleLine = true,
                            enabled = !isSaving,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (lookingForInput.isNotBlank()) {
                                    lookingFor = lookingFor + lookingForInput.trim()
                                    lookingForInput = ""
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add item",
                            )
                        }
                    }

                    if (lookingFor.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            lookingFor.forEach { item ->
                                InputChip(
                                    selected = false,
                                    onClick = { lookingFor = lookingFor - item },
                                    label = { Text(text = item) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $item",
                                        )
                                    },
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val listing = Listing(
                                id = existingListing?.id ?: UUID.randomUUID().toString(),
                                ownerId = existingListing?.ownerId
                                    ?: com.grantbingham.swapmeet.data.UserSession.currentUserId,
                                ownerName = existingListing?.ownerName
                                    ?: com.grantbingham.swapmeet.data.UserSession.currentUserName,
                                title = title,
                                description = description,
                                photoUrls = photoUris,
                                condition = condition,
                                rating = existingListing?.rating ?: 0f,
                                tradeCount = existingListing?.tradeCount ?: 0,
                                views = existingListing?.views ?: 0,
                                lookingFor = lookingFor,
                                location = location,
                                latitude = locationResult?.latitude,
                                longitude = locationResult?.longitude,
                            )
                            onSave(listing)
                        },
                        enabled = isValid && !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(text = if (isEditing) "Save Changes" else "Create Listing")
                        }
                    }
                }
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateListingScreenPreview() {
    SwapMeetTheme {
        CreateListingScreen(
            onBack = {},
            onSave = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditListingScreenPreview() {
    SwapMeetTheme {
        CreateListingScreen(
            onBack = {},
            onSave = {},
            existingListing = previewCoiloverListing,
        )
    }
}

