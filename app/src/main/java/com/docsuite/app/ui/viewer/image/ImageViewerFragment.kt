package com.docsuite.app.ui.viewer.image

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * Image viewer with Glide loading — supports JPG, PNG, WebP, BMP, GIF.
 * Uses fit-center scaling with Glide's automatic memory/disk caching.
 */
@AndroidEntryPoint
class ImageViewerFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_image_viewer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val imageView = view.findViewById<ImageView>(R.id.iv_image)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val tvError = view.findViewById<TextView>(R.id.tv_error)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val uriString = arguments?.getString("documentUri") ?: return
        val uri = Uri.parse(uriString)
        toolbar.title = uri.lastPathSegment ?: "Image"

        try {
            Glide.with(this)
                .load(uri)
                .fitCenter()
                .into(imageView)
            progress.gone()
        } catch (e: Exception) {
            progress.gone()
            tvError.text = e.message
            tvError.show()
        }
    }
}
