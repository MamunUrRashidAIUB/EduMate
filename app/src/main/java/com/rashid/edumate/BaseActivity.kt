package com.rashid.edumate

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rashid.edumate.utils.AuthManager

abstract class BaseActivity : AppCompatActivity() {
    
    protected lateinit var authManager: AuthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize AuthManager
        authManager = AuthManager(this)
        
        // Check authentication state
        checkAuthenticationState()
    }
    
    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        // Setup bottom navigation after content view is set
        setupBottomNavigation()
    }
    
    private fun checkAuthenticationState() {
        // If user is not logged in, redirect to login
        if (!authManager.isUserLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
    }
    
    protected open fun setupBottomNavigation() {
        val scannerButton = findViewById<ImageView>(R.id.scannerButton)
        val homeButton = findViewById<ImageView>(R.id.homeButton)
        val communityButton = findViewById<ImageView>(R.id.communityButton)
        
        // Check if bottom navigation exists in this layout
        if (scannerButton == null || homeButton == null || communityButton == null) {
            return
        }
        
        scannerButton.setOnClickListener {
            // TODO: Implement scanner screen
            Toast.makeText(this, "Scanner feature coming soon!", Toast.LENGTH_SHORT).show()
        }
        
        homeButton.setOnClickListener {
            // Navigate to home if not already there
            if (this::class.java != home::class.java) {
                val intent = Intent(this, home::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "You're already on Home", Toast.LENGTH_SHORT).show()
            }
        }
        
        communityButton.setOnClickListener {
            // TODO: Implement community screen
            Toast.makeText(this, "Community feature coming soon!", Toast.LENGTH_SHORT).show()
        }
        
        // Highlight current screen
        highlightCurrentScreen()
    }
    
    protected open fun highlightCurrentScreen() {
        val homeButton = findViewById<ImageView>(R.id.homeButton)
        
        // Only highlight home button on home activity
        if (this::class.java == home::class.java) {
            homeButton?.imageTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#E2F163")
            )
        }
    }
}