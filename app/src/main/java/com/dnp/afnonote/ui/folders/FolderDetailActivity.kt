package com.dnp.afnonote.ui.folders

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.PdfFile
import com.dnp.afnonote.ui.pdf.PdfViewerActivity
import com.dnp.afnonote.utils.PermissionHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File

class FolderDetailActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: PdfAdapter
    private var folderId: Long = -1
    private var folderName: String = ""
    
    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                importPdfFile(uri)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_folder_detail)
        
        database = AppDatabase.getInstance(this)
        
        folderId = intent.getLongExtra("FOLDER_ID", -1)
        folderName = intent.getStringExtra("FOLDER_NAME") ?: "Folder"
        
        findViewById<TextView>(R.id.tv_folder_name).text = folderName
        
        val recyclerView = findViewById<RecyclerView>(R.id.rv_pdfs)
        adapter = PdfAdapter(
            onPdfClick = { pdf ->
                val intent = Intent(this, PdfViewerActivity::class.java).apply {
                    putExtra("PDF_PATH", pdf.filePath)
                    putExtra("PDF_NAME", pdf.name)
                }
                startActivity(intent)
            },
            onPdfDelete = { pdf ->
                database.deletePdf(pdf.id)
                loadPdfs()
                Toast.makeText(this, "PDF deleted", Toast.LENGTH_SHORT).show()
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        
        findViewById<FloatingActionButton>(R.id.fab_import_pdf).setOnClickListener {
            if (PermissionHelper.checkStoragePermission(this)) {
                openPdfPicker()
            } else {
                PermissionHelper.requestStoragePermission(this)
            }
        }
        
        loadPdfs()
    }
    
    override fun onResume() {
        super.onResume()
        loadPdfs()
    }
    
    private fun loadPdfs() {
        val pdfs = database.getPdfsByFolder(folderId)
        adapter.submitList(pdfs)
    }
    
    private fun openPdfPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "application/pdf"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        pdfPickerLauncher.launch(intent)
    }
    
    private fun importPdfFile(uri: Uri) {
        try {
            val fileName = getFileNameFromUri(uri) ?: "imported_${System.currentTimeMillis()}.pdf"
            showPdfNameDialog(uri, fileName)
        } catch (e: Exception) {
            Toast.makeText(this, "Error importing PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun getFileNameFromUri(uri: Uri): String? {
        var fileName: String? = null
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }
    
    private fun showPdfNameDialog(uri: Uri, defaultName: String) {
        val input = EditText(this).apply {
            hint = "PDF Name"
            setText(defaultName.removeSuffix(".pdf"))
        }
        
        AlertDialog.Builder(this)
            .setTitle("Name PDF")
            .setView(input)
            .setPositiveButton("Import") { _, _ ->
                val pdfName = input.text.toString().trim()
                if (pdfName.isNotEmpty()) {
                    savePdfToFolder(uri, pdfName)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun savePdfToFolder(uri: Uri, pdfName: String) {
        try {
            // Check permission before saving
            if (!PermissionHelper.checkStoragePermission(this)) {
                Toast.makeText(this, "Storage permission required", Toast.LENGTH_SHORT).show()
                PermissionHelper.requestStoragePermission(this)
                return
            }
            
            // Save to Downloads folder instead of app data folder
            val pdfDir = File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS), "AfnoNote/$folderName")
            if (!pdfDir.exists()) {
                pdfDir.mkdirs()
            }
            
            val pdfFile = File(pdfDir, "$pdfName.pdf")
            contentResolver.openInputStream(uri)?.use { input ->
                pdfFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            val pdf = PdfFile(
                name = pdfName,
                folderId = folderId,
                filePath = pdfFile.absolutePath
            )
            database.insertPdf(pdf)
            
            Toast.makeText(this, "PDF saved to Downloads/AfnoNote/$folderName", Toast.LENGTH_SHORT).show()
            loadPdfs()
        } catch (e: Exception) {
            Toast.makeText(this, "Error saving PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
