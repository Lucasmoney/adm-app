package com.admlabs.adm.feature

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.admlabs.adm.AppContainer
import com.admlabs.adm.BuildConfig
import com.admlabs.adm.core.data.*
import com.admlabs.adm.core.designsystem.PixelIconType
import com.admlabs.adm.core.notifications.AdmNotificationHelper
import com.admlabs.adm.core.updater.AppReleaseInfo
import com.admlabs.adm.core.updater.GitHubAppUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AdmViewModel(private val container: AppContainer) : ViewModel() {
    private val repo = container.repository
    val aiEngine = container.aiEngine
    val voiceSpeaker = container.voiceSpeaker

    val player: StateFlow<PlayerProfileEntity> = repo.playerFlow
        .map { it ?: PlayerProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val quests: StateFlow<List<QuestEntity>> = repo.questsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory: StateFlow<List<InventoryItemEntity>> = repo.inventoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shop: StateFlow<List<ShopItemEntity>> = repo.shopFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campaigns: StateFlow<List<CampaignEntity>> = repo.campaignsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val realRewards: StateFlow<List<RealRewardEntity>> = repo.rewardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repo.chatFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<AdmNotificationEntity>> = repo.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusSessions: StateFlow<List<FocusSessionEntity>> = repo.focusSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val integrations: StateFlow<List<IntegrationEntity>> = repo.integrationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppReleaseInfo?>(null)
    val availableUpdate: StateFlow<AppReleaseInfo?> = _availableUpdate.asStateFlow()

    private val _updateProgress = MutableStateFlow<Float?>(null)
    val updateProgress: StateFlow<Float?> = _updateProgress.asStateFlow()

    private val _checkingUpdate = MutableStateFlow(false)
    val checkingUpdate: StateFlow<Boolean> = _checkingUpdate.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean) {
        viewModelScope.launch {
            _checkingUpdate.value = true
            val rel = GitHubAppUpdater.checkLatestRelease()
            _checkingUpdate.value = false
            if (rel != null) {
                _availableUpdate.value = rel
                if (manual) showToast("Nova versão ${rel.tagName} encontrada no GitHub!")
            } else if (manual) {
                showToast("Você já está na versão mais recente (v${BuildConfig.VERSION_NAME})!")
            }
        }
    }

    fun dismissUpdate() {
        if (_updateProgress.value == null) {
            _availableUpdate.value = null
        }
    }

    fun downloadAndInstallUpdate(context: Context) {
        val rel = _availableUpdate.value ?: return
        if (_updateProgress.value != null) return
        viewModelScope.launch {
            _updateProgress.value = 0.02f
            val apkFile = GitHubAppUpdater.downloadApk(context, rel) { p ->
                _updateProgress.value = p
            }
            _updateProgress.value = null
            if (apkFile != null) {
                val permNotice = GitHubAppUpdater.installApk(context, apkFile)
                if (permNotice != null) {
                    showToast(permNotice)
                } else {
                    _availableUpdate.value = null
                }
            } else {
                showToast("Erro ao baixar atualização do GitHub. Verifique sua conexão.")
            }
        }
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _toast.value = message
            delay(3200)
            if (_toast.value == message) _toast.value = null
        }
    }

    fun login(name: String, email: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.login(name, email)
            onDone()
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }

    fun toggleQuest(quest: QuestEntity) {
        viewModelScope.launch {
            val feedback = repo.toggleQuestCompletion(quest)
            showToast(feedback)
        }
    }

    fun createQuest(quest: QuestEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.createQuest(quest)
            showToast("Quest '${quest.title}' adicionada (+${quest.xpReward} XP)!")
            onDone()
        }
    }

    fun deleteQuest(quest: QuestEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteQuest(quest)
            showToast("Quest removida.")
            onDone()
        }
    }

    fun useOrEquip(item: InventoryItemEntity) {
        viewModelScope.launch {
            showToast(repo.useOrEquipItem(item))
        }
    }

    fun buyItem(item: ShopItemEntity) {
        viewModelScope.launch {
            showToast(repo.buyShopItem(item))
        }
    }

    fun redeemReward(reward: RealRewardEntity) {
        viewModelScope.launch {
            showToast(repo.redeemRealReward(reward))
        }
    }

    fun finishFocus(questTitle: String, minutes: Int, isBoss: Boolean) {
        viewModelScope.launch {
            showToast(repo.recordFocusSession(questTitle, minutes, isBoss))
        }
    }

    fun sendChat(text: String, speakAloud: Boolean = false) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isAiTyping.value = true
            val reply = aiEngine.sendMessage(text)
            _isAiTyping.value = false
            if (speakAloud && player.value.soundEnabled) {
                voiceSpeaker.speak(reply.text)
            }
            if (reply.createdQuestTitle != null) {
                showToast("ADM criou quest: ${reply.createdQuestTitle}")
            }
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repo.clearNotifications()
            showToast("Notificações limpas.")
        }
    }

    fun triggerLiveNotification(context: Context) {
        val pending = quests.value.firstOrNull { !it.isCompleted }
        val qId = pending?.id ?: 1L
        val qTitle = pending?.title ?: "Missão Diária ADM"
        AdmNotificationHelper.showQuestReminder(context, qId, qTitle, player.value.admIntensity)
        showToast("Notificação real do ADM enviada com botões de ação!")
    }

    fun updateSettings(name: String? = null, admIntensity: Int? = null, sound: Boolean? = null, notif: Boolean? = null) {
        viewModelScope.launch {
            repo.updatePlayerSettings(name, admIntensity, sound, notif)
            showToast("Configurações salvas.")
        }
    }

    fun saveAiConfig(provider: String, apiKey: String) {
        repo.saveAiConfig(provider, apiKey, "")
        showToast("Provedor IA salvo com segurança (${aiEngine.currentModeLabel()}).")
    }

    fun toggleIntegration(item: IntegrationEntity) {
        viewModelScope.launch {
            repo.toggleIntegration(item)
        }
    }

    fun getStoredAiProvider(): String = repo.getAiProvider()
    fun getStoredAiKeyMask(): String {
        val k = repo.getAiApiKey()
        return if (k.length > 6) "${k.take(4)}••••${k.takeLast(2)}" else ""
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = AdmViewModel(container) as T
            }
    }
}

fun iconKeyToPixelType(key: String): PixelIconType = runCatching {
    PixelIconType.valueOf(key.uppercase())
}.getOrDefault(PixelIconType.POTION_XP)
