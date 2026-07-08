package com.docsuite.app.ui.common

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import java.io.File

/**
 * Extension functions for Views, used throughout the UI layer.
 */

fun View.show() { isVisible = true }
fun View.hide() { isVisible = false }
fun View.gone() { visibility = View.GONE }

fun View.showSnackbar(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun View.showSnackbar(message: String, actionText: String, action: () -> Unit) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        .setAction(actionText) { action() }
        .show()
}

fun ImageView.loadThumbnail(path: String?) {
    if (path != null && File(path).exists()) {
        Glide.with(this)
            .load(File(path))
            .centerCrop()
            .into(this)
    } else {
        setImageResource(android.R.color.transparent)
    }
}

fun TextView.setTextOrHide(text: String?) {
    if (text.isNullOrBlank()) {
        gone()
    } else {
        this.text = text
        show()
    }
}
