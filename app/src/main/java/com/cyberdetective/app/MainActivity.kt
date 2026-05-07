package com.cyberdetective.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.cyberdetective.app.data.model.CyraMessages
import com.cyberdetective.app.ui.cyra.CyraDialogFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)

        val fabCyra = findViewById<FloatingActionButton>(R.id.fabCyra)
        fabCyra.setOnClickListener {
            val dialog = CyraDialogFragment()
            dialog.show(supportFragmentManager, "cyra_dialog")
        }

        // Hide bottom nav and FAB during mission screens
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.nav_mission_story, R.id.nav_mission_clues,
                R.id.nav_mission_questions, R.id.nav_mission_result -> {
                    bottomNav.visibility = View.GONE
                    fabCyra.visibility = View.GONE
                }
                else -> {
                    bottomNav.visibility = View.VISIBLE
                    fabCyra.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}