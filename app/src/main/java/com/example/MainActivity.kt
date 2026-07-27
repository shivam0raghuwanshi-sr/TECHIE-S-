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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.components.AuthDialog
import com.example.ui.components.CreationDetailDialog
import com.example.ui.components.SplashScreen
import com.example.ui.components.StudioBottomNavBar
import com.example.ui.components.StudioTopBar
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.InspirationScreen
import com.example.ui.screens.LogoStudioScreen
import com.example.ui.theme.OmniStudioTheme
import com.example.ui.viewmodel.StudioViewModel

import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StudioViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            OmniStudioTheme(darkTheme = isDarkTheme) {
                StudioApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun StudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(
            onSplashFinished = { showSplash = false }
        )
        return
    }

    val selectedTab by viewModel.selectedTab.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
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
        1 -> "Vector Logo Studio"
        2 -> "Creation Library"
        else -> "Prompt Inspiration"
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                activeTabName = activeTabName,
                user = currentUser,
                isDarkTheme = isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() },
                onOpenHistory = { viewModel.setSelectedTab(2) },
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
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> ImageStudioScreen(viewModel = viewModel)
                1 -> LogoStudioScreen(viewModel = viewModel)
                2 -> GalleryScreen(viewModel = viewModel)
                3 -> InspirationScreen(viewModel = viewModel)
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
                onOpenHistory = { viewModel.setSelectedTab(2) }
            )
        }
    }
}
