package com.yape.securedocs.presentation

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.yape.securedocs.presentation.ui.theme.SecureDocsTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.biometric.BiometricManager


import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private var isBiometricEnabled by mutableStateOf(false)

    private var screenCaptureCallback: Any? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Prevent screenshots and screen recording
        window.setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, android.view.WindowManager.LayoutParams.FLAG_SECURE)
        
        installSplashScreen()
        checkBiometricStatus()

        // Register callback for screenshot detection (Android 14+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback = android.app.Activity.ScreenCaptureCallback {
                runOnUiThread {
                    android.widget.Toast.makeText(this, "Las capturas de pantalla no están permitidas por seguridad", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            screenCaptureCallback = callback
            registerScreenCaptureCallback(mainExecutor, callback)
        }

        setContent {
            SecureDocsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SecureDocsApp(
                        isBiometricEnabled = isBiometricEnabled,
                        onOpenSettings = { openBiometricSettings() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkBiometricStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            (screenCaptureCallback as? android.app.Activity.ScreenCaptureCallback)?.let {
                unregisterScreenCaptureCallback(it)
            }
        }
    }

    private fun checkBiometricStatus() {
        val biometricManager = BiometricManager.from(this)
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        isBiometricEnabled = canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun openBiometricSettings() {

        val intent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, 
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
        startActivity(intent)
    }
}

@Composable
fun SecureDocsApp(isBiometricEnabled: Boolean, onOpenSettings: () -> Unit) {
    if (isBiometricEnabled) {
        SecureDocsNavHost()
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "debe activar la auth por biometrico para usar la app",
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(onClick = onOpenSettings) {
                Text(text = "ir a settings")
            }
        }
    }
}

