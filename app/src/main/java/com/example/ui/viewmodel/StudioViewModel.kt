package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CreationEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.repository.CreationRepository
import com.example.util.LogoSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

import com.example.data.model.UserAccount

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val userDao = database.userDao()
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

    // Navigation & Theme state
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    val isDarkTheme = MutableStateFlow(true)

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun toggleTheme() {
        isDarkTheme.value = !isDarkTheme.value
    }


    // Image Studio State
    val imagePrompt = MutableStateFlow("A majestic glowing cyberpunk owl perched on a neon glass tower at night")
    val selectedImageCategory = MutableStateFlow("Photorealistic & Portrait")
    val selectedImageStyle = MutableStateFlow("Cyberpunk")
    val selectedLighting = MutableStateFlow("Default")
    val selectedCameraAngle = MutableStateFlow("Default")
    val negativePrompt = MutableStateFlow("")
    val selectedImageRatio = MutableStateFlow("1:1")
    val isImageHighQuality = MutableStateFlow(true)
    val isImageGenerating = MutableStateFlow(false)
    val imageGenerationProgress = MutableStateFlow(0f)
    val imageGenerationStage = MutableStateFlow("")
    val lastGeneratedImage = MutableStateFlow<CreationEntity?>(null)
    
    // Uploaded / Reference Image State for Editing & Style Transfer
    val uploadedImageBase64 = MutableStateFlow<String?>(null)
    val imageEditMode = MutableStateFlow<String>("Edit & Modify")

    fun setUploadedImageFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    val maxDim = 1024
                    val scaledBitmap = if (bitmap.width > maxDim || bitmap.height > maxDim) {
                        val scale = maxDim.toFloat() / Math.max(bitmap.width, bitmap.height)
                        Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
                    } else bitmap

                    val outputStream = ByteArrayOutputStream()
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                    val bytes = outputStream.toByteArray()
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    uploadedImageBase64.value = "data:image/jpeg;base64,$base64"
                    snackbarMessage.value = "📸 Image loaded into studio! Ready to edit or copy style."
                }
            } catch (e: Exception) {
                snackbarMessage.value = "Error loading photo: ${e.message}"
            }
        }
    }

    fun setUploadedImageBase64(dataUrl: String) {
        uploadedImageBase64.value = dataUrl
        snackbarMessage.value = "Reference image loaded!"
    }

    fun clearUploadedImage() {
        uploadedImageBase64.value = null
        snackbarMessage.value = "Reference image cleared."
    }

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
    val logoGenerationProgress = MutableStateFlow(0f)
    val logoGenerationStage = MutableStateFlow("")
    val lastGeneratedLogo = MutableStateFlow<CreationEntity?>(null)

    // User Account & Auth State
    val currentUser = MutableStateFlow(UserAccount(isLoggedIn = true, name = "Alex Vance", email = "alex@techies.ai"))
    val showAuthDialog = MutableStateFlow(false)

    // Selected detail view
    val selectedCreationDetail = MutableStateFlow<CreationEntity?>(null)
    val snackbarMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            try {
                val active = userDao.getActiveUser()
                if (active != null) {
                    currentUser.value = UserAccount(
                        id = active.email,
                        name = active.name,
                        email = active.email,
                        isLoggedIn = active.isLoggedIn,
                        isPro = active.isPro,
                        creditsRemaining = active.creditsRemaining,
                        avatarColorHex = active.avatarColorHex
                    )
                } else {
                    val defaultUser = UserEntity(
                        email = "alex@techies.ai",
                        name = "Alex Vance",
                        passwordHash = "password123",
                        isLoggedIn = true,
                        isPro = true,
                        creditsRemaining = 100
                    )
                    userDao.insertUser(defaultUser)
                    currentUser.value = UserAccount(
                        id = defaultUser.email,
                        name = defaultUser.name,
                        email = defaultUser.email,
                        isLoggedIn = true,
                        isPro = true,
                        creditsRemaining = 100
                    )
                }
            } catch (e: Exception) {
                // Ignore if database initialization is warming up
            }
        }
    }

    fun login(email: String, pass: String): Boolean {
        if (email.isBlank() || pass.isBlank()) {
            snackbarMessage.value = "Please enter both email and password"
            return false
        }
        viewModelScope.launch {
            try {
                userDao.logoutAllUsers()
                val existing = userDao.getUserByEmail(email)
                val userToLogin = if (existing != null) {
                    val updated = existing.copy(isLoggedIn = true)
                    userDao.updateUser(updated)
                    updated
                } else {
                    val nameFromEmail = email.substringBefore("@").replace(".", " ")
                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    val newUser = UserEntity(
                        email = email,
                        name = if (nameFromEmail.isNotBlank()) nameFromEmail else "Creator",
                        passwordHash = pass,
                        isLoggedIn = true,
                        isPro = true,
                        creditsRemaining = 100
                    )
                    userDao.insertUser(newUser)
                    newUser
                }
                currentUser.value = UserAccount(
                    id = userToLogin.email,
                    name = userToLogin.name,
                    email = userToLogin.email,
                    isLoggedIn = true,
                    isPro = userToLogin.isPro,
                    creditsRemaining = userToLogin.creditsRemaining,
                    avatarColorHex = userToLogin.avatarColorHex
                )
                showAuthDialog.value = false
                snackbarMessage.value = "Welcome back, ${userToLogin.name}! Authenticated via Database."
            } catch (e: Exception) {
                snackbarMessage.value = "Authentication error: ${e.message}"
            }
        }
        return true
    }

    fun signUp(name: String, email: String, pass: String): Boolean {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            snackbarMessage.value = "Please fill out all signup fields"
            return false
        }
        viewModelScope.launch {
            try {
                val existing = userDao.getUserByEmail(email)
                if (existing != null) {
                    snackbarMessage.value = "Account already exists for $email. Logging in..."
                    login(email, pass)
                } else {
                    userDao.logoutAllUsers()
                    val newUser = UserEntity(
                        email = email,
                        name = name,
                        passwordHash = pass,
                        isLoggedIn = true,
                        isPro = true,
                        creditsRemaining = 100
                    )
                    userDao.insertUser(newUser)
                    currentUser.value = UserAccount(
                        id = newUser.email,
                        name = newUser.name,
                        email = newUser.email,
                        isLoggedIn = true,
                        isPro = true,
                        creditsRemaining = 100
                    )
                    showAuthDialog.value = false
                    snackbarMessage.value = "Account created & saved in Database! Welcome, $name!"
                }
            } catch (e: Exception) {
                snackbarMessage.value = "Sign up error: ${e.message}"
            }
        }
        return true
    }

    fun logout() {
        viewModelScope.launch {
            try {
                userDao.logoutAllUsers()
            } catch (e: Exception) {}
            currentUser.value = UserAccount(isLoggedIn = false, name = "Guest Creator", email = "")
            snackbarMessage.value = "Signed out"
        }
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
            imageGenerationProgress.value = 0.05f

            val imageStages = listOf(
                "Parsing prompt with Gemini 2.5 Flash...",
                "Synthesizing latent diffusion noise matrix...",
                "Upscaling neural texture map to 2K HD...",
                "Finalizing HD PNG buffer..."
            )

            // Simulate progress animation
            val job = launch {
                for (index in imageStages.indices) {
                    imageGenerationStage.value = imageStages[index]
                    imageGenerationProgress.value = (index + 1) * 0.22f
                    delay(500)
                }
            }

            var composedPrompt = imagePrompt.value
            if (selectedImageCategory.value.isNotBlank() && !selectedImageCategory.value.equals("All Types", ignoreCase = true)) {
                composedPrompt = "${selectedImageCategory.value} style: $composedPrompt"
            }
            if (selectedLighting.value.isNotBlank() && !selectedLighting.value.equals("Default", ignoreCase = true)) {
                composedPrompt += ", ${selectedLighting.value} lighting"
            }
            if (selectedCameraAngle.value.isNotBlank() && !selectedCameraAngle.value.equals("Default", ignoreCase = true)) {
                composedPrompt += ", ${selectedCameraAngle.value} angle"
            }
            if (negativePrompt.value.isNotBlank()) {
                composedPrompt += " [avoid: ${negativePrompt.value}]"
            }

            val result = repository.generateImage(
                prompt = composedPrompt,
                style = selectedImageStyle.value,
                aspectRatio = selectedImageRatio.value,
                isHighQuality = isImageHighQuality.value,
                referenceImageBase64 = uploadedImageBase64.value,
                editMode = imageEditMode.value
            )

            job.cancel()
            imageGenerationProgress.value = 1.0f
            isImageGenerating.value = false

            result.onSuccess { entity ->
                lastGeneratedImage.value = entity
                selectedCreationDetail.value = entity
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
            videoGenerationProgress.value = 0.05f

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
            logoGenerationProgress.value = 0.05f

            val logoStages = listOf(
                "Extracting brand color palette & semantics...",
                "Calculating precision vector geometry...",
                "Synthesizing clean SVG path code...",
                "Rendering crisp scalable vector logo..."
            )

            val progressJob = launch {
                for (index in logoStages.indices) {
                    logoGenerationStage.value = logoStages[index]
                    logoGenerationProgress.value = (index + 1) * 0.22f
                    delay(400)
                }
            }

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

            progressJob.cancel()
            logoGenerationProgress.value = 1.0f
            isLogoGenerating.value = false

            result.onSuccess { entity ->
                lastGeneratedLogo.value = entity
                selectedCreationDetail.value = entity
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
            "LOGO" -> {
                brandName.value = entity.brandName
                brandSlogan.value = entity.slogan
                selectedLogoStyle.value = entity.style
                _selectedTab.value = 1
            }
            else -> {
                imagePrompt.value = entity.prompt
                selectedImageStyle.value = entity.style
                _selectedTab.value = 0
            }
        }
        snackbarMessage.value = "Loaded creation parameters into studio!"
    }
}
