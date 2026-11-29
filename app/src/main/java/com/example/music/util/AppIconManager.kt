package com.example.music.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

object AppIconManager {
    private const val TAG = "AppIconManager"
    private const val DEFAULT_ALIAS = "com.example.music.MainActivityDefault"
    private const val VIPERR_ALIAS = "com.example.music.MainActivityViperr"

    fun updateAppIcon(context: Context, exclusiveTheme: Int) {
        val pm = context.packageManager
        val defaultComponent = ComponentName(context.packageName, "${context.packageName}.MainActivityDefault")
        val viperrComponent = ComponentName(context.packageName, "${context.packageName}.MainActivityViperr")
        val isViperr = (exclusiveTheme == 1)

        val desiredDefault = if (isViperr) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }

        val desiredViperr = if (isViperr) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }

        try {
            if (pm.getComponentEnabledSetting(defaultComponent) != desiredDefault) {
                pm.setComponentEnabledSetting(defaultComponent, desiredDefault, PackageManager.DONT_KILL_APP)
            }
            if (pm.getComponentEnabledSetting(viperrComponent) != desiredViperr) {
                pm.setComponentEnabledSetting(viperrComponent, desiredViperr, PackageManager.DONT_KILL_APP)
            }
            Log.d(TAG, "App icon updated: isViperr=$isViperr")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update app icon", e)
        }
    }
}
