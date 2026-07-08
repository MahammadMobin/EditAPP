package com.docsuite.app.ui.viewer.xlsx

import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream

/**
 * XLSX viewer — parses Excel spreadsheets using Apache POI and renders
 * them as a scrollable grid of native Android Views.
 *
 * Features:
 * - Sheet tabs for multi-sheet workbooks
 * - Header row highlighted with bold styling
 * - Horizontal + vertical scroll for large sheets
 * - Cell value formatting (string, number, boolean, formula result)
 */
@AndroidEntryPoint
class XlsxViewerFragment : Fragment() {

    private var sheets = mutableListOf<SheetData>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_xlsx_viewer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val tabLayout = view.findViewById<TabLayout>(R.id.tab_layout)
        val scrollView = view.findViewById<HorizontalScrollView>(R.id.h_scroll)
        val tableLayout = view.findViewById<TableLayout>(R.id.table_layout)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val tvError = view.findViewById<TextView>(R.id.tv_error)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val uriString = arguments?.getString("documentUri") ?: return
        val uri = Uri.parse(uriString)
        toolbar.title = uri.lastPathSegment ?: getString(R.string.xlsx_viewer)

        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open file")

                sheets = withContext(Dispatchers.IO) { parseXlsx(inputStream) }.toMutableList()
                progress.gone()

                if (sheets.isEmpty()) {
                    tvError.text = getString(R.string.xlsx_empty)
                    tvError.show()
                    return@launch
                }

                // Setup sheet tabs
                for (sheet in sheets) {
                    tabLayout.addTab(tabLayout.newTab().setText(sheet.name))
                }
                tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                    override fun onTabSelected(tab: TabLayout.Tab) {
                        renderSheet(tableLayout, sheets[tab.position])
                    }
                    override fun onTabUnselected(tab: TabLayout.Tab) {}
                    override fun onTabReselected(tab: TabLayout.Tab) {}
                })

                // Render first sheet
                renderSheet(tableLayout, sheets[0])

            } catch (e: Exception) {
                progress.gone()
                tvError.text = e.message ?: getString(R.string.error_generic)
                tvError.show()
            }
        }
    }

    private fun renderSheet(tableLayout: TableLayout, sheet: SheetData) {
        tableLayout.removeAllViews()

        for ((rowIdx, row) in sheet.rows.withIndex()) {
            val tableRow = TableRow(requireContext())

            for (cell in row) {
                val tv = TextView(requireContext()).apply {
                    text = cell
                    setPadding(24, 16, 24, 16)
                    textSize = 13f
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    maxLines = 3
                    minWidth = 200
                    setTextIsSelectable(true)
                    setBackgroundResource(R.drawable.cell_border)

                    if (rowIdx == 0) {
                        setTypeface(null, Typeface.BOLD)
                        textSize = 14f
                    }
                }
                tableRow.addView(tv)
            }

            tableLayout.addView(tableRow)
        }
    }

    private fun parseXlsx(inputStream: InputStream): List<SheetData> {
        val workbook = WorkbookFactory.create(inputStream)
        val result = mutableListOf<SheetData>()

        for (i in 0 until workbook.numberOfSheets) {
            val sheet = workbook.getSheetAt(i)
            val rows = mutableListOf<List<String>>()

            // Determine max columns
            var maxCols = 0
            for (row in sheet) {
                maxCols = maxOf(maxCols, row.lastCellNum.toInt())
            }

            for (row in sheet) {
                val cells = mutableListOf<String>()
                for (j in 0 until maxCols) {
                    val cell = row.getCell(j)
                    val value = when (cell?.cellType) {
                        CellType.STRING -> cell.stringCellValue
                        CellType.NUMERIC -> {
                            val num = cell.numericCellValue
                            if (num == num.toLong().toDouble()) num.toLong().toString()
                            else "%.2f".format(num)
                        }
                        CellType.BOOLEAN -> cell.booleanCellValue.toString()
                        CellType.FORMULA -> try { cell.stringCellValue } catch (_: Exception) {
                            try { cell.numericCellValue.toString() } catch (_: Exception) { "#ERR" }
                        }
                        else -> ""
                    }
                    cells.add(value)
                }
                rows.add(cells)
            }

            result.add(SheetData(sheet.sheetName, rows))
        }

        workbook.close()
        inputStream.close()
        return result
    }

    data class SheetData(val name: String, val rows: List<List<String>>)
}
