package com.example.cmu_tp_8210187.utils

import android.content.Context

object AppConfig {
    fun getApiKey(context: Context): String {
        val applicationInfo = context.packageManager.getApplicationInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_META_DATA
        )
        return applicationInfo.metaData.getString("com.google.android.geo.API_KEY") ?: ""
    }
}
