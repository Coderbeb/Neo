package com.neo.assistant.executor

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.neo.assistant.utils.Constants
import com.neo.assistant.utils.LevenshteinDistance
import com.neo.assistant.utils.SoundexAlgorithm
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AppController — manages app launching with fuzzy search.
 *
 * Builds an in-memory index of all installed apps at startup.
 * 5-strategy search: exact → partial → fuzzy → phonetic → alias.
 */
@Singleton
class AppController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // App index: lowercase name → package name
    private val appIndex = mutableMapOf<String, String>()

    init {
        buildAppIndex()
    }

    private fun buildAppIndex() {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        for (app in apps) {
            val name = app.loadLabel(pm).toString().lowercase()
            val pkg = app.activityInfo.packageName
            appIndex[name] = pkg
        }
        // Add known aliases
        appIndex.putAll(Constants.TRAINED_APP_PACKAGES)
    }

    fun openApp(appName: String): ActionExecutor.ExecutionResult {
        val packageName = resolveApp(appName.lowercase())
            ?: return ActionExecutor.ExecutionResult(false,
                ResponseTemplates.format(ResponseTemplates.APP_NOT_FOUND_HI, "app" to appName))

        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                ActionExecutor.ExecutionResult(true,
                    ResponseTemplates.format(ResponseTemplates.OPENING_APP_HI, "app" to appName))
            } else {
                ActionExecutor.ExecutionResult(false,
                    ResponseTemplates.format(ResponseTemplates.APP_NOT_FOUND_HI, "app" to appName))
            }
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "$appName khulne mein error aaya")
        }
    }

    fun closeApp(appName: String): ActionExecutor.ExecutionResult {
        // Close by going home
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return ActionExecutor.ExecutionResult(true, "$appName band kar diya hai")
    }

    fun listApps(): ActionExecutor.ExecutionResult {
        val topApps = appIndex.keys.take(10).joinToString(", ")
        return ActionExecutor.ExecutionResult(true, "Installed apps: $topApps")
    }

    /**
     * 5-strategy app resolution.
     */
    private fun resolveApp(query: String): String? {
        // 1. Check alias table
        Constants.APP_ALIASES[query]?.let { return it }
        Constants.TRAINED_APP_PACKAGES[query]?.let { return it }

        // 2. Exact match
        appIndex[query]?.let { return it }

        // 3. Partial match (contains)
        for ((name, pkg) in appIndex) {
            if (name.contains(query) || query.contains(name)) return pkg
        }

        // 4. Fuzzy match (Levenshtein)
        var bestPkg: String? = null
        var bestSim = 0f
        for ((name, pkg) in appIndex) {
            val sim = LevenshteinDistance.similarity(query, name)
            if (sim > bestSim && sim >= 0.70f) {
                bestSim = sim
                bestPkg = pkg
            }
        }
        if (bestPkg != null) return bestPkg

        // 5. Phonetic match (Soundex)
        val phoneticMatches = SoundexAlgorithm.findPhoneticMatches(query, appIndex.keys)
        if (phoneticMatches.isNotEmpty()) {
            return appIndex[phoneticMatches[0]]
        }

        return null
    }
}
