package com.debtledger.app

import android.app.Application
import com.debtledger.app.data.prefs.PrefsStore
import com.debtledger.app.data.repository.SettingsRepository
import com.debtledger.app.data.usecase.SeedDefaultsUseCase
import com.debtledger.app.util.CrashReporter
import com.debtledger.app.work.Notifier
import com.debtledger.app.work.Scheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltAndroidApp
class DebtLedgerApp : Application() {
    @Inject lateinit var seedDefaults: SeedDefaultsUseCase
    @Inject lateinit var settingsRepo: SettingsRepository
    @Inject lateinit var prefs: PrefsStore

    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
        runCatching { Notifier.createChannels(this) }.onFailure { CrashReporter.record(this, it) }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                seedDefaults()
                Scheduler.syncBackup(this@DebtLedgerApp, settingsRepo.getBackup())
                Scheduler.syncNotifications(this@DebtLedgerApp, prefs.notif.first())
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Throwable) {
                CrashReporter.record(this@DebtLedgerApp, e)
            }
        }
    }
}
