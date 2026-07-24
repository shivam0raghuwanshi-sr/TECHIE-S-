package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.DownloadUtil
import androidx.compose.ui.unit.sp
import com.example.ui.components.PromptInputField
import com.example.ui.components.StyleChipGroup
import com.example.ui.components.VideoPlayerView
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.viewmodel.StudioViewModel

@Composable
fun VideoStudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prompt by viewModel.videoPrompt.collectAsState()
    val selectedStyle by viewModel.selectedVideoStyle.collectAsState()
    val selectedRatio by viewModel.selectedVideoRatio.collectAsState()
    val selectedResolution by viewModel.selectedVideoResolution.collectAsState()
    val selectedMotionStyle by viewModel.selectedMotionStyle.collectAsState()
    val isGenerating by viewModel.isVideoGenerating.collectAsState()
    val stageText by viewModel.videoGenerationStage.collectAsState()
    val progress by viewModel.videoGenerationProgress.collectAsState()
    val lastGeneratedVideo by viewModel.lastGeneratedVideo.collectAsState()

    val styles = listOf("Cinematic", "Photorealistic", "Anime", "Sci-Fi", "Drone Footage")
    val ratios = listOf("16:9", "9:16", "1:1")
    val resolutions = listOf("1080p", "720p")
    val motionStyles = listOf("Drone Flyover", "Cinematic Pan", "Orbiting Shot", "Zoom In", "Slow Motion")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Veo Model Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioIndigoPrimary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Veo 3.1 Neural Video Generator",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "High-definition video synthesis from text prompts",
                        fontSize = 12.sp,
                        color = StudioCyanAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Prompt Input Field
        PromptInputField(
            prompt = prompt,
            onPromptChange = { viewModel.videoPrompt.value = it },
            onEnhancePrompt = { viewModel.enhanceVideoPrompt() },
            placeholderText = "Describe video scene & movement (e.g. Cinematic camera pan across an alien forest with glowing flora)..."
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Motion Style Preset
        StyleChipGroup(
            title = "Camera Motion Preset",
            options = motionStyles,
            selectedOption = selectedMotionStyle,
            onOptionSelected = { viewModel.selectedMotionStyle.value = it },
            testTagPrefix = "motion_style_"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Video Style Preset
        StyleChipGroup(
            title = "Visual Aesthetic",
            options = styles,
            selectedOption = selectedStyle,
            onOptionSelected = { viewModel.selectedVideoStyle.value = it },
            testTagPrefix = "video_style_"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Aspect Ratio
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StyleChipGroup(
                    title = "Aspect Ratio",
                    options = ratios,
                    selectedOption = selectedRatio,
                    onOptionSelected = { viewModel.selectedVideoRatio.value = it },
                    testTagPrefix = "video_ratio_"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                StyleChipGroup(
                    title = "Output Resolution",
                    options = resolutions,
                    selectedOption = selectedResolution,
                    onOptionSelected = { viewModel.selectedVideoResolution.value = it },
                    testTagPrefix = "video_res_"
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Generate Action Button
        Button(
            onClick = { viewModel.generateVideo() },
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    Brush.horizontalGradient(listOf(StudioIndigoPrimary, StudioCyanAccent)),
                    RoundedCornerShape(16.dp)
                )
                .testTag("generate_video_button")
        ) {
            if (isGenerating) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Synthesizing Veo Video...", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Veo Video", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Real-time stage monitor during generation
        if (isGenerating) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stageText.ifBlank { "Processing..." },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioCyanAccent
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = StudioCyanAccent,
                        trackColor = Color.DarkGray,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Generated Video Player Preview
        lastGeneratedVideo?.let { creation ->
            Text(
                text = "Veo Video Render Result",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            VideoPlayerView(
                videoTitle = creation.title,
                posterUrl = creation.imageUrl,
                videoUrl = creation.videoUrl,
                aspectRatioString = creation.aspectRatio,
                motionStyle = selectedMotionStyle,
                resolution = selectedResolution,
                onExportVideo = {
                    DownloadUtil.downloadAndSave(
                        context = context,
                        urlOrData = creation.videoUrl.ifBlank { creation.imageUrl },
                        type = "VIDEO",
                        title = creation.title
                    )
                }
            )
        }
    }
}
