package com.dnp.afnonote.ui.memos

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.Memo
import com.dnp.afnonote.ui.memos.DrawingActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MemosFragment : Fragment() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: MemoAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_memos, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        database = AppDatabase.getInstance(requireContext())
        
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_memos)
        adapter = MemoAdapter(
            onMemoClick = { memo ->
                showEditMemoDialog(memo)
            },
            onMemoDelete = { memo ->
                database.deleteMemo(memo.id)
                loadMemos()
                Toast.makeText(context, "Memo deleted", Toast.LENGTH_SHORT).show()
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        
        view.findViewById<FloatingActionButton>(R.id.fab_add_memo).setOnClickListener {
            showCreateMemoDialog()
        }
        
        view.findViewById<FloatingActionButton>(R.id.fab_add_drawing).setOnClickListener {
            val intent = Intent(requireContext(), DrawingActivity::class.java)
            startActivity(intent)
        }
        
        loadMemos()
    }
    
    override fun onResume() {
        super.onResume()
        loadMemos()
    }
    
    private fun loadMemos() {
        val memos = database.getAllMemos()
        adapter.submitList(memos)
    }
    
    private fun showCreateMemoDialog() {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        
        val titleInput = EditText(context).apply {
            hint = getString(R.string.memo_title)
        }
        
        val contentInput = EditText(context).apply {
            hint = getString(R.string.memo_content)
            minLines = 3
        }
        
        val highlightLabel = TextView(context).apply {
            text = "Highlight Color:"
            setPadding(0, 20, 0, 10)
        }
        
        val highlightSpinner = android.widget.Spinner(context)
        val colors = arrayOf("No Highlight", "Yellow", "Green", "Blue", "Pink")
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, colors)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        highlightSpinner.adapter = adapter
        
        layout.addView(titleInput)
        layout.addView(contentInput)
        layout.addView(highlightLabel)
        layout.addView(highlightSpinner)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Create Memo")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                val highlightColor = when (highlightSpinner.selectedItemPosition) {
                    1 -> "#FFEB3B"
                    2 -> "#8BC34A"
                    3 -> "#03A9F4"
                    4 -> "#E91E63"
                    else -> null
                }
                
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val memo = Memo(title = title, content = content, highlightColor = highlightColor)
                    database.insertMemo(memo)
                    loadMemos()
                    Toast.makeText(context, "Memo saved", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showEditMemoDialog(memo: Memo) {
        // Check if this is a drawing memo
        if (memo.content.startsWith("[Drawing:") && memo.content.endsWith("]")) {
            showDrawingOptionsDialog(memo)
            return
        }
        
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        
        val titleInput = EditText(context).apply {
            hint = getString(R.string.memo_title)
            setText(memo.title)
        }
        
        val contentInput = EditText(context).apply {
            hint = getString(R.string.memo_content)
            setText(memo.content)
            minLines = 3
        }
        
        val highlightLabel = TextView(context).apply {
            text = "Highlight Color:"
            setPadding(0, 20, 0, 10)
        }
        
        val highlightSpinner = android.widget.Spinner(context)
        val colors = arrayOf("No Highlight", "Yellow", "Green", "Blue", "Pink")
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, colors)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        highlightSpinner.adapter = adapter
        
        // Set current highlight
        val currentPosition = when (memo.highlightColor) {
            "#FFEB3B" -> 1
            "#8BC34A" -> 2
            "#03A9F4" -> 3
            "#E91E63" -> 4
            else -> 0
        }
        highlightSpinner.setSelection(currentPosition)
        
        layout.addView(titleInput)
        layout.addView(contentInput)
        layout.addView(highlightLabel)
        layout.addView(highlightSpinner)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Memo")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                val highlightColor = when (highlightSpinner.selectedItemPosition) {
                    1 -> "#FFEB3B"
                    2 -> "#8BC34A"
                    3 -> "#03A9F4"
                    4 -> "#E91E63"
                    else -> null
                }
                
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val updatedMemo = memo.copy(title = title, content = content, highlightColor = highlightColor)
                    database.updateMemo(updatedMemo)
                    loadMemos()
                    Toast.makeText(context, "Memo updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNeutralButton("Export to PDF") { _, _ ->
                exportMemoToPdf(memo)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDrawingOptionsDialog(memo: Memo) {
        val options = arrayOf("View Drawing", "Export to PDF", "Edit Title")
        
        AlertDialog.Builder(requireContext())
            .setTitle(memo.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> viewDrawing(memo)
                    1 -> exportMemoToPdf(memo)
                    2 -> editDrawingTitle(memo)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun viewDrawing(memo: Memo) {
        val drawingPath = memo.content.substring(10, memo.content.length - 1)
        val drawingFile = File(drawingPath)
        
        if (drawingFile.exists()) {
            val intent = Intent(requireContext(), DrawingActivity::class.java).apply {
                putExtra("DRAWING_PATH", drawingPath)
                putExtra("MEMO_ID", memo.id)
                putExtra("MEMO_TITLE", memo.title)
            }
            startActivity(intent)
        } else {
            Toast.makeText(context, "Drawing file not found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun editDrawingTitle(memo: Memo) {
        val input = EditText(context).apply {
            setText(memo.title)
            hint = "Drawing Title"
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Title")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val newTitle = input.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    val updatedMemo = memo.copy(title = newTitle)
                    database.updateMemo(updatedMemo)
                    loadMemos()
                    Toast.makeText(context, "Title updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun exportMemoToPdf(memo: Memo) {
        Toast.makeText(context, "Exporting to PDF...", Toast.LENGTH_SHORT).show()
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val pdfDir = File(android.os.Environment.getExternalStoragePublicDirectory(
                    android.os.Environment.DIRECTORY_DOWNLOADS), "AfnoNote/Memos")
                if (!pdfDir.exists()) {
                    pdfDir.mkdirs()
                }
                
                val pdfFile = File(pdfDir, "${memo.title.replace(" ", "_")}.pdf")
                val pdfGenerator = com.dnp.afnonote.utils.PdfGenerator(requireContext())
                
                val success = if (memo.content.startsWith("[Drawing:")) {
                    // Export drawing as PDF
                    val drawingPath = memo.content.substring(10, memo.content.length - 1)
                    pdfGenerator.createPdfFromImages(listOf(drawingPath), pdfFile.absolutePath)
                } else {
                    // Export text as PDF
                    val text = "${memo.title}\n\n${memo.content}"
                    pdfGenerator.createPdfFromText(text, pdfFile.absolutePath)
                }
                
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(
                            context,
                            "PDF saved to Downloads/AfnoNote/Memos",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(context, "Failed to create PDF", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
