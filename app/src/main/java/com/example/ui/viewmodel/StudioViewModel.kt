package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CreationEntity
import com.example.data.repository.CreationRepository
import com.example.util.LogoSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.data.model.UserAccount

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = CreationRepository(database.creationDao(), application)

    val allCreations: StateFlow<List<CreationEntity>> = repository.allCreations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteCreations: StateFlow<List<CreationEntity>> = repository.favoriteCreations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Navigation state
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
    }

    // Image Studio State
    val imagePrompt = MutableStateFlow("A majestic glowing cyberpunk owl perched on a neon glass tower at night")
    val selectedImageStyle = MutableStateFlow("Cyberpunk")
    val selectedImageRatio = MutableStateFlow("1:1")
    val isImageHighQuality = MutableStateFlow(true)
    val isImageGenerating = MutableStateFlow(false)
    val imageGenerationProgress = MutableStateFlow(0f)
    val lastGeneratedImage = MutableStateFlow<CreationEntity?>(null)

    // Video Studio State
    val videoPrompt = MutableStateFlow("Futuristic drone flying through a neon illuminated cyberpunk city with floating holographic billboards")
    val selectedVideoStyle = MutableStateFlow("Cinematic")
    val selectedVideoRatio = MutableStateFlow("16:9")
    val selectedVideoResolution = MutableStateFlow("1080p")
    val selectedMotionStyle = MutableStateFlow("Drone Flyover")
    val isVideoGenerating = MutableStateFlow(false)
    val videoGenerationStage = MutableStateFlow("")
    val videoGenerationProgress = MutableStateFlow(0f)
    val lastGeneratedVideo = MutableStateFlow<CreationEntity?>(null)

    // Brand Logo Studio State
    val brandName = MutableStateFlow("NEXUS")
    val brandSlogan = MutableStateFlow("QUANTUM LABS")
    val brandIndustry = MutableStateFlow("Tech")
    val selectedLogoStyle = MutableStateFlow("Geometric")
    val primaryColorHex = MutableStateFlow("#6366F1")
    val secondaryColorHex = MutableStateFlow("#EC4899")
    val accentColorHex = MutableStateFlow("#38BDF8")
    val isLogoGenerating = MutableStateFlow(false)
    val lastGeneratedLogo = MutableStateFlow<CreationEntity?>(null)

    // User Account & Auth State
    val currentUser = MutableStateFlow(UserAccount(isLoggedIn = true, name = "Alex Vance", email = "alex@techies.ai"))
    val showAuthDialog = MutableStateFlow(false)

    // Selected detail view
    val selectedCreationDetail = MutableStateFlow<CreationEntity?>(null)
    val snackbarMessage = MutableStateFlow<String?>(null)

    fun login(email: String, pass: String): Boolean {
        if (email.isBlank() || pass.isBlank()) {
            snackbarMessage.value = "Please enter both email and password"
            return false
        }
        val nameFromEmail = email.substringBefore("@").replace(".", " ").capitalize()
        currentUser.value = UserAccount(
            name = if (nameFromEmail.isNotBlank()) nameFromEmail else "Creator",
            email = email,
            isLoggedIn = true,
            isPro = true,
            creditsRemaining = 100
        )
        showAuthDialog.value = false
        snackbarMessage.value = "Welcome back, ${currentUser.value.name}! Signed in."
        return true
    }

    fun signUp(name: String, email: String, pass: String): Boolean {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            snackbarMessage.value = "Please fill out all signup fields"
            return false
        }
        currentUser.value = UserAccount(
            name = name,
            email = email,
            isLoggedIn = true,
            isPro = true,
            creditsRemaining = 100
        )
        showAuthDialog.value = false
        snackbarMessage.value = "Account created! Welcome to Techie's AI, $name!"
        return true
    }

    fun logout() {
        currentUser.value = UserAccount(isLoggedIn = false, name = "Guest Creator", email = "")
        snackbarMessage.value = "Signed out"
    }

    fun openAuthDialog() {
        showAuthDialog.value = true
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun generateImage() {
        if (imagePrompt.value.isBlank()) {
            snackbarMessage.value = "Please enter an image prompt"
            return
        }

        viewModelScope.launch {
            isImageGenerating.value = true
            imageGenerationProgress.value = 0.1f

            // Simulate progress animation
            val job = launch {
                for (i in 1..9) {
                    delay(250)
                    imageGenerationProgress.value = i * 0.1f
                }
            }

            val result = repository.generateImage(
                prompt = imagePrompt.value,
                style = selectedImageStyle.value,
                aspectRatio = selectedImageRatio.value,
                isHighQuality = isImageHighQuality.value
            )

            job.cancel()
            imageGenerationProgress.value = 1.0f
            isImageGenerating.value = false

            result.onSuccess { entity ->
                lastGeneratedImage.value = entity
                snackbarMessage.value = "✨ Image generated successfully!"
            }.onFailure { err ->
                snackbarMessage.value = "Failed: ${err.message}"
            }
        }
    }

    fun generateVideo() {
        if (videoPrompt.value.isBlank()) {
            snackbarMessage.value = "Please enter a video prompt"
            return
        }

        viewModelScope.launch {
            isVideoGenerating.value = true
            videoGenerationProgress.value = 0.1f

            val stages = listOf(
                "Analyzing prompt with Veo 3.1 Neural Model...",
                "Rendering neural latent keyframes...",
                "Synthesizing optical motion vectors...",
                "Encoding high-definition MP4 stream..."
            )

            val progressJob = launch {
                for (index in stages.indices) {
                    videoGenerationStage.value = stages[index]
                    videoGenerationProgress.value = (index + 1) * 0.22f
                    delay(800)
                }
            }

            val result = repository.generateVideo(
                prompt = videoPrompt.value,
                style = selectedVideoStyle.value,
                aspectRatio = selectedVideoRatio.value,
                resolution = selectedVideoResolution.value,
                motionStyle = selectedMotionStyle.value
            )

            progressJob.cancel()
            videoGenerationProgress.value = 1.0f
            isVideoGenerating.value = false

            result.onSuccess { entity ->
                lastGeneratedVideo.value = entity
                snackbarMessage.value = "🎬 Video created with Veo Engine!"
            }.onFailure { err ->
                snackbarMessage.value = "Video generation failed: ${err.message}"
            }
        }
    }

    fun generateLogo() {
        if (brandName.value.isBlank()) {
            snackbarMessage.value = "Please enter a brand name"
            return
        }

        viewModelScope.launch {
            isLogoGenerating.value = true
            delay(400)

            val spec = LogoSpec(
                brandName = brandName.value,
                slogan = brandSlogan.value,
                style = selectedLogoStyle.value,
                industry = brandIndustry.value,
                primaryColorHex = primaryColorHex.value,
                secondaryColorHex = secondaryColorHex.value,
                accentColorHex = accentColorHex.value
            )

            val result = repository.generateLogo(spec)
            isLogoGenerating.value = false

            result.onSuccess { entity ->
                lastGeneratedLogo.value = entity
                snackbarMessage.value = "🏷️ Vector Logo created successfully!"
            }.onFailure { err ->
                snackbarMessage.value = "Logo creation failed: ${err.message}"
            }
        }
    }

    fun enhanceImagePrompt() {
        viewModelScope.launch {
            val enhanced = repository.enhancePrompt(imagePrompt.value, "IMAGE")
            imagePrompt.value = enhanced
            snackbarMessage.value = "Magic Prompt Enhanced!"
        }
    }

    fun enhanceVideoPrompt() {
        viewModelScope.launch {
            val enhanced = repository.enhancePrompt(videoPrompt.value, "VIDEO")
            videoPrompt.value = enhanced
            snackbarMessage.value = "Veo Video Prompt Enhanced!"
        }
    }

    fun toggleFavorite(entity: CreationEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(entity.id, entity.isFavorite)
        }
    }

    fun deleteCreation(id: Long) {
        viewModelScope.launch {
            repository.deleteCreation(id)
            if (selectedCreationDetail.value?.id == id) {
                selectedCreationDetail.value = null
            }
            snackbarMessage.value = "Item removed"
        }
    }

    fun remixPrompt(entity: CreationEntity) {
        when (entity.type.uppercase()) {
            "IMAGE" -> {
                imagePrompt.value = entity.prompt
                selectedImageStyle.value = entity.style
                selectedImageRatio.value = entity.aspectRatio
                _selectedTab.value = 0
            }
            "VIDEO" -> {
                videoPrompt.value = entity.prompt
                selectedVideoStyle.value = entity.style
                selectedVideoRatio.value = entity.aspectRatio
                _selectedTab.value = 1
            }
            "LOGO" -> {
                brandName.value = entity.brandName
                brandSlogan.value = entity.slogan
                selectedLogoStyle.value = entity.style
                _selectedTab.value = 2
            }
        }
        snackbarMessage.value = "Loaded creation parameters into studio!"
    }
}
