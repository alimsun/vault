package com.example.profile

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

class VaultDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)

        val admin = ComponentName(context, VaultDeviceAdminReceiver::class.java)
        val devicePolicyManager = context.getSystemService(DevicePolicyManager::class.java)
        devicePolicyManager.setProfileName(admin, "Dialer Vault")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            devicePolicyManager.setCrossProfilePackages(admin, setOf(context.packageName))
        }
        devicePolicyManager.setProfileEnabled(admin)

        val extras = intent.getBundleExtra(DevicePolicyManager.EXTRA_PROVISIONING_ADMIN_EXTRAS_BUNDLE)
        val packageName = extras?.getString(CloneProfileState.EXTRA_APP_PACKAGE) ?: return
        val appName = extras.getString(CloneProfileState.EXTRA_APP_NAME) ?: packageName
        val installed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                devicePolicyManager.installExistingPackage(admin, packageName)
            } catch (_: IllegalArgumentException) {
                false
            } catch (_: SecurityException) {
                false
            }
        } else {
            false
        }

        CloneProfileState.saveManagedProfileTarget(
            context,
            ProfileCloneTarget(packageName, appName, installed)
        )
    }
}
