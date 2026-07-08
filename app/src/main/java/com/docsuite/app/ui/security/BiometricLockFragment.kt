package com.docsuite.app.ui.security

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.docsuite.app.R
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint

/**
 * Biometric authentication screen shown when app lock is enabled.
 * Supports fingerprint, face, and iris authentication.
 */
@AndroidEntryPoint
class BiometricLockFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_biometric_lock, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnUnlock = view.findViewById<MaterialButton>(R.id.btn_unlock)
        val tvStatus = view.findViewById<TextView>(R.id.tv_status)

        val biometricManager = BiometricManager.from(requireContext())
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                showBiometricPrompt()
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                tvStatus.text = getString(R.string.biometric_not_available)
                navigateToHome() // Skip lock on devices without biometric
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                tvStatus.text = getString(R.string.biometric_not_enrolled)
                navigateToHome()
            }
            else -> {
                tvStatus.text = getString(R.string.biometric_error)
            }
        }

        btnUnlock.setOnClickListener { showBiometricPrompt() }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(requireContext())
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                navigateToHome()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                view?.findViewById<TextView>(R.id.tv_status)?.text = errString
            }

            override fun onAuthenticationFailed() {
                view?.findViewById<TextView>(R.id.tv_status)?.text = getString(R.string.biometric_failed)
            }
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_title))
            .setSubtitle(getString(R.string.biometric_subtitle))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        BiometricPrompt(this, executor, callback).authenticate(promptInfo)
    }

    private fun navigateToHome() {
        findNavController().navigate(R.id.homeFragment)
    }
}
