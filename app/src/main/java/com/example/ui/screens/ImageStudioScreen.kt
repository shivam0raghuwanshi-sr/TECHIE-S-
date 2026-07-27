package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.util.DownloadUtil

data class ImageTypePreset(
    val title: String,
    val category: String,
    val style: String,
    val ratio: String,
    val prompt: String
)

@Composable
fun ImageStudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prompt by viewModel.imagePrompt.collectAsState()
    val selectedCategory by viewModel.selectedImageCategory.collectAsState()
    val selectedStyle by viewModel.selectedImageStyle.collectAsState()
    val selectedLighting by viewModel.selectedLighting.collectAsState()
    val selectedCameraAngle by viewModel.selectedCameraAngle.collectAsState()
    val negativePrompt by viewModel.negativePrompt.collectAsState()
    val selectedRatio by viewModel.selectedImageRatio.collectAsState()
    val isHighQuality by viewModel.isImageHighQuality.collectAsState()
    val isGenerating by viewModel.isImageGenerating.collectAsState()
    val progress by viewModel.imageGenerationProgress.collectAsState()
    val imageStage by viewModel.imageGenerationStage.collectAsState()
    val lastGeneratedImage by viewModel.lastGeneratedImage.collectAsState()
    val uploadedImageBase64 by viewModel.uploadedImageBase64.collectAsState()
    val imageEditMode by viewModel.imageEditMode.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setUploadedImageFromUri(context, it) }
    }

    var showAdvancedOptions by remember { mutableStateOf(false) }

    val categories = listOf(
        "All Types",
        "Photorealistic & Portrait",
        "Anime & Comics",
        "3D & Product Design",
        "Wallpapers & Landscapes",
        "Concept Art & Sci-Fi",
        "Fantasy & Mythical",
        "Architecture & Interior",
        "Vector & Minimalist",
        "Pixel & Retro Art",
        "Digital Painting & Oil"
    )

    val styles = listOf(
        "Cyberpunk",
        "Photorealistic",
        "Anime Studio",
        "3D Render",
        "Surrealism",
        "Minimalist",
        "Watercolor",
        "Oil Painting",
        "Dark Fantasy",
        "Ukiyo-e",
        "Pixel Art",
        "Cinematic Film",
        "Low Poly",
        "Impressionist"
    )

    val lightings = listOf(
        "Default",
        "Volumetric Sunlight",
        "Neon Cyber Glow",
        "Golden Hour",
        "Dramatic Studio Light",
        "Cinematic Lens Flare",
        "Moody Dark Shadow",
        "Soft Pastel Ambient"
    )

    val cameraAngles = listOf(
        "Default",
        "Macro Close-Up",
        "Wide Angle Dynamic",
        "Isometric 3D",
        "Aerial Drone View",
        "Eye Level Portrait",
        "Cinematic Bokeh"
    )

    val ratios = listOf("1:1", "16:9", "9:16", "4:3", "3:4", "21:9", "3:2")

    val presets = listOf(
        ImageTypePreset("👤 HD Avatar Portrait", "Photorealistic & Portrait", "Photorealistic", "1:1", "Hyper-realistic studio portrait shot of a cybernetic warrior with glowing blue eyes and detailed skin texture"),
        ImageTypePreset("🌌 8K Ultrawide Wallpaper", "Wallpapers & Landscapes", "Cinematic Film", "21:9", "Breathtaking panoramic view of floating cosmic islands overlooking a purple nebula sunset with waterfalls"),
        ImageTypePreset("📱 Mobile Story Wallpaper", "Anime & Comics", "Anime Studio", "9:16", "Anime girl with vibrant cyan hair standing under cherry blossoms at rainy evening illuminated by lantern reflections"),
        ImageTypePreset("👟 3D Product Render", "3D & Product Design", "3D Render", "1:1", "Sleek futuristic running sneaker floating in a minimalist studio setup with soft neon accents"),
        ImageTypePreset("🏰 Fantasy Castle Landscape", "Fantasy & Mythical", "Dark Fantasy", "16:9", "Ancient stone fortress built on top of a jagged mountain cliff surrounded by mist and soaring dragons"),
        ImageTypePreset("🎮 16-Bit Pixel Game Art", "Pixel & Retro Art", "Pixel Art", "16:9", "Retro 16-bit pixel art side-scroller landscape featuring a synthwave sunset and neon highway"),
        ImageTypePreset("🏡 Architecture & Modern Interior", "Architecture & Interior", "Photorealistic", "16:9", "Modern glass villa with infinity pool embedded in a lush pine forest during golden hour")
    )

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
                            text = "AI Universal Image Generator",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Create portraits, wallpapers, 3D renders, anime, products & all art styles",
                            fontSize = 12.sp,
                            color = StudioCyanAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Image Upload & Editing Section ---
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioSurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (uploadedImageBase64 != null) StudioCyanAccent else StudioIndigoPrimary.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Upload Image",
                            tint = StudioCyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uploadedImageBase64 != null) "Uploaded Reference Photo" else "Upload Image to Edit or Copy Style",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    if (uploadedImageBase64 != null) {
                        IconButton(
                            onClick = { viewModel.clearUploadedImage() },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("clear_uploaded_image")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Image",
                                tint = StudioRosePink
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (uploadedImageBase64 == null) {
                    // Upload Dropzone Button
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioIndigoPrimary.copy(alpha = 0.25f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .testTag("upload_image_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = StudioCyanAccent,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Upload Image from Device",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Photo, sketch, portrait, product, or artwork reference",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sample Image Quick Test Options
                    Text(
                        text = "Or try with sample reference photos:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.LightGray,
                        modifier = Modifier.padding(start = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val sampleRefs = listOf(
                        Triple("Cyberpunk Girl", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=500&auto=format&fit=crop", "Cyberpunk portrait"),
                        Triple("3D Sneaker", "https://images.unsplash.com/photo-1552346154-21d32810aba3?w=500&auto=format&fit=crop", "3D product rendering"),
                        Triple("Cosmic Landscape", "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=500&auto=format&fit=crop", "Fantasy landscape"),
                        Triple("Anime Character", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500&auto=format&fit=crop", "Anime illustration")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sampleRefs) { (label, url, cat) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.4f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCyanAccent.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .clickable {
                                        viewModel.setUploadedImageBase64(url)
                                        viewModel.imagePrompt.value = "Transform this into a hyper-detailed masterpiece with glowing magic effects"
                                    }
                                    .testTag("sample_ref_${label.take(8)}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = label, fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    // Uploaded Image Preview & Edit Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black)
                                .border(1.dp, StudioCyanAccent, RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = uploadedImageBase64,
                                contentDescription = "Uploaded Reference",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StudioCyanAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "📸 Photo Attached",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioCyanAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Choose what AI should do with this uploaded photo:",
                                fontSize = 12.sp,
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Edit Mode Options
                    val editModes = listOf(
                        "Edit & Modify",
                        "Copy Style",
                        "Create Variations",
                        "Change Background"
                    )

                    StyleChipGroup(
                        title = "AI Image Operation Mode",
                        options = editModes,
                        selectedOption = imageEditMode,
                        onOptionSelected = { viewModel.imageEditMode.value = it },
                        testTagPrefix = "edit_mode_"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Edit Action Shortcuts for Uploaded Image
                    Text(
                        text = "Quick Edit Action Prompts:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val quickEditPrompts = listOf(
                        "✨ Add glowing armor & cybernetic aura",
                        "🎨 Convert image into 3D Pixar character",
                        "🌆 Change background to Tokyo neon rain",
                        "🖌️ Turn into oil painting masterpiece",
                        "⚡ Make a superhero movie poster version"
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(quickEditPrompts) { promptText ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StudioIndigoPrimary.copy(alpha = 0.3f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary),
                                modifier = Modifier.clickable {
                                    viewModel.imagePrompt.value = promptText.drop(2).trim()
                                }
                            ) {
                                Text(
                                    text = promptText,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image Category Selector
        StyleChipGroup(
            title = "Target Image Category",
            options = categories,
            selectedOption = selectedCategory,
            onOptionSelected = { viewModel.selectedImageCategory.value = it },
            testTagPrefix = "image_category_"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Prompt Input
        PromptInputField(
            prompt = prompt,
            onPromptChange = { viewModel.imagePrompt.value = it },
            onEnhancePrompt = { viewModel.enhanceImagePrompt() },
            placeholderText = "Describe any image type (e.g. Cyberpunk portrait, 3D product mockup, wallpaper)..."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Preset Types Row
        Text(
            text = "Quick Image Type Presets",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.LightGray,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(presets) { preset ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clickable {
                            viewModel.imagePrompt.value = preset.prompt
                            viewModel.selectedImageCategory.value = preset.category
                            viewModel.selectedImageStyle.value = preset.style
                            viewModel.selectedImageRatio.value = preset.ratio
                        }
                        .testTag("preset_${preset.title.take(10)}")
                ) {
                    Text(
                        text = preset.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Primary Art Style Selector
        StyleChipGroup(
            title = "Aesthetic & Art Style",
            options = styles,
            selectedOption = selectedStyle,
            onOptionSelected = { viewModel.selectedImageStyle.value = it },
            testTagPrefix = "image_style_"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Aspect Ratio Selector
        StyleChipGroup(
            title = "Aspect Ratio Format",
            options = ratios,
            selectedOption = selectedRatio,
            onOptionSelected = { viewModel.selectedImageRatio.value = it },
            testTagPrefix = "image_ratio_"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Advanced Options Toggle (Lighting, Camera Angle, Negative Prompt)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showAdvancedOptions = !showAdvancedOptions }
                .testTag("toggle_advanced_options")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Tune Studio Options",
                        tint = StudioCyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Lighting, Camera Angle & Negative Prompt",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = if (showAdvancedOptions) "Hide ▲" else "Expand ▼",
                    fontSize = 12.sp,
                    color = StudioCyanAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(visible = showAdvancedOptions) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                // Lighting Effects
                StyleChipGroup(
                    title = "Lighting & Atmosphere FX",
                    options = lightings,
                    selectedOption = selectedLighting,
                    onOptionSelected = { viewModel.selectedLighting.value = it },
                    testTagPrefix = "lighting_"
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Camera Angles & Shot Perspective
                StyleChipGroup(
                    title = "Camera Framing & Perspective",
                    options = cameraAngles,
                    selectedOption = selectedCameraAngle,
                    onOptionSelected = { viewModel.selectedCameraAngle.value = it },
                    testTagPrefix = "camera_"
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Negative Prompt Field
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurfaceVariant, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Negative Prompt",
                            tint = StudioRosePink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Negative Prompt (What to exclude)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioRosePink
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = negativePrompt,
                        onValueChange = { viewModel.negativePrompt.value = it },
                        placeholder = {
                            Text(
                                text = "e.g. Blurry, low quality, distorted, extra fingers, text, watermark",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioRosePink,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("negative_prompt_input")
                    )
                }
            }
        }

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
            contentPadding = PaddingValues(vertical = 14.dp),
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
                    val btnText = if (uploadedImageBase64 != null) {
                        if (imageEditMode.contains("Style")) "Generate in Reference Style"
                        else if (imageEditMode.contains("Variation")) "Generate Photo Variations"
                        else "Edit & Transform Uploaded Photo"
                    } else "Generate AI Image"
                    Text(btnText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Skeleton preview card during generation
        if (isGenerating) {
            Spacer(modifier = Modifier.height(16.dp))
            com.example.ui.components.GenerationSkeletonCard(
                title = "Synthesizing AI Image",
                stageText = imageStage,
                progress = progress,
                aspectRatioString = selectedRatio,
                type = "IMAGE",
                promptHint = prompt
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
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectedCreationDetail.value = creation }
                    .testTag("generated_image_card")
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

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = StudioCyanAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Click for Full View", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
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

