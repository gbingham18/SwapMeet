package com.example.swapmeet.ui.screens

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.swapmeet.model.Category
import com.example.swapmeet.model.Condition
import com.example.swapmeet.model.Listing
import com.example.swapmeet.ui.theme.SwapMeetTheme
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateListingScreen(
    onBack: () -> Unit,
    onSave: (Listing) -> Unit,
    modifier: Modifier = Modifier,
    existingListing: Listing? = null,
) {
    val isEditing = existingListing != null

    var title by rememberSaveable { mutableStateOf(existingListing?.title ?: "") }
    var description by rememberSaveable { mutableStateOf(existingListing?.description ?: "") }
    var condition by rememberSaveable { mutableStateOf(existingListing?.condition ?: Condition.Good) }
    var category by rememberSaveable { mutableStateOf(existingListing?.category ?: Category.Other) }
    var location by rememberSaveable { mutableStateOf(existingListing?.location ?: "") }
    var lookingForInput by rememberSaveable { mutableStateOf("") }
    var lookingFor by rememberSaveable { mutableStateOf(existingListing?.lookingFor ?: listOf<String>()) }
    var conditionExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var photoUri by rememberSaveable { mutableStateOf(existingListing?.photoUrls?.firstOrNull()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { photoUri = it.toString() } },
    )

    val isValid = title.isNotBlank() && description.isNotBlank() && location.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = if (isEditing) "Edit Listing" else "Create Listing") },
                navigationIcon = {
                    IconButton(onClick = onBack, content = {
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                )
                            )
                        },
                    contentAlignment = Alignment.Center,
                    content = {
                        if (photoUri != null) {
                            AsyncImage(
                                model = Uri.parse(photoUri),
                                contentDescription = "Listing photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                content = {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Add Photo",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            )
                        }
                    }
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text = "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(text = "Description") },
                    minLines = 3,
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

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it },
                ) {
                    OutlinedTextField(
                        value = category.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(text = "Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        Category.entries.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text(text = entry.name) },
                                onClick = {
                                    category = entry
                                    categoryExpanded = false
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
                                ?: com.example.swapmeet.data.UserSession.currentUserId,
                            ownerName = existingListing?.ownerName
                                ?: com.example.swapmeet.data.UserSession.currentUserName,
                            title = title,
                            description = description,
                            photoUrls = listOfNotNull(photoUri),
                            condition = condition,
                            category = category,
                            rating = existingListing?.rating ?: 0f,
                            tradeCount = existingListing?.tradeCount ?: 0,
                            views = existingListing?.views ?: 0,
                            lookingFor = lookingFor,
                            location = location,
                        )
                        onSave(listing)
                    },
                    enabled = isValid,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = if (isEditing) "Save Changes" else "Create Listing")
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
            existingListing = Listing(
                id = "1",
                ownerId = "user1",
                ownerName = "Grant Bingham",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them. Includes camber plates.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit"),
                location = "Austin, TX",
            ),
        )
    }
}
