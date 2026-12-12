package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.api.DeepLinkPayload
import com.example.data.api.ElRedaRepository
import com.example.data.api.InstallReferrerAttributionManager
import com.example.data.api.PhoneNumberFormatter
import com.example.data.model.FinishingTier
import com.example.data.model.WorkType
import com.example.ui.components.ElRedaAppHeader
import com.example.ui.components.ElRedaBottomBar
import com.example.ui.components.signOut
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminAnalyticsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CustomerServiceScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.FeedbackScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JotunCatalogScreen
import com.example.ui.screens.MaterialCalculatorScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ReviewsScreen
import com.example.ui.screens.SmartAdvisorScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TermsScreen
import com.example.ui.theme.ElRedaPaintsTheme
import com.example.ui.viewmodel.ElRedaMainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.roundToInt

object Routes {
    const val HOME = "home"
    const val CALCULATOR = "calculator"
    const val JOTUN_COLORS = "jotun_colors"
    const val PORTFOLIO = "portfolio"
    const val SMART_ADVISOR = "smart_advisor"
    const val CUSTOMER_SERVICE = "customer_service"
    const val ABOUT = "about"
    const val REVIEWS = "reviews"
    const val FAQ = "faq"
    const val FEEDBACK = "feedback"
    const val CONTACT = "contact"
    const val ORDER_TRACKING = "order_tracking"
    const val TERMS = "terms"
    const val ACCOUNT = "account"
    const val GROWTH_ANALYTICS = "growth_analytics"
}

class MainActivity : ComponentActivity() {
    private var latestIntentUri by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        latestIntentUri = intent?.dataString
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.WHITE,
                AndroidColor.WHITE
            )
        )
        setContent {
            ElRedaPaintsTheme {
                ElRedaAppRoot(
                    latestIntentUri = latestIntentUri,
                    onConsumeIntentUri = { latestIntentUri = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        latestIntentUri = intent.dataString
    }
}

@Composable
private fun ElRedaAppRoot(
    latestIntentUri: String?,
    onConsumeIntentUri: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val initialDirectPayload = remember {
        InstallReferrerAttributionManager.captureIntentUri(context, latestIntentUri)
    }
    var pendingDeepLinkPayload by remember { mutableStateOf<DeepLinkPayload?>(initialDirectPayload) }
    var splashComplete by rememberSaveable {
        mutableStateOf(initialDirectPayload?.hasDirectContentTarget == true)
    }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var profileVersion by remember { mutableIntStateOf(0) }
    var pendingNewUserMetric by remember { mutableStateOf(false) }

    LaunchedEffect(latestIntentUri) {
        val uriStr = latestIntentUri ?: return@LaunchedEffect
        val parsed = InstallReferrerAttributionManager.captureIntentUri(context, uriStr)
        if (parsed != null) {
            pendingDeepLinkPayload = parsed
            splashComplete = true
        }
        onConsumeIntentUri()
    }

    LaunchedEffect(Unit) {
        val deferred = InstallReferrerAttributionManager.resolveDeferredInstallReferrerOnce(context)
        if (deferred != null) {
            if (pendingDeepLinkPayload == null || !pendingDeepLinkPayload!!.hasDirectContentTarget) {
                pendingDeepLinkPayload = deferred
            }
            if (deferred.hasDirectContentTarget) {
                splashComplete = true
            }
        }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (!splashComplete) {
        SplashScreen(
            onSplashFinished = { splashComplete = true }
        )
    } else {
        // Guest Mode by default (uid == null) with zero startup Google/Chrome prompts
        val activeUser = remember(currentUser, profileVersion) { Firebase.auth.currentUser ?: currentUser }
        val uid = activeUser?.uid
        val sessionKey = uid ?: "guest"
        key(sessionKey) {
            ElRedaShell(
                currentUserId = uid,
                userDisplayName = activeUser?.displayName,
                userEmail = activeUser?.email,
                userPhone = activeUser?.phoneNumber,
                incomingDeepLink = pendingDeepLinkPayload,
                onConsumeDeepLink = { pendingDeepLinkPayload = null },
                pendingNewUserMetric = pendingNewUserMetric,
                onConsumeNewUserMetric = { pendingNewUserMetric = false },
                onAuthSuccess = { isNewUser ->
                    if (isNewUser) {
                        pendingNewUserMetric = true
                    }
                    currentUser = Firebase.auth.currentUser
                    profileVersion += 1
                },
                onProfileUpdated = {
                    currentUser = Firebase.auth.currentUser
                    profileVersion += 1
                },
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun ElRedaShell(
    currentUserId: String?,
    userDisplayName: String?,
    userEmail: String?,
    userPhone: String?,
    incomingDeepLink: DeepLinkPayload?,
    onConsumeDeepLink: () -> Unit,
    pendingNewUserMetric: Boolean,
    onConsumeNewUserMetric: () -> Unit,
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onProfileUpdated: () -> Unit,
    onSignOut: () -> Unit
) {
    val sessionKey = currentUserId ?: "guest"
    val viewModel: ElRedaMainViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ElRedaMainViewModel(
                    repository = ElRedaRepository(db = db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val context = LocalContext.current
    var focusedDesignId by remember { mutableStateOf<String?>(null) }
    var focusedColorCode by remember { mutableStateOf<String?>(null) }
    var lastHandledDeepLinkKey by remember { mutableStateOf<String?>(null) }

    var pendingAdvisorPrompt by remember { mutableStateOf<String?>(null) }
    var pendingOrderService by remember { mutableStateOf<String?>(null) }
    var pendingOrderWorkType by remember { mutableStateOf<WorkType?>(null) }
    var pendingOrderFinishTier by remember { mutableStateOf<FinishingTier?>(null) }
    var pendingOrderKitchens by remember { mutableIntStateOf(1) }
    var pendingOrderBathrooms by remember { mutableIntStateOf(1) }
    var pendingOrderAreaSqm by remember { mutableStateOf<String?>(null) }
    var pendingOrderColorCode by remember { mutableStateOf<String?>(null) }
    var pendingOrderNotes by remember { mutableStateOf<String?>(null) }
    var pendingOrderDesignId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.recordVisitorEntry(context)
    }

    LaunchedEffect(pendingNewUserMetric, currentUserId) {
        if (pendingNewUserMetric && !currentUserId.isNullOrBlank()) {
            viewModel.recordNewUserRegistration(context)
            onConsumeNewUserMetric()
        }
    }

    LaunchedEffect(incomingDeepLink) {
        val payload = incomingDeepLink ?: return@LaunchedEffect
        val key = "${payload.designId}|${payload.colorCode}|${payload.shareId}|${payload.source.key}|${payload.isDeferredInstall}"
        if (key != lastHandledDeepLinkKey) {
            lastHandledDeepLinkKey = key
            viewModel.recordDeepLinkOpened(payload)
            if (!payload.designId.isNullOrBlank()) {
                focusedDesignId = payload.designId
                navController.navigate(Routes.PORTFOLIO) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                }
            } else if (!payload.colorCode.isNullOrBlank()) {
                focusedColorCode = payload.colorCode
                navController.navigate(Routes.JOTUN_COLORS) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                }
            }
        }
        onConsumeDeepLink()
    }

    val jotunColorsState by viewModel.jotunColorsState.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryState.collectAsStateWithLifecycle()
    val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
    val userLeadsState by viewModel.userLeadsState.collectAsStateWithLifecycle()
    val growthDashboardState by viewModel.growthDashboardState.collectAsStateWithLifecycle()
    val selectedFinishingTier by viewModel.selectedFinishingTier.collectAsStateWithLifecycle()
    val selectedWorkType by viewModel.selectedWorkType.collectAsStateWithLifecycle()
    val kitchensCount by viewModel.kitchensCount.collectAsStateWithLifecycle()
    val bathroomsCount by viewModel.bathroomsCount.collectAsStateWithLifecycle()
    val roomSpaces by viewModel.roomSpaces.collectAsStateWithLifecycle()
    val calculationResult by viewModel.calculationResult.collectAsStateWithLifecycle()
    val leadSubmitState by viewModel.leadSubmitState.collectAsStateWithLifecycle()
    val reviewSubmitState by viewModel.reviewSubmitState.collectAsStateWithLifecycle()
    val feedbackSubmitState by viewModel.feedbackSubmitState.collectAsStateWithLifecycle()
    val orderTrackingState by viewModel.orderTrackingState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isBotThinking by viewModel.isBotThinking.collectAsStateWithLifecycle()

    val bottomBarRoutes = setOf(
        Routes.HOME,
        Routes.CALCULATOR,
        Routes.JOTUN_COLORS,
        Routes.PORTFOLIO,
        Routes.CUSTOMER_SERVICE
    )
    val showShellChrome = currentRoute in bottomBarRoutes

    fun navigateTo(route: String) {
        if (route == Routes.SMART_ADVISOR) {
            pendingAdvisorPrompt = null
        }
        if (route == Routes.CONTACT) {
            pendingOrderService = null
            pendingOrderWorkType = null
            pendingOrderFinishTier = null
            pendingOrderKitchens = 1
            pendingOrderBathrooms = 1
            pendingOrderAreaSqm = null
            pendingOrderColorCode = null
            pendingOrderNotes = null
            pendingOrderDesignId = null
            viewModel.resetLeadSubmitState()
        }
        if (route in bottomBarRoutes) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val localDefaultPhone = remember(userPhone) {
        PhoneNumberFormatter.toLocalEditablePhone(userPhone).takeIf { it.isNotBlank() }
    }

    Scaffold(
        topBar = {
            if (showShellChrome) {
                ElRedaAppHeader(
                    isGuest = viewModel.isGuest,
                    userName = userDisplayName,
                    userPhone = userPhone,
                    onOpenAccount = { navigateTo(Routes.ACCOUNT) },
                    onNavigateRoute = ::navigateTo
                )
            }
        },
        bottomBar = {
            if (showShellChrome) {
                ElRedaBottomBar(
                    currentRoute = currentRoute,
                    onSelectRoute = ::navigateTo
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        userName = userDisplayName,
                        galleryState = galleryState,
                        reviewsState = reviewsState,
                        faqItems = viewModel.faqItems,
                        onNavigateRoute = ::navigateTo
                    )
                }

                composable(Routes.CALCULATOR) {
                    MaterialCalculatorScreen(
                        isGuest = viewModel.isGuest,
                        selectedFinishingTier = selectedFinishingTier,
                        selectedWorkType = selectedWorkType,
                        kitchensCount = kitchensCount,
                        bathroomsCount = bathroomsCount,
                        spaces = roomSpaces,
                        calculationResult = calculationResult,
                        leadSubmitState = leadSubmitState,
                        userLeadsState = userLeadsState,
                        defaultCustomerName = userDisplayName,
                        defaultPhone = localDefaultPhone,
                        onSelectFinishingTier = viewModel::selectFinishingTier,
                        onSelectWorkType = viewModel::selectWorkType,
                        onAdjustKitchensCount = viewModel::adjustKitchensCount,
                        onAdjustBathroomsCount = viewModel::adjustBathroomsCount,
                        onAdjustRoomCount = viewModel::adjustRoomCount,
                        onUpdateRoomField = viewModel::updateRoomField,
                        onSubmitLead = { name, phone, notes ->
                            val attr = InstallReferrerAttributionManager.getStoredAttribution(context)
                            viewModel.submitInspectionLead(
                                customerName = name,
                                phone = phone,
                                notes = notes,
                                attributionSource = attr.source.key,
                                referredDesignId = attr.referredDesignId
                            )
                        },
                        onDeleteLead = viewModel::deleteLead,
                        onResetSubmitState = viewModel::resetLeadSubmitState,
                        onRequestInspection = {
                            pendingOrderService = "تشطيب كامل"
                            pendingOrderWorkType = selectedWorkType
                            pendingOrderFinishTier = selectedFinishingTier
                            pendingOrderKitchens = kitchensCount
                            pendingOrderBathrooms = bathroomsCount
                            val areaRounded = calculationResult.totalPaintAreaSqm
                                .takeIf { it > 0.0 }
                                ?.roundToInt()
                                ?.toString()
                            pendingOrderAreaSqm = areaRounded
                            pendingOrderColorCode = null
                            pendingOrderDesignId = null
                            pendingOrderNotes = "طلب معاينة من حاسبة المواد (${selectedWorkType.labelAr} • مطابخ: $kitchensCount • حمامات: $bathroomsCount)"
                            viewModel.resetLeadSubmitState()
                            navController.navigate(Routes.CONTACT) { launchSingleTop = true }
                        },
                        onNavigateRoute = ::navigateTo
                    )
                }

                composable(Routes.JOTUN_COLORS) {
                    JotunCatalogScreen(
                        colorsState = jotunColorsState,
                        focusedColorCode = focusedColorCode,
                        onConsumeFocusedColor = { focusedColorCode = null },
                        onShareColorTracked = viewModel::recordDesignShared,
                        onAskAdvisorAboutColor = { color ->
                            pendingAdvisorPrompt =
                                "أريد نصيحة هندسية لاستخدام لون جوتن ${color.nameAr} كود ${color.code} في الشقة ونوع التشطيب المناسب."
                            navController.navigate(Routes.SMART_ADVISOR)
                        },
                        onRequestInspectionWithColor = { color ->
                            pendingOrderService = "دهانات جوتن"
                            pendingOrderWorkType = WorkType.PAINTS_ONLY
                            pendingOrderFinishTier = null
                            pendingOrderKitchens = 1
                            pendingOrderBathrooms = 1
                            pendingOrderAreaSqm = null
                            pendingOrderDesignId = "jotun_${color.code}"
                            pendingOrderColorCode = "Jotun ${color.code} - ${color.nameEn}"
                            pendingOrderNotes = "طلب معاينة للون ${color.nameAr} (${color.code})"
                            viewModel.recordDesignServiceRequest("jotun_${color.code}", "جوتن ${color.nameAr} (${color.code})")
                            viewModel.resetLeadSubmitState()
                            navController.navigate(Routes.CONTACT)
                        }
                    )
                }

                composable(Routes.PORTFOLIO) {
                    GalleryScreen(
                        galleryState = galleryState,
                        focusedDesignId = focusedDesignId,
                        onConsumeFocusedDesign = { focusedDesignId = null },
                        onShareRecorded = viewModel::recordDesignShared,
                        onRequestSimilarProject = { project ->
                            pendingOrderService = project.category
                            pendingOrderWorkType = WorkType.PAINTS_ONLY
                            pendingOrderFinishTier = null
                            pendingOrderKitchens = 1
                            pendingOrderBathrooms = 1
                            pendingOrderAreaSqm = null
                            pendingOrderDesignId = project.id
                            pendingOrderColorCode = project.colorCode
                            pendingOrderNotes = "طلب تنفيذ مماثل لمشروع: ${project.title} (${project.materialName})"
                            viewModel.recordDesignServiceRequest(project.id, project.title)
                            viewModel.resetLeadSubmitState()
                            navController.navigate(Routes.CONTACT)
                        }
                    )
                }

                composable(Routes.SMART_ADVISOR) {
                    SmartAdvisorScreen(
                        messages = chatMessages,
                        isBotThinking = isBotThinking,
                        initialPrompt = pendingAdvisorPrompt,
                        onSendMessage = { message ->
                            pendingAdvisorPrompt = null
                            viewModel.sendChatMessage(message)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.CUSTOMER_SERVICE) {
                    CustomerServiceScreen(
                        feedbackSubmitState = feedbackSubmitState,
                        defaultName = userDisplayName,
                        defaultPhone = localDefaultPhone,
                        onSubmitComplaint = viewModel::submitFeedback,
                        onResetFeedbackState = viewModel::resetFeedbackSubmitState,
                        onNavigateRoute = ::navigateTo
                    )
                }

                composable(Routes.GROWTH_ANALYTICS) {
                    AdminAnalyticsScreen(
                        dashboardState = growthDashboardState,
                        galleryState = galleryState,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ABOUT) {
                    AboutScreen(
                        onBack = { navController.popBackStack() },
                        onNavigateContact = { navigateTo(Routes.CONTACT) }
                    )
                }

                composable(Routes.REVIEWS) {
                    ReviewsScreen(
                        isGuest = viewModel.isGuest,
                        reviewsState = reviewsState,
                        reviewSubmitState = reviewSubmitState,
                        defaultName = userDisplayName,
                        onSubmitReview = viewModel::submitReview,
                        onResetState = viewModel::resetReviewSubmitState,
                        onRequestSignIn = { navigateTo(Routes.ACCOUNT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.FAQ) {
                    FaqScreen(
                        faqItems = viewModel.faqItems,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.FEEDBACK) {
                    FeedbackScreen(
                        isGuest = viewModel.isGuest,
                        feedbackSubmitState = feedbackSubmitState,
                        defaultName = userDisplayName,
                        defaultPhone = localDefaultPhone,
                        onSubmitFeedback = viewModel::submitFeedback,
                        onResetState = viewModel::resetFeedbackSubmitState,
                        onRequestSignIn = { navigateTo(Routes.ACCOUNT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.CONTACT) {
                    ContactScreen(
                        isGuest = viewModel.isGuest,
                        leadSubmitState = leadSubmitState,
                        defaultName = userDisplayName,
                        defaultPhone = localDefaultPhone,
                        prefillServiceType = pendingOrderService,
                        prefillWorkType = pendingOrderWorkType,
                        prefillFinishTier = pendingOrderFinishTier,
                        prefillKitchensCount = pendingOrderKitchens,
                        prefillBathroomsCount = pendingOrderBathrooms,
                        prefillAreaSqm = pendingOrderAreaSqm,
                        prefillColorCode = pendingOrderColorCode,
                        prefillNotes = pendingOrderNotes,
                        onSubmitOrder = { name, phone, address, serviceType, finishTier, workType, kitchens, bathrooms, area, colorCode, preferredDate, notes ->
                            val attr = InstallReferrerAttributionManager.getStoredAttribution(context)
                            viewModel.submitInspectionOrder(
                                customerName = name,
                                phone = phone,
                                address = address,
                                serviceType = serviceType,
                                finishTier = finishTier,
                                workType = workType,
                                kitchensCount = kitchens,
                                bathroomsCount = bathrooms,
                                areaSqm = area,
                                colorCode = colorCode,
                                preferredDate = preferredDate,
                                notes = notes,
                                attributionSource = attr.source.key,
                                referredDesignId = pendingOrderDesignId ?: attr.referredDesignId
                            )
                        },
                        onResetState = viewModel::resetLeadSubmitState,
                        onRequestSignIn = { navigateTo(Routes.ACCOUNT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.ORDER_TRACKING) {
                    OrderTrackingScreen(
                        trackingState = orderTrackingState,
                        defaultPhone = localDefaultPhone,
                        onSearchByPhone = viewModel::trackOrderByPhone,
                        onResetState = viewModel::resetOrderTrackingState,
                        onNavigateContact = { navigateTo(Routes.CONTACT) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.TERMS) {
                    TermsScreen(onBack = { navController.popBackStack() })
                }

                composable(Routes.ACCOUNT) {
                    AccountScreen(
                        isGuest = viewModel.isGuest,
                        userName = userDisplayName,
                        userEmail = userEmail,
                        userPhone = userPhone,
                        userLeadsState = userLeadsState,
                        onAuthSuccess = { isNewUser ->
                            onAuthSuccess(isNewUser)
                            navController.popBackStack()
                        },
                        onProfileUpdated = onProfileUpdated,
                        onDeleteLead = viewModel::deleteLead,
                        onNavigateOrderTracking = { navigateTo(Routes.ORDER_TRACKING) },
                        onSignOut = {
                            onSignOut()
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
