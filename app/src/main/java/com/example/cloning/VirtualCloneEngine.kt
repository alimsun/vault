package com.example.cloning

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.niunaijun.blackbox.BlackBoxCore

object VirtualCloneEngine {
    @Volatile
    var initializationError: String? = null

    suspend fun install(context: Context, packageName: String, userId: Int) = withContext(Dispatchers.IO) {
        initializationError?.let {
            throw IllegalStateException("Virtualization engine failed to initialize: $it")
        }

        val applicationInfo = context.packageManager.getApplicationInfo(packageName, 0)
        val splitPaths = applicationInfo.splitSourceDirs.orEmpty()
        val installSource = if (splitPaths.isEmpty()) {
            File(applicationInfo.sourceDir)
        } else {
            createApksBundle(context, applicationInfo.sourceDir, splitPaths)
        }
        try {
            val result = BlackBoxCore.get().installPackageAsUser(installSource, userId)
            if (!result.success) {
                throw IllegalStateException(result.msg ?: "Could not install $packageName in the virtual space")
            }
            if (!BlackBoxCore.get().isInstalled(packageName, userId)) {
                throw IllegalStateException("The app was not registered in the virtual space")
            }
        } catch (error: Exception) {
            if (installSource.extension == "apks" && !installSource.delete()) {
                error.addSuppressed(IllegalStateException("Could not remove temporary app installation archive"))
            }
            throw error
        }
        if (installSource.extension == "apks" && !installSource.delete()) {
            throw IllegalStateException("Could not remove temporary app installation archive")
        }
    }

    fun launch(packageName: String, userId: Int): Boolean {
        initializationError?.let {
            throw IllegalStateException("Virtualization engine failed to initialize: $it")
        }
        return BlackBoxCore.get().launchApk(packageName, userId)
    }

    suspend fun uninstall(packageName: String, userId: Int) = withContext(Dispatchers.IO) {
        BlackBoxCore.get().uninstallPackageAsUser(packageName, userId)
        if (BlackBoxCore.get().isInstalled(packageName, userId)) {
            throw IllegalStateException("Could not remove $packageName from the virtual space")
        }
        if (userId > 0) {
            BlackBoxCore.get().deleteUser(userId)
        }
    }

    private fun createApksBundle(context: Context, baseApkPath: String, splitApkPaths: Array<out String>): File {
        val bundle = File.createTempFile("virtual-app-", ".apks", context.cacheDir)
        try {
            ZipOutputStream(FileOutputStream(bundle)).use { output ->
                addApkToBundle(output, File(baseApkPath), "base.apk")
                splitApkPaths.forEach { splitPath ->
                    val splitApk = File(splitPath)
                    addApkToBundle(output, splitApk, splitApk.name)
                }
            }
        } catch (error: Exception) {
            if (!bundle.delete() && bundle.exists()) {
                error.addSuppressed(IllegalStateException("Could not remove incomplete app installation archive"))
            }
            throw error
        }
        return bundle
    }

    private fun addApkToBundle(output: ZipOutputStream, apk: File, entryName: String) {
        if (!apk.isFile) {
            throw IllegalStateException("App installation file is missing: ${apk.name}")
        }
        output.putNextEntry(ZipEntry(entryName))
        apk.inputStream().use { input -> input.copyTo(output) }
        output.closeEntry()
    }
}
