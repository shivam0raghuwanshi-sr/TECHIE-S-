package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CreationEntity
import com.example.ui.components.CreationCard
import com.example.ui.components.StyleChipGroup
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.viewmodel.StudioViewModel

@Composable
fun GalleryScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val allCreations by viewModel.allCreations.collectAsState()
    val favoriteCreations by viewModel.favoriteCreations.collectAsState()

    var filterType by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filterOptions = listOf("All", "Images", "Videos", "Logos", "Favorites")

    val displayedCreations = remember(allCreations, favoriteCreations, filterType, searchQuery) {
        val baseList = when (filterType.uppercase()) {
            "IMAGES" -> allCreations.filter { it.type.uppercase() == "IMAGE" }
            "VIDEOS" -> allCreations.filter { it.type.uppercase() == "VIDEO" }
            "LOGOS" -> allCreations.filter { it.type.uppercase() == "LOGO" }
            "FAVORITES" -> favoriteCreations
            else -> allCreations
        }

        if (searchQuery.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.prompt.contains(searchQuery, ignoreCase = true) ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.style.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search creations by prompt or style...", color = Color.Gray) },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StudioIndigoPrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = StudioSurfaceVariant,
                unfocusedContainerColor = StudioSurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("gallery_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Chips
        StyleChipGroup(
            title = "Creation Library Filter",
            options = filterOptions,
            selectedOption = filterType,
            onOptionSelected = { filterType = it },
            testTagPrefix = "gallery_filter_"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Content
        if (displayedCreations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderSpecial,
                        contentDescription = "Empty Library",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "No creations found",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Generate your first AI image, video, or brand logo!",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedCreations, key = { it.id }) { creation ->
                    CreationCard(
                        creation = creation,
                        onClick = {
                            viewModel.selectedCreationDetail.value = creation
                        },
                        onToggleFavorite = {
                            viewModel.toggleFavorite(creation)
                        },
                        onDelete = {
                            viewModel.deleteCreation(creation.id)
                        },
                        onRemix = {
                            viewModel.remixPrompt(creation)
                        }
                    )
                }
            }
        }
    }
}
