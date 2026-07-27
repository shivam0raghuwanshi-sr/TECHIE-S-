package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.util.DownloadUtil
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.StyleChipGroup
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioIndigoPrimary
import com.example.ui.theme.StudioRosePink
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.viewmodel.StudioViewModel

data class ColorPalettePreset(
    val name: String,
    val primary: String,
    val secondary: String,
    val accent: String
)

@Composable
fun LogoStudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brandName by viewModel.brandName.collectAsState()
    val slogan by viewModel.brandSlogan.collectAsState()
    val industry by viewModel.brandIndustry.collectAsState()
    val logoStyle by viewModel.selectedLogoStyle.collectAsState()
    val primaryHex by viewModel.primaryColorHex.collectAsState()
    val secondaryHex by viewModel.secondaryColorHex.collectAsState()
    val accentHex by viewModel.accentColorHex.collectAsState()
    val isGenerating by viewModel.isLogoGenerating.collectAsState()
    val progress by viewModel.logoGenerationProgress.collectAsState()
    val logoStage by viewModel.logoGenerationStage.collectAsState()
    val lastGeneratedLogo by viewModel.lastGeneratedLogo.collectAsState()

    val logoStyles = listOf("Geometric", "Minimalist", "Emblem", "Monogram", "Tech", "Luxury")
    val industries = listOf("Tech", "Coffee & Cafe", "Fitness", "Fashion", "Gaming", "Real Estate", "Medical", "Studio")

    val palettes = listOf(
        ColorPalettePreset("Electric Violet", "#6366F1", "#EC4899", "#38BDF8"),
        ColorPalettePreset("Cyber Neon", "#06B6D4", "#A855F7", "#F43F5E"),
        ColorPalettePreset("Emerald Luxe", "#10B981", "#3B82F6", "#F59E0B"),
        ColorPalettePreset("Sunset Amber", "#F97316", "#E11D48", "#FACC15"),
        ColorPalettePreset("Monochrome", "#3F3F46", "#F4F4F5", "#A1A1AA")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Logo Header Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
            modifier = Modifier.fillMaxWidth().height(100.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sample_logo_tech_1784723909496),
                    contentDescription = "Logo Sample",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Vector Logo Brand Studio",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Generate SVG vector brand logos & high-res PNG files",
                        fontSize = 12.sp,
                        color = StudioRosePink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Brand Name & Slogan Inputs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "Brand Identity Specs",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = brandName,
                onValueChange = { viewModel.brandName.value = it },
                label = { Text("Brand / Company Name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioIndigoPrimary,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("brand_name_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = slogan,
                onValueChange = { viewModel.brandSlogan.value = it },
                label = { Text("Tagline / Slogan (Optional)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioIndigoPrimary,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("brand_slogan_input")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Industry Category
        StyleChipGroup(
            title = "Industry / Niche Category",
            options = industries,
            selectedOption = industry,
            onOptionSelected = { viewModel.brandIndustry.value = it },
            testTagPrefix = "industry_"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Vector Logo Architecture Style
        StyleChipGroup(
            title = "Vector Logo Architecture Style",
            options = logoStyles,
            selectedOption = logoStyle,
            onOptionSelected = { viewModel.selectedLogoStyle.value = it },
            testTagPrefix = "logo_style_"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Brand Color Palette Picker
        Text(
            text = "Brand Color Palette Preset",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.LightGray,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            palettes.forEach { palette ->
                val isSelected = primaryHex.equals(palette.primary, ignoreCase = true)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(android.graphics.Color.parseColor(palette.primary)),
                                    Color(android.graphics.Color.parseColor(palette.secondary))
                                )
                            )
                        )
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            viewModel.primaryColorHex.value = palette.primary
                            viewModel.secondaryColorHex.value = palette.secondary
                            viewModel.accentColorHex.value = palette.accent
                        }
                        .testTag("palette_${palette.name.lowercase().replace(" ", "_")}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = palette.name.take(6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Generate Action Button
        Button(
            onClick = { viewModel.generateLogo() },
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    Brush.horizontalGradient(listOf(StudioRosePink, StudioIndigoPrimary)),
                    RoundedCornerShape(16.dp)
                )
                .testTag("generate_logo_button")
        ) {
            if (isGenerating) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Rendering Vector Logo...", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Brush, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Vector Brand Logo", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Skeleton preview card during vector logo generation
        if (isGenerating) {
            Spacer(modifier = Modifier.height(16.dp))
            com.example.ui.components.GenerationSkeletonCard(
                title = "Synthesizing Vector Logo",
                stageText = logoStage,
                progress = progress,
                aspectRatioString = "1:1",
                type = "LOGO",
                promptHint = "$brandName ($slogan)"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Generated Vector Logo Result Section
        lastGeneratedLogo?.let { creation ->
            Text(
                text = "Vector Brand Logo Result",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StudioSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioRosePink.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    // Logo Image Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = creation.imageUrl,
                            contentDescription = creation.brandName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = creation.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    if (creation.slogan.isNotBlank()) {
                        Text(
                            text = creation.slogan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StudioCyanAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // SVG Export Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                DownloadUtil.downloadAndSave(
                                    context = context,
                                    urlOrData = creation.imageUrl,
                                    type = "SVG",
                                    title = creation.brandName,
                                    svgContent = creation.svgData
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioIndigoPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("download_svg_file_button")
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = "Download SVG", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download SVG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                DownloadUtil.downloadAndSave(
                                    context = context,
                                    urlOrData = creation.imageUrl,
                                    type = "IMAGE",
                                    title = creation.brandName
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioRosePink),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("download_png_button")
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = "Download PNG", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download PNG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
