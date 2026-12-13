package com.admlabs.adm

import android.app.Application
import androidx.room.Room
import com.admlabs.adm.core.ai.AdmAiEngine
import com.admlabs.adm.core.data.AdmDatabase
import com.admlabs.adm.core.data.AdmRepository
import com.admlabs.adm.core.notifications.AdmNotificationHelper
import com.admlabs.adm.core.notifications.AdmVoiceSpeaker

class AppContainer(app: Application) {
    val database: AdmDatabase = Room.databaseBuilder(
        app,
        AdmDatabase::class.java,
        "adm_rpg.db"
    ).fallbackToDestructiveMigration().build()

    val repository = AdmRepository(database.admDao(), app)
    val aiEngine = AdmAiEngine(repository)
    val voiceSpeaker = AdmVoiceSpeaker(app)
}

class AdmApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AdmNotificationHelper.ensureChannel(this)
        AdmNotificationHelper.schedulePeriodicAudit(this)
    }
}
