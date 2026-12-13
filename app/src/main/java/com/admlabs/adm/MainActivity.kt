package com.admlabs.adm

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.admlabs.adm.core.designsystem.*
import com.admlabs.adm.feature.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AdmApplication).container
        setContent {
            AdmTheme {
                AdmAppRoot(container)
            }
        }
    }
}

@Composable
fun AdmAppRoot(container: AppContainer) {
    val vm: AdmViewModel = viewModel(factory = AdmViewModel.factory(container))
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "splash"

    val player by vm.player.collectAsStateWithLifecycle()
    val quests by vm.quests.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val shop by vm.shop.collectAsStateWithLifecycle()
    val campaigns by vm.campaigns.collectAsStateWithLifecycle()
    val rewards by vm.realRewards.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val focusSessions by vm.focusSessions.collectAsStateWithLifecycle()
    val integrations by vm.integrations.collectAsStateWithLifecycle()
    val toast by vm.toast.collectAsStateWithLifecycle()
    val isAiTyping by vm.isAiTyping.collectAsStateWithLifecycle()
    val availableUpdate by vm.availableUpdate.collectAsStateWithLifecycle()
    val updateProgress by vm.updateProgress.collectAsStateWithLifecycle()
    val checkingUpdate by vm.checkingUpdate.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var activeFocusTitle by remember { mutableStateOf("Estudar Kotlin") }
    var activeFocusMinutes by remember { mutableIntStateOf(25) }

    val showBottomBar = currentRoute !in setOf("splash", "login")

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.triggerLiveNotification(context)
        else vm.showToast("Permissão de notificação negada nas configurações do Android.")
    }

    fun triggerSafeNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) vm.triggerLiveNotification(context)
            else notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.triggerLiveNotification(context)
        }
    }

    fun nav(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    AdmStarryBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar) {
                    AdmBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("splash") {
                        SplashScreen(onFinished = {
                            val target = if (player.isLoggedIn) "home" else "login"
                            navController.navigate(target) {
                                popUpTo("splash") { inclusive = true }
                            }
                        })
                    }
                    composable("login") {
                        LoginScreen(onLoginSuccess = { name, email ->
                            vm.login(name, email) {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        })
                    }
                    composable("home") {
                        HomeLobbyScreen(
                            player = player,
                            quests = quests,
                            unreadNotifs = notifications.count { !it.isRead },
                            onNavigate = ::nav,
                            onToggleQuest = vm::toggleQuest,
                            onOpenQuestDetail = { id -> nav("quest_detail/$id") }
                        )
                    }
                    composable("quests") {
                        QuestBoardScreen(
                            quests = quests,
                            onToggleQuest = vm::toggleQuest,
                            onOpenDetail = { id -> nav("quest_detail/$id") },
                            onCreateQuest = { nav("create_quest") },
                            onOpenNotifications = { nav("notifications") },
                            onOpenCampaigns = { nav("campaigns") }
                        )
                    }
                    composable("calendar") {
                        CalendarScreen(
                            quests = quests,
                            onToggleQuest = vm::toggleQuest,
                            onCreateQuest = { nav("create_quest") }
                        )
                    }
                    composable("more") {
                        MoreHubScreen(player = player, onNavigate = ::nav)
                    }
                    composable("inventory") {
                        InventoryScreen(items = inventory, onUseOrEquip = vm::useOrEquip)
                    }
                    composable("shop") {
                        ShopScreen(
                            player = player,
                            items = shop,
                            onBuy = vm::buyItem,
                            onOpenRewards = { nav("rewards") }
                        )
                    }
                    composable("assistant") {
                        AssistantHubScreen(
                            modeLabel = vm.aiEngine.currentModeLabel(),
                            onQuickAction = { prompt, speakBack ->
                                vm.sendChat(prompt, speakAloud = speakBack)
                                nav("chat")
                            },
                            onOpenChat = { nav("chat") },
                            onVoiceError = { msg -> vm.showToast(msg) }
                        )
                    }
                    composable("chat") {
                        ChatAdmScreen(
                            messages = chatMessages,
                            isTyping = isAiTyping,
                            modeLabel = vm.aiEngine.currentModeLabel(),
                            onSend = vm::sendChat,
                            onVoiceError = { msg -> vm.showToast(msg) }
                        )
                    }
                    composable("stats") {
                        StatsScreen(player = player, quests = quests, focusSessions = focusSessions)
                    }
                    composable("settings") {
                        SettingsScreen(
                            player = player,
                            aiModeLabel = vm.aiEngine.currentModeLabel(),
                            storedKeyMask = vm.getStoredAiKeyMask(),
                            onOpenProfile = { nav("profile") },
                            onOpenIntegrations = { nav("integrations") },
                            onUpdateSettings = vm::updateSettings,
                            onSaveAiConfig = vm::saveAiConfig,
                            onTestNotification = ::triggerSafeNotification,
                            onCheckUpdates = { vm.checkForUpdates(manual = true) },
                            appVersionLabel = if (checkingUpdate) "Verificando GitHub..." else "v${BuildConfig.VERSION_NAME} • ${BuildConfig.GITHUB_REPO}",
                            onLogout = {
                                vm.logout {
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                }
                            }
                        )
                    }
                    composable("notifications") {
                        NotificationsScreen(
                            notifications = notifications,
                            onClearAll = vm::clearNotifications,
                            onTriggerTest = ::triggerSafeNotification
                        )
                    }
                    composable(
                        route = "quest_detail/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.LongType })
                    ) { entry ->
                        val qid = entry.arguments?.getLong("id") ?: -1L
                        val quest = quests.firstOrNull { it.id == qid }
                        QuestDetailScreen(
                            quest = quest,
                            onBack = { navController.popBackStack() },
                            onStartFocus = { q ->
                                activeFocusTitle = q.title
                                activeFocusMinutes = q.durationMinutes
                                nav("focus")
                            },
                            onToggleComplete = vm::toggleQuest,
                            onDelete = { q -> vm.deleteQuest(q) { navController.popBackStack() } }
                        )
                    }
                    composable("create_quest") {
                        CreateQuestScreen(
                            onAutoOrganize = { raw -> vm.aiEngine.autoOrganizeDraft(raw) },
                            onCreate = { q -> vm.createQuest(q) { navController.popBackStack() } },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("focus") {
                        FocusBossScreen(
                            questTitle = activeFocusTitle,
                            initialMinutes = activeFocusMinutes,
                            onFinishSession = { title, mins, isBoss ->
                                vm.finishFocus(title, mins, isBoss)
                                nav("home")
                            }
                        )
                    }
                    composable("profile") {
                        CharacterProfileScreen(
                            player = player,
                            onOpenInventory = { nav("inventory") },
                            onOpenShop = { nav("shop") }
                        )
                    }
                    composable("campaigns") {
                        CampaignsScreen(
                            campaigns = campaigns,
                            onStartBoss = { bossTitle ->
                                activeFocusTitle = bossTitle
                                activeFocusMinutes = 25
                                nav("focus")
                            }
                        )
                    }
                    composable("rewards") {
                        RealRewardsScreen(player = player, rewards = rewards, onRedeem = vm::redeemReward)
                    }
                    composable("seasons") {
                        SeasonsBattlePassScreen(player = player)
                    }
                    composable("integrations") {
                        IntegrationsHubScreen(integrations = integrations, onToggle = vm::toggleIntegration)
                    }
                }

                // Auto-Update OTA Modal when newer GitHub Release exists
                availableUpdate?.let { rel ->
                    AlertDialog(
                        onDismissRequest = { vm.dismissUpdate() },
                        containerColor = AdmColors.Card,
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PixelIcon(PixelIconType.CROWN, size = 28.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Nova Versão ${rel.tagName}!",
                                    color = AdmColors.Gold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Uma atualização do ADM foi publicada no GitHub (v${BuildConfig.VERSION_NAME} → ${rel.tagName}).",
                                    color = AdmColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = rel.notes.take(360),
                                    color = AdmColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                                updateProgress?.let { p ->
                                    Column {
                                        Text(
                                            text = "Baixando APK: ${(p * 100).toInt()}%",
                                            color = AdmColors.Cyan,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        AdmXpBar(
                                            progress = p,
                                            modifier = Modifier.fillMaxWidth(),
                                            height = 9.dp,
                                            brush = AdmColors.CyanGradient
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            AdmGradientButton(
                                text = if (updateProgress != null) "Baixando..." else "Baixar e Atualizar",
                                onClick = { vm.downloadAndInstallUpdate(context) },
                                enabled = updateProgress == null
                            )
                        },
                        dismissButton = {
                            if (updateProgress == null) {
                                TextButton(onClick = { vm.dismissUpdate() }) {
                                    Text("Depois", color = AdmColors.TextMuted)
                                }
                            }
                        }
                    )
                }

                // Floating Toast Banner
                AnimatedVisibility(
                    visible = toast != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 60.dp, start = 16.dp, end = 16.dp)
                ) {
                    toast?.let { msg ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(AdmColors.SurfaceElevated.copy(alpha = 0.96f))
                                .border(1.2.dp, AdmColors.Gold, RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(msg, color = AdmColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
