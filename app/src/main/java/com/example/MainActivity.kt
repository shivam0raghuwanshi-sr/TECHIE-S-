package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AuthDialog
import com.example.ui.components.CreationDetailDialog
import com.example.ui.components.StudioBottomNavBar
import com.example.ui.components.StudioTopBar
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.InspirationScreen
import com.example.ui.screens.LogoStudioScreen
import com.example.ui.screens.VideoStudioScreen
import com.example.ui.theme.OmniStudioTheme
import com.example.ui.theme.StudioBackground
import com.example.ui.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmniStudioTheme {
                StudioApp()
            }
        }
    }
}

@Composable
fun StudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val snackbarMsg by viewModel.snackbarMessage.collectAsState()
    val selectedDetail by viewModel.selectedCreationDetail.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    val activeTabName = when (selectedTab) {
        0 -> "AI Image Studio"
        1 -> "Veo Video Studio"
        2 -> "Vector Logo Studio"
        3 -> "Creation Library"
        else -> "Prompt Inspiration"
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                activeTabName = activeTabName,
                user = currentUser,
                onOpenHistory = { viewModel.setSelectedTab(3) },
                onOpenAuth = { viewModel.openAuthDialog() }
            )
        },
        bottomBar = {
            StudioBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.setSelectedTab(it) }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = StudioBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> ImageStudioScreen(viewModel = viewModel)
                1 -> VideoStudioScreen(viewModel = viewModel)
                2 -> LogoStudioScreen(viewModel = viewModel)
                3 -> GalleryScreen(viewModel = viewModel)
                4 -> InspirationScreen(viewModel = viewModel)
            }
        }

        // Detail modal view dialog when selected
        selectedDetail?.let { creation ->
            CreationDetailDialog(
                creation = creation,
                onDismiss = { viewModel.selectedCreationDetail.value = null },
                onToggleFavorite = { viewModel.toggleFavorite(creation) },
                onDelete = { viewModel.deleteCreation(creation.id) },
                onRemix = { viewModel.remixPrompt(creation) }
            )
        }

        // Auth Login/Signup Dialog Modal
        if (showAuthDialog) {
            AuthDialog(
                user = currentUser,
                onDismiss = { viewModel.showAuthDialog.value = false },
                onLogin = { email, pass -> viewModel.login(email, pass) },
                onSignUp = { name, email, pass -> viewModel.signUp(name, email, pass) },
                onLogout = { viewModel.logout() },
                onOpenHistory = { viewModel.setSelectedTab(3) }
            )
        }
    }
}
