package com.docsuite.app.ui.pdf.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.pdf.viewer.PdfTextHelper
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.InputStream

/**
 * Fragment for searching text within a PDF document.
 * Shows results with page number and context snippets.
 */
@AndroidEntryPoint
class PdfSearchFragment : Fragment() {

    private var inputStreamProvider: (() -> InputStream?)? = null
    var onResultClicked: ((pageIndex: Int) -> Unit)? = null

    private lateinit var etSearch: EditText
    private lateinit var rvResults: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var progress: ProgressBar
    private lateinit var toolbar: MaterialToolbar

    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = inflater.inflate(R.layout.fragment_pdf_search, container, false)
        etSearch = root.findViewById(R.id.et_search)
        rvResults = root.findViewById(R.id.rv_results)
        tvEmpty = root.findViewById(R.id.tv_empty)
        progress = root.findViewById(R.id.progress)
        toolbar = root.findViewById(R.id.toolbar)
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rvResults.layoutManager = LinearLayoutManager(requireContext())

        etSearch.addTextChangedListener {
            val query = it?.toString() ?: ""
            performSearch(query)
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.text.toString())
                true
            } else false
        }

        etSearch.requestFocus()
    }

    fun setInputStreamProvider(provider: () -> InputStream?) {
        inputStreamProvider = provider
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        if (query.length < 2) {
            rvResults.adapter = null
            tvEmpty.gone()
            return
        }

        searchJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(400) // Debounce
            progress.show()
            tvEmpty.gone()

            val inputStream = inputStreamProvider?.invoke()
            if (inputStream == null) {
                progress.gone()
                tvEmpty.text = getString(R.string.error_generic)
                tvEmpty.show()
                return@launch
            }

            val results = PdfTextHelper.searchInDocument(inputStream, query)
            progress.gone()

            if (results.isEmpty()) {
                tvEmpty.text = getString(R.string.search_no_results)
                tvEmpty.show()
                rvResults.adapter = null
            } else {
                tvEmpty.gone()
                rvResults.adapter = SearchResultsAdapter(results) { result ->
                    onResultClicked?.invoke(result.pageIndex)
                }
            }
        }
    }
}
