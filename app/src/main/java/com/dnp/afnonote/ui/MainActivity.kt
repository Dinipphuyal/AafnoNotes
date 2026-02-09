package com.dnp.afnonote.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.dnp.afnonote.R
import com.dnp.afnonote.ui.ai.AiChatActivity
import com.dnp.afnonote.ui.folders.FoldersFragment
import com.dnp.afnonote.ui.home.HomeFragment
import com.dnp.afnonote.ui.memos.MemosFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        
        // Load home fragment by default
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_ai_chat -> {
                    // Open AI Chat as a separate activity
                    startActivity(Intent(this, AiChatActivity::class.java))
                    false // Don't change selection
                }
                R.id.nav_folders -> {
                    loadFragment(FoldersFragment())
                    true
                }
                R.id.nav_memos -> {
                    loadFragment(MemosFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
