package com.example.connective

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.connective.databinding.ActivityMainBinding
import com.example.connective.services.MyForegroundService
import com.google.firebase.FirebaseApp
import androidx.navigation.ui.setupWithNavController
import com.example.connective.util.NotificationDebugger


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase if not already initialized
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        // Firebase Test
        Log.d("FirebaseTest", "Firebase Initialized: " + FirebaseApp.getInstance().name)

        // Debug and fix notifications (this will run once when app starts)
        NotificationDebugger.debugAllNotifications()
        NotificationDebugger.fixMissingPostImages()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup NavController
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        val navController = navHostFragment?.navController

        if (navController != null) {
            // Setup with NavController
            binding.bottomNavigation.setupWithNavController(navController)

            // Override item selection only for Add Post
            binding.bottomNavigation.setOnItemSelectedListener { item ->
                if (item.itemId == R.id.addPostFragment) {
                    // 🚀 Open AddPostActivity instead of navigating
                    val intent = Intent(this, AddPostActivity::class.java)
                    startActivity(intent)
                    false // don't select the Add Post item in nav
                } else {
                    // Let Navigation handle other items
                    NavigationUI.onNavDestinationSelected(item, navController)
                    true
                }
            }
        }

        // 🚀 Start Foreground Service Automatically
        startForegroundService()
    }

    private fun startForegroundService() {
        val serviceIntent = Intent(this, MyForegroundService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }
}
