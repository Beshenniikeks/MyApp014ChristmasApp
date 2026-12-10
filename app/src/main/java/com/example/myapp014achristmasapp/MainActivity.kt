package com.example.myapp014achristmasapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.myapp014achristmasapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Odsazení obsahu od status baru a navigační lišty systému
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        // Nastavíme Toolbar jako ActionBar
        setSupportActionBar(binding.toolbar)

        // Hlavní obrazovky (u nich se v Toolbaru nezobrazí šipka zpět)
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.countdownFragment,
                R.id.treeFragment,
                R.id.wishlistFragment,
            )
        )

        // Propojení Toolbaru a Bottom Navigation s NavControllerem
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)
    }

    // Reakce na šipku zpět v Toolbaru (např. z obrazovky Upravit přání)
    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp()
    }

    // Přepnutí záložky dolní lišty – volá se z fragmentů (např. tlačítka na Odpočtu)
    fun openTab(menuItemId: Int) {
        binding.bottomNav.selectedItemId = menuItemId
    }
}
