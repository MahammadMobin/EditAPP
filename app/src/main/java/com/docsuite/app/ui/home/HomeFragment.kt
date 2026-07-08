package com.docsuite.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.docsuite.app.R
import com.docsuite.app.databinding.FragmentHomeBinding
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.model.DocumentType
import com.docsuite.app.ui.common.UiState
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.common.showSnackbar
import com.docsuite.app.ui.home.adapter.FileBrowserAdapter
import com.docsuite.app.ui.home.adapter.QuickToolsAdapter
import com.docsuite.app.ui.home.adapter.RecentFilesAdapter
import com.docsuite.app.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var recentAdapter: RecentFilesAdapter
    private lateinit var allFilesAdapter: FileBrowserAdapter
    private lateinit var quickToolsAdapter: QuickToolsAdapter

    // SAF file picker
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.onFileSelected(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        setupClickListeners()
        observeState()
    }

    private fun setupAdapters() {
        // Quick tools — 3-column grid
        quickToolsAdapter = QuickToolsAdapter { tool ->
            // TODO: Navigate to tool-specific fragments in Phase 2
        }
        binding.rvQuickTools.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = quickToolsAdapter
        }
        quickToolsAdapter.submitList(QuickToolsAdapter.getDefaultTools(requireContext()))

        // Recent files — horizontal scroll
        recentAdapter = RecentFilesAdapter { document ->
            navigateToViewer(document)
        }
        binding.rvRecent.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = recentAdapter
        }

        // All files — vertical list
        allFilesAdapter = FileBrowserAdapter(
            onClick = { document -> navigateToViewer(document) },
            onMoreClick = { document ->
                // TODO: Show FileOptionsBottomSheet in Phase 2
            }
        )
        binding.rvAllFiles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = allFilesAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabOpen.setOnClickListener {
            filePickerLauncher.launch(Constants.SUPPORTED_MIME_TYPES)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.recentDocuments.collectLatest { state ->
                        when (state) {
                            is UiState.Success -> {
                                binding.sectionRecent.show()
                                recentAdapter.submitList(state.data)
                            }
                            is UiState.Empty -> binding.sectionRecent.gone()
                            else -> { /* Loading/Error handled by all docs */ }
                        }
                    }
                }

                launch {
                    viewModel.allDocuments.collectLatest { state ->
                        when (state) {
                            is UiState.Success -> {
                                binding.sectionAllFiles.show()
                                binding.emptyState.gone()
                                allFilesAdapter.submitList(state.data)
                            }
                            is UiState.Empty -> {
                                binding.sectionAllFiles.gone()
                                binding.emptyState.show()
                            }
                            is UiState.Error -> {
                                binding.root.showSnackbar(state.message)
                            }
                            else -> {}
                        }
                    }
                }

                launch {
                    viewModel.openDocumentEvent.collectLatest { document ->
                        navigateToViewer(document)
                    }
                }

                launch {
                    viewModel.errorEvent.collectLatest { message ->
                        binding.root.showSnackbar(message)
                    }
                }
            }
        }
    }

    private fun navigateToViewer(document: Document) {
        when (document.type) {
            DocumentType.PDF -> {
                val bundle = Bundle().apply {
                    putLong("documentId", document.id)
                    putString("documentUri", document.uri)
                }
                findNavController().navigate(R.id.pdfViewerFragment, bundle)
            }
            else -> {
                // Other viewers will be added in Phase 3
                binding.root.showSnackbar("${document.type.displayName} viewer coming soon")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
