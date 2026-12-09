package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.GoogleAuthHelper
import com.example.data.MasjidRepository
import com.example.data.PreferencesRepository
import com.example.data.model.UiState
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.MainTab
import com.example.ui.components.MasjidBottomBar
import com.example.ui.components.MasjidNavigationRail
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompleteProfileScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.DonateScreen
import com.example.ui.screens.EnglishCalendarScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoPageType
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashSequenceScreen
import com.example.ui.screens.UrduIslamicCalendarScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MasjidAhlebaithTheme
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object PrayerRoute
@Serializable data object GalleryRoute
@Serializable data object DonateRoute
@Serializable data object MoreRoute
@Serializable data object ContactUsRoute
@Serializable data object EnglishCalendarRoute
@Serializable data object UrduCalendarRoute
@Serializable data object SettingsRoute
@Serializable data object NotificationsRoute
@Serializable data object AboutUsRoute
@Serializable data object PrivacyPolicyRoute
@Serializable data object TermsRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var keepSystemSplash = true
        splashScreen.setKeepOnScreenCondition { keepSystemSplash }

        setContent {
            MasjidAhlebaithTheme {
                MasjidRootApp(
                    onSystemSplashReady = { keepSystemSplash = false }
                )
            }
        }
    }
}

@Composable
private fun MasjidRootApp(onSystemSplashReady: () -> Unit) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prefsRepository = remember(appContext) { PreferencesRepository(appContext) }
    val localPrefs by prefsRepository.preferencesFlow.collectAsStateWithLifecycle(
        initialValue = com.example.data.LocalPreferences()
    )

    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var isAuthCheckFinished by remember { mutableStateOf(false) }
    var splashSequenceDone by rememberSaveable { mutableStateOf(false) }

    // Observe FirebaseAuth state reactively
    DisposableEffect(Unit) {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            firebaseUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    // Attempt silent Credential Manager sign-in once on startup
    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser != null) {
            isAuthCheckFinished = true
            onSystemSplashReady()
        } else {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {
                    firebaseUser = Firebase.auth.currentUser
                    isAuthCheckFinished = true
                    onSystemSplashReady()
                },
                onUnauthenticated = {
                    isAuthCheckFinished = true
                    onSystemSplashReady()
                }
            )
        }
    }

    if (!isAuthCheckFinished) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmeraldPrimary)
        }
        return
    }

    if (!splashSequenceDone && localPrefs.secondarySplashEnabled) {
        SplashSequenceScreen(
            organisationName = "GAZI",
            onFinish = { splashSequenceDone = true }
        )
        return
    }

    val currentUser = firebaseUser
    if (currentUser == null) {
        AuthScreen(
            onAuthSuccess = {
                firebaseUser = Firebase.auth.currentUser
            }
        )
        return
    }

    // Scope ViewModel strictly per signed-in UID so switching accounts never leaks state
    key(currentUser.uid) {
        val uid = currentUser.uid
        val viewModel: MasjidViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    MasjidViewModel(
                        repository = MasjidRepository(appContext),
                        preferencesRepository = prefsRepository,
                        appContext = appContext,
                        currentUserId = uid
                    )
                }
            }
        )

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, viewModel) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    viewModel.adhanPlayer.pause()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()

        when (val state = profileState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = EmeraldPrimary
                    )
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateCard(
                        message = state.message,
                        onRetry = { viewModel.refreshAll() }
                    )
                }
            }
            is UiState.Success -> {
                val userProfile = state.data
                if (userProfile == null) {
                    CompleteProfileScreen(
                        firebaseUser = currentUser,
                        onCheckUsername = { handle -> viewModel.checkUsernameAvailable(handle) },
                        onCompleteProfile = { fullName, username, email, photoUrl ->
                            viewModel.createInitialProfile(fullName, username, email, photoUrl)
                        },
                        onSignOut = {
                            GoogleAuthHelper.signOut(credentialManager, scope)
                        }
                    )
                } else {
                    MasjidAuthenticatedShell(
                        viewModel = viewModel,
                        userProfile = userProfile
                    )
                }
            }
        }
    }
}

@Composable
private fun MasjidAuthenticatedShell(
    viewModel: MasjidViewModel,
    userProfile: com.example.data.model.UserProfile
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val currentTab = remember(currentDestination) {
        when {
            currentDestination?.hasRoute<PrayerRoute>() == true -> MainTab.PRAYER
            currentDestination?.hasRoute<GalleryRoute>() == true -> MainTab.GALLERY
            currentDestination?.hasRoute<DonateRoute>() == true -> MainTab.DONATE
            currentDestination?.hasRoute<MoreRoute>() == true -> MainTab.MORE
            else -> MainTab.HOME
        }
    }

    val isTopLevelRoute = remember(currentDestination) {
        currentDestination == null ||
            currentDestination.hasRoute<HomeRoute>() ||
            currentDestination.hasRoute<PrayerRoute>() ||
            currentDestination.hasRoute<GalleryRoute>() ||
            currentDestination.hasRoute<DonateRoute>() ||
            currentDestination.hasRoute<MoreRoute>()
    }

    val showRail = LocalConfiguration.current.screenWidthDp >= 600

    fun navigateToTab(tab: MainTab) {
        val route: Any = when (tab) {
            MainTab.HOME -> HomeRoute
            MainTab.PRAYER -> PrayerRoute
            MainTab.GALLERY -> GalleryRoute
            MainTab.DONATE -> DonateRoute
            MainTab.MORE -> MoreRoute
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (showRail && isTopLevelRoute) {
            MasjidNavigationRail(
                currentTab = currentTab,
                onSelectTab = ::navigateToTab
            )
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            containerColor = WarmIvoryBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!showRail && isTopLevelRoute) {
                    MasjidBottomBar(
                        currentTab = currentTab,
                        onSelectTab = ::navigateToTab
                    )
                }
            }
        ) { innerPadding ->
            val topLevelModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                modifier = Modifier.fillMaxSize()
            ) {
                composable<HomeRoute> {
                    Box(modifier = topLevelModifier) {
                        HomeScreen(
                            viewModel = viewModel,
                            userProfile = userProfile,
                            onNavigateTab = ::navigateToTab,
                            onOpenNotifications = { navController.navigate(NotificationsRoute) },
                            onOpenContactUs = { navController.navigate(ContactUsRoute) },
                            onOpenEnglishCalendar = { navController.navigate(EnglishCalendarRoute) },
                            onOpenUrduCalendar = { navController.navigate(UrduCalendarRoute) }
                        )
                    }
                }
                composable<PrayerRoute> {
                    Box(modifier = topLevelModifier) {
                        PrayerScreen(viewModel = viewModel)
                    }
                }
                composable<GalleryRoute> {
                    Box(modifier = topLevelModifier) {
                        GalleryScreen(
                            viewModel = viewModel,
                            userProfile = userProfile,
                            onShowMessage = ::showMessage
                        )
                    }
                }
                composable<DonateRoute> {
                    Box(modifier = topLevelModifier) {
                        DonateScreen(
                            viewModel = viewModel,
                            onShowMessage = ::showMessage
                        )
                    }
                }
                composable<MoreRoute> {
                    Box(modifier = topLevelModifier) {
                        MoreScreen(
                            onOpenContactUs = { navController.navigate(ContactUsRoute) },
                            onOpenEnglishCalendar = { navController.navigate(EnglishCalendarRoute) },
                            onOpenUrduCalendar = { navController.navigate(UrduCalendarRoute) },
                            onOpenSettings = { navController.navigate(SettingsRoute) },
                            onOpenAboutUs = { navController.navigate(AboutUsRoute) },
                            onOpenPrivacyPolicy = { navController.navigate(PrivacyPolicyRoute) },
                            onOpenTerms = { navController.navigate(TermsRoute) },
                            onShowMessage = ::showMessage
                        )
                    }
                }

                // Secondary screens with their own Scaffold + TopAppBar
                composable<ContactUsRoute> {
                    ContactUsScreen(
                        viewModel = viewModel,
                        userProfile = userProfile,
                        onBack = { navController.popBackStack() },
                        onShowMessage = ::showMessage
                    )
                }
                composable<EnglishCalendarRoute> {
                    EnglishCalendarScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<UrduCalendarRoute> {
                    UrduIslamicCalendarScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<SettingsRoute> {
                    SettingsScreen(
                        viewModel = viewModel,
                        userProfile = userProfile,
                        onBack = { navController.popBackStack() },
                        onOpenPrivacy = { navController.navigate(PrivacyPolicyRoute) },
                        onOpenTerms = { navController.navigate(TermsRoute) },
                        onShowMessage = ::showMessage
                    )
                }
                composable<NotificationsRoute> {
                    NotificationsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<AboutUsRoute> {
                    InfoScreen(
                        pageType = InfoPageType.ABOUT_US,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<PrivacyPolicyRoute> {
                    InfoScreen(
                        pageType = InfoPageType.PRIVACY_POLICY,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<TermsRoute> {
                    InfoScreen(
                        pageType = InfoPageType.TERMS_CONDITIONS,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
