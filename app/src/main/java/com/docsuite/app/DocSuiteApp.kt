package com.docsuite.app

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import dagger.hilt.android.HiltAndroidApp

/**
 * DocSuite Application class.
 * Initializes Hilt dependency injection and PDFBox resource loader.
 */
@HiltAndroidApp
class DocSuiteApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize PDFBox for Android (required before any PDFBox operations)
        PDFBoxResourceLoader.init(this)
    }
}
