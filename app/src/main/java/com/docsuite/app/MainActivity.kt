package com.docsuite.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.docsuite.app.databinding.ActivityMainBinding
import com.docsuite.app.domain.usecase.document.OpenDocumentUseCase
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    
    private val settingsViewModel: SettingsViewModel by viewModels()

    @Inject
    lateinit var openDocumentUseCase: OpenDocumentUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        
        binding.bottomNav.setupWithNavController(navController)

        // Hide bottom nav on full-screen pages
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment, R.id.searchFragment, R.id.settingsFragment -> {
                    binding.bottomNav.show()
                }
                else -> {
                    binding.bottomNav.gone()
                }
            }
        }

        checkInitialRouting()
    }

    private fun checkInitialRouting() {
        lifecycleScope.launch {
            val isLocked = settingsViewModel.appLockEnabled.first()
            val hasOnboarded = settingsViewModel.onboardingCompleted.first()

            val startDestination = when {
                isLocked -> R.id.biometricLockFragment
                !hasOnboarded -> R.id.onboardingFragment
                else -> R.id.homeFragment
            }
            
            val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)
            navGraph.setStartDestination(startDestination)
            navController.graph = navGraph

            // After routing, handle intents
            if (startDestination == R.id.homeFragment) {
                handleIntent(intent)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            val mimeType = intent.type ?: contentResolver.getType(uri) ?: "*/*"

            lifecycleScope.launch {
                if (mimeType == "application/pdf") {
                    val result = openDocumentUseCase(uri)
                    val documentId = result.getOrNull()?.id ?: return@launch
                    val bundle = Bundle().apply { 
                        putLong("documentId", documentId) 
                        putString("documentUri", uri.toString())
                    }
                    navController.navigate(R.id.pdfViewerFragment, bundle)
                } else {
                    val bundle = Bundle().apply { putString("documentUri", uri.toString()) }
                    when {
                        mimeType.contains("word") || mimeType.contains("officedocument.wordprocessingml") -> 
                            navController.navigate(R.id.docxViewerFragment, bundle)
                        mimeType.contains("excel") || mimeType.contains("officedocument.spreadsheetml") -> 
                            navController.navigate(R.id.xlsxViewerFragment, bundle)
                        mimeType.contains("powerpoint") || mimeType.contains("officedocument.presentationml") -> 
                            navController.navigate(R.id.pptxViewerFragment, bundle)
                        mimeType.startsWith("image/") -> 
                            navController.navigate(R.id.imageViewerFragment, bundle)
                        else -> 
                            navController.navigate(R.id.textViewerFragment, bundle)
                    }
                }
            }
        }
    }
}
