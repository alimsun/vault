package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.cloning.VirtualCloneEngine
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration

class VaultApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        try {
            val core = BlackBoxCore.get()
            core.onBeforeMainApplicationAttach(this, base)
            core.doAttachBaseContext(
                base,
                object : ClientConfiguration() {
                    override fun getHostPackageName(): String = base.packageName

                    override fun isEnableDaemonService(): Boolean = false

                    override fun isUseVpnNetwork(): Boolean = false

                    override fun isDisableFlagSecure(): Boolean = false
                }
            )
            core.onAfterMainApplicationAttach(this, base)
        } catch (error: Exception) {
            Log.e(TAG, "Virtual app engine initialization failed", error)
            VirtualCloneEngine.initializationError = error.message ?: error.javaClass.simpleName
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (VirtualCloneEngine.initializationError != null) return
        try {
            BlackBoxCore.get().doCreate()
        } catch (error: Exception) {
            Log.e(TAG, "Virtual app engine initialization failed", error)
            VirtualCloneEngine.initializationError = error.message ?: error.javaClass.simpleName
        }
    }

    private companion object {
        const val TAG = "VaultApplication"
    }
}
