package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.PromptInputField
import com.example.ui.components.StyleChipGroup
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.viewmodel.StudioViewModel

import androidx.compose.ui.platform.LocalContext
import com.example.util.DownloadUtil

@Composable
fun ImageStudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prompt by viewModel.imagePrompt.collectAsState()
    val selectedStyle by viewModel.selectedImageStyle.collectAsState()
    val selectedRatio by viewModel.selectedImageRatio.collectAsState()
    val isHighQuality by viewModel.isImageHighQuality.collectAsState()
    val isGenerating by viewModel.isImageGenerating.collectAsState()
    val progress by viewModel.imageGenerationProgress.collectAsState()
    val lastGeneratedImage by viewModel.lastGeneratedImage.collectAsState()

    val styles = listOf("Cyberpunk", "Photorealistic", "Anime", "3D Render", "Oil Painting", "Cinematic", "Synthwave", "Surrealism")
    val ratios = listOf("1:1", "16:9", "9:16", "4:3", "3:4")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hero Header Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1784723895426),
                    contentDescription = "Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(
                            text = "AI Image Neural Studio",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Generate hyper-realistic art & photos with Gemini",
                            fontSize = 12.sp,
                            color = StudioCyanAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Prompt Input
        PromptInputField(
            prompt = prompt,
            onPromptChange = { viewModel.imagePrompt.value = it },
            onEnhancePrompt = { viewModel.enhanceImagePrompt() },
            placeholderText = "Describe the image you want to generate (e.g. A futuristic neon cafe in Tokyo at rainy dusk)..."
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Style Selector
        StyleChipGroup(
            title = "Aesthetic Style Preset",
            options = styles,
            selectedOption = selectedStyle,
            onOptionSelected = { viewModel.selectedImageStyle.value = it },
            testTagPrefix = "image_style_"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Aspect Ratio Selector
        StyleChipGroup(
            title = "Aspect Ratio Format",
            options = ratios,
            selectedOption = selectedRatio,
            onOptionSelected = { viewModel.selectedImageRatio.value = it },
            testTagPrefix = "image_ratio_"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quality Switch Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "2K Ultra HD Neural Resolution",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Enables sub-pixel latent detail enhancement",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Switch(
                checked = isHighQuality,
                onCheckedChange = { viewModel.isImageHighQuality.value = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = StudioIndigoPrimary
                ),
                modifier = Modifier.testTag("high_quality_switch")
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Generate Action Button
        Button(
            onClick = { viewModel.generateImage() },
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    Brush.horizontalGradient(listOf(StudioIndigoPrimary, StudioRosePink)),
                    RoundedCornerShape(16.dp)
                )
                .testTag("generate_image_button")
        ) {
            if (isGenerating) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Synthesizing Image...", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate AI Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Progress bar during generation
        if (isGenerating) {
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = StudioCyanAccent,
                trackColor = StudioSurfaceVariant,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Last Generated Image Result Preview
        lastGeneratedImage?.let { creation ->
            Text(
                text = "Generated Creation",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = creation.imageUrl,
                            contentDescription = creation.prompt,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = creation.prompt,
                            fontSize = 13.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = creation.subtitle,
                            fontSize = 11.sp,
                            color = StudioCyanAccent,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(creation) },
                                    modifier = Modifier.testTag("result_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (creation.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (creation.isFavorite) StudioRosePink else Color.Gray
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        DownloadUtil.downloadAndSave(
                                            context = context,
                                            urlOrData = creation.imageUrl,
                                            type = "IMAGE",
                                            title = creation.prompt
                                        )
                                    },
                                    modifier = Modifier.testTag("download_image_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download Image",
                                        tint = StudioCyanAccent
                                    )
                                }
                            }

                            Text(
                                text = "Saved to Library",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioIndigoPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StudioIndigoPrimary.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
