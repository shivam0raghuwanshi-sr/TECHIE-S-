package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "IMAGE", "VIDEO", "LOGO"
    val prompt: String,
    val title: String,
    val subtitle: String = "",
    val style: String,
    val aspectRatio: String,
    val imageUrl: String = "", // Base64 data URL, local file path, or image URI
    val videoUrl: String = "", // Video URL or generated video frame sequence ID
    val svgData: String = "", // Full SVG vector string for logos
    val brandName: String = "",
    val slogan: String = "",
    val primaryColorHex: String = "#6366F1",
    val secondaryColorHex: String = "#EC4899",
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val userId: String = "",
    val referenceImageUrl: String = ""
)
