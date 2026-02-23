package com.neo.assistant.executor

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.neo.assistant.voice.ResponseTemplates
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * NavigationController — handles maps and location queries.
 *
 * Uses Google Maps intents for navigation and location display.
 */
@Singleton
class NavigationController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun navigateTo(place: String): ActionExecutor.ExecutionResult {
        return try {
            val uri = Uri.parse("google.navigation:q=${Uri.encode(place)}&mode=d")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.google.android.apps.maps")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "$place ka raasta dikhaa raha hoon")
        } catch (e: Exception) {
            try {
                val webUri = Uri.parse("https://www.google.com/maps/search/${Uri.encode(place)}")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
                ActionExecutor.ExecutionResult(true, "$place search kar raha hoon maps par")
            } catch (e2: Exception) {
                ActionExecutor.ExecutionResult(false, "Maps nahi khul paya")
            }
        }
    }

    fun whereAmI(): ActionExecutor.ExecutionResult {
        return try {
            val uri = Uri.parse("geo:0,0?q=my+location")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.google.android.apps.maps")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionExecutor.ExecutionResult(true, "Aapki location dikhaa raha hoon maps par")
        } catch (e: Exception) {
            ActionExecutor.ExecutionResult(false, "Location nahi mil paya")
        }
    }
}
