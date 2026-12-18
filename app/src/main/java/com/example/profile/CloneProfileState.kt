package com.example.profile

import android.content.Context

data class ProfileCloneTarget(
    val packageName: String,
    val appName: String,
    val installed: Boolean
)

object CloneProfileState {
    const val EXTRA_APP_PACKAGE = "com.aistudio.dialervault.extra.APP_PACKAGE"
    const val EXTRA_APP_NAME = "com.aistudio.dialervault.extra.APP_NAME"

    private const val PREFERENCES = "managed_profile_clone"
    private const val KEY_PACKAGE = "package"
    private const val KEY_NAME = "name"
    private const val KEY_INSTALLED = "installed"
    private const val KEY_PERSONAL_PACKAGES = "personal_profile_packages"

    fun saveManagedProfileTarget(context: Context, target: ProfileCloneTarget) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putString(KEY_PACKAGE, target.packageName)
            .putString(KEY_NAME, target.appName)
            .putBoolean(KEY_INSTALLED, target.installed)
            .apply()
    }

    fun getManagedProfileTarget(context: Context): ProfileCloneTarget? {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val packageName = preferences.getString(KEY_PACKAGE, null) ?: return null
        val appName = preferences.getString(KEY_NAME, packageName) ?: packageName
        return ProfileCloneTarget(
            packageName = packageName,
            appName = appName,
            installed = preferences.getBoolean(KEY_INSTALLED, false)
        )
    }

    fun registerPersonalProfileClone(context: Context, packageName: String) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val packages = preferences.getStringSet(KEY_PERSONAL_PACKAGES, emptySet()).orEmpty().toMutableSet()
        packages += packageName
        preferences.edit().putStringSet(KEY_PERSONAL_PACKAGES, packages).apply()
    }

    fun isRegisteredPersonalProfileClone(context: Context, packageName: String): Boolean =
        packageName in context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getStringSet(KEY_PERSONAL_PACKAGES, emptySet()).orEmpty()
}
