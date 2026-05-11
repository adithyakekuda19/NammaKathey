package com.mindmatrix.nammakathey.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.databinding.ActivityMainBinding
import com.mindmatrix.nammakathey.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val host = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        binding.bottomNav.setupWithNavController(host.navController)

        // Header language toggle
        viewModel.isKannada.observe(this) { kn ->
            binding.btnLangToggle.text = if (kn) "EN" else "ಕನ್ನಡ"
            // Update title language as well
            binding.toolbarTitle.text =
                if (kn) getString(R.string.app_name_kn) else getString(R.string.app_name)
        }
        binding.btnLangToggle.setOnClickListener { viewModel.toggleLanguage() }
    }
}
