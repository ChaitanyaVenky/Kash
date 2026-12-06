package com.example

import android.app.Application
import com.example.data.FinanceRepository
import com.example.data.KashDatabase
import com.example.security.ClipboardSecurityHelper
import com.example.security.KeystoreVaultManager
import com.example.security.VaultSecretStore
import com.example.worker.LowBalanceCheckWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Application) {
    val secretStore: VaultSecretStore = KeystoreVaultManager(context)
    val database: KashDatabase = KashDatabase.getInstance(context, secretStore)
    val repository: FinanceRepository = FinanceRepository(database, secretStore)
    val clipboardHelper: ClipboardSecurityHelper = ClipboardSecurityHelper(context)
}

class KashApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        LowBalanceCheckWorker.ensureNotificationChannel(this)
        LowBalanceCheckWorker.scheduleDailyCheck(this)

        appScope.launch {
            container.repository.processPendingQueue()
        }
    }
}
