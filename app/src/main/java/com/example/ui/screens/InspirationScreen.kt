package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.viewmodel.StudioViewModel

data class InspirationPrompt(
    val type: String, // "IMAGE", "VIDEO", "LOGO"
    val title: String,
    val prompt: String,
    val style: String,
    val brandName: String = "",
    val brandSlogan: String = ""
)

@Composable
fun InspirationScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val prompts = listOf(
        InspirationPrompt("IMAGE", "Cyberpunk Samurai", "Cyberpunk Ronin samurai with glowing katana standing on a glass balcony overlooking neon futuristic Tokyo at midnight", "Cyberpunk"),
        InspirationPrompt("IMAGE", "Celestial Galaxy Cat", "Whimsical kitten sitting inside a cosmic crystal globe floating through starry nebula clouds", "3D Render"),
        InspirationPrompt("VIDEO", "Futuristic Drone City", "FPV drone cinematic flyover through a glowing futuristic metropolis with flying vehicle traffic", "Cinematic"),
        InspirationPrompt("VIDEO", "Quantum Portal Loop", "Smooth camera zoom into a mesmerizing iridescent holographic wormhole portal in space", "Sci-Fi"),
        InspirationPrompt("LOGO", "AURA SYNTHETICS", "AURA", "Minimalist geometric emblem for a bio-tech lab", "AURA", "BIO LABS"),
        InspirationPrompt("LOGO", "PULSE GAMING", "PULSE", "Cyberpunk neon esports mascot shield logo", "PULSE", "ESPORTS STUDIO")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hero Surprise Me Header
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Prompt Inspiration Lab",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Explore trending prompts or tap 'Surprise Me' for instant creativity",
                    fontSize = 12.sp,
                    color = StudioCyanAccent
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val randomPrompt = prompts.random()
                        when (randomPrompt.type) {
                            "IMAGE" -> {
                                viewModel.imagePrompt.value = randomPrompt.prompt
                                viewModel.selectedImageStyle.value = randomPrompt.style
                                viewModel.setSelectedTab(0)
                            }
                            "VIDEO" -> {
                                viewModel.videoPrompt.value = randomPrompt.prompt
                                viewModel.selectedVideoStyle.value = randomPrompt.style
                                viewModel.setSelectedTab(1)
                            }
                            "LOGO" -> {
                                viewModel.brandName.value = randomPrompt.brandName
                                viewModel.brandSlogan.value = randomPrompt.brandSlogan
                                viewModel.setSelectedTab(2)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            Brush.horizontalGradient(listOf(StudioIndigoPrimary, StudioRosePink)),
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("surprise_me_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Shuffle, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Surprise Me with Random Prompt", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Curated AI Studio Prompts",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        prompts.forEach { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        when (item.type) {
                            "IMAGE" -> {
                                viewModel.imagePrompt.value = item.prompt
                                viewModel.selectedImageStyle.value = item.style
                                viewModel.setSelectedTab(0)
                            }
                            "VIDEO" -> {
                                viewModel.videoPrompt.value = item.prompt
                                viewModel.selectedVideoStyle.value = item.style
                                viewModel.setSelectedTab(1)
                            }
                            "LOGO" -> {
                                viewModel.brandName.value = item.brandName
                                viewModel.brandSlogan.value = item.brandSlogan
                                viewModel.setSelectedTab(2)
                            }
                        }
                    }
                    .testTag("inspiration_card_${item.title.lowercase().replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val (icon, badgeColor, badgeText) = when (item.type) {
                        "VIDEO" -> Triple(Icons.Default.Movie, StudioIndigoPrimary, "VEO VIDEO")
                        "LOGO" -> Triple(Icons.Default.Brush, StudioRosePink, "VECTOR LOGO")
                        else -> Triple(Icons.Default.Image, StudioCyanAccent, "IMAGE")
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = icon, contentDescription = null, tint = badgeColor)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = badgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }

                        Text(
                            text = item.prompt,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Use Prompt",
                        tint = StudioCyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
