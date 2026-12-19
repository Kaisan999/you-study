package com.ka17aan.youstudy.service

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository

class ApexDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        StudyRepository.uninstallProtectionEnabled = true
        StudyPrefs.saveStats(context)
        Toast.makeText(context, "Uninstall Protection enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return "ApexStudy Uninstall Protection is active to keep your study focus intact."
    }

    override fun onDisabled(context: Context, intent: Intent) {
        StudyRepository.uninstallProtectionEnabled = false
        StudyPrefs.saveStats(context)
        Toast.makeText(context, "Uninstall Protection disabled", Toast.LENGTH_SHORT).show()
    }
}
