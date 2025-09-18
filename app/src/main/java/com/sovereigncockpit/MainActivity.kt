// File: app/src/main/java/com/sovereigncockpit/MainActivity.kt
package com.sovereigncockpit

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.sovereigncockpit.service.SystemMonitorService
import com.sovereigncockpit.ui.nav.AppNavigation
import com.sovereigncockpit.ui.theme.SovereignCockpitTheme
import com.sovereigncockpit.viewmodel.CockpitViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val REQUEST_OVERLAY_PERMISSION = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request overlay permission if not granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
        } else {
            // Permission already granted or not needed, start service
            startSovereignServices()
        }

        setContent {
            SovereignCockpitTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SovereignCockpitApp()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                startSovereignServices()
            } else {
                // Handle case where permission is denied
                // Optionally show a message to the user that floating features are unavailable
            }
        }
    }

    private fun startSovereignServices() {
        val serviceIntent = Intent(this, SystemMonitorService::class.java)
        startService(serviceIntent)
        // SystemMonitorService itself will handle starting FloatingChatService if permission allows.
    }
}

@Composable
fun SovereignCockpitApp(cockpitViewModel: CockpitViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    //AppNavigation(navController = navController, cockpitViewModel = cockpitViewModel)
}
