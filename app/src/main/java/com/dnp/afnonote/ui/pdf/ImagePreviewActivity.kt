package com.dnp.afnonote.ui.pdf

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.Folder
import com.dnp.afnonote.data.model.PdfFile
import com.dnp.afnonote.utils.ImageProcessor
import com.dnp.afnonote.utils.PdfGenerator
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*


class ImagePreviewActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: ImagePreviewAdapter
    private lateinit var progressBar: ProgressBar
    private val imagePaths = mutableListOf<String>()
    private var currentPhotoPath: String? = null

    private val captureMoreLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                // Add new image to existing list
                imagePaths.add(path)

                // Refresh the adapter
                adapter.notifyItemInserted(imagePaths.size - 1)

                Toast.makeText(this, "Image added! Total: ${imagePaths.size}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_preview)
        
        database = AppDatabase.getInstance(this)
        progressBar = findViewById(R.id.progress_bar)
        
        // Get image paths from intent
        intent.getStringArrayListExtra("IMAGE_PATHS")?.let {
            imagePaths.addAll(it)
        }
        
        val recyclerView = findViewById<RecyclerView>(R.id.rv_images)
        adapter = ImagePreviewAdapter(
            images = imagePaths,
            onDeleteClick = { position ->
                imagePaths.removeAt(position)
                adapter.updateImages(imagePaths)
                if (imagePaths.isEmpty()) {
                    finish()
                }
            }
        )
        
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter
        
        findViewById<MaterialButton>(R.id.btn_create_pdf).setOnClickListener {
            showScanEffectDialog()
        }
        findViewById<MaterialButton>(R.id.btn_capture_more).setOnClickListener {
            captureMoreImages()
        }

        val fromCamera = intent.getBooleanExtra("FROM_CAMERA", false)
        if (fromCamera) {
            findViewById<MaterialButton>(R.id.btn_capture_more).visibility = View.VISIBLE
        }

        findViewById<MaterialButton>(R.id.btn_cancel).setOnClickListener {
            finish()
        }
    }
    
    private fun showScanEffectDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_scan_option, null)
        val checkBox = dialogView.findViewById<CheckBox>(R.id.checkbox_scan_effect)
        
        AlertDialog.Builder(this)
            .setTitle("Create PDF")
            .setMessage("Apply scan effect to make images look like scanned documents?")
            .setView(dialogView)
            .setPositiveButton("Continue") { _, _ ->
                val applyScanEffect = checkBox.isChecked
                showFolderSelectionDialog(applyScanEffect)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showFolderSelectionDialog(applyScanEffect: Boolean) {
        val folders = database.getAllFolders()
        
        if (folders.isEmpty()) {
            showCreateFolderDialog(applyScanEffect)
            return
        }
        
        val folderNames = folders.map { it.name }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Select Folder")
            .setItems(folderNames) { _, which ->
                showPdfNameDialog(folders[which], applyScanEffect)
            }
            .setNeutralButton("New Folder") { _, _ ->
                showCreateFolderDialog(applyScanEffect)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showCreateFolderDialog(applyScanEffect: Boolean) {
        val input = EditText(this).apply {
            hint = "Folder Name"
        }
        
        AlertDialog.Builder(this)
            .setTitle("Create Folder")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val folderName = input.text.toString().trim()
                if (folderName.isNotEmpty()) {
                    val folder = Folder(name = folderName)
                    val folderId = database.insertFolder(folder)
                    showPdfNameDialog(folder.copy(id = folderId), applyScanEffect)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showPdfNameDialog(folder: Folder, applyScanEffect: Boolean) {
        val input = EditText(this).apply {
            hint = "PDF Name"
            setText("Notes_${System.currentTimeMillis()}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("PDF Name")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val pdfName = input.text.toString().trim()
                if (pdfName.isNotEmpty()) {
                    createPdf(folder, pdfName, applyScanEffect)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun captureMoreImages() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            val photoFile = createImageFile()
            currentPhotoPath = photoFile.absolutePath

            val photoURI = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile
            )

            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            captureMoreLauncher.launch(intent)
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun createPdf(folder: Folder, pdfName: String, applyScanEffect: Boolean) {
        if (imagePaths.isEmpty()) {
            Toast.makeText(this, "No images to create PDF", Toast.LENGTH_SHORT).show()
            return
        }
        
        progressBar.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Process images if scan effect is enabled
                val finalImagePaths = if (applyScanEffect) {
                    val scanDir = File(cacheDir, "scanned")
                    ImageProcessor.applyScanEffectToImages(imagePaths, scanDir)
                } else {
                    imagePaths
                }
                
                // Save to Downloads folder instead of app data folder
                val pdfDir = File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "AfnoNote/${folder.name}")
                if (!pdfDir.exists()) {
                    pdfDir.mkdirs()
                }
                
                val pdfFile = File(pdfDir, "$pdfName.pdf")
                val pdfGenerator = PdfGenerator(this@ImagePreviewActivity)
                
                // Log for debugging
                android.util.Log.d("ImagePreview", "Creating PDF with ${finalImagePaths.size} images")
                finalImagePaths.forEach { path ->
                    android.util.Log.d("ImagePreview", "Image path: $path, exists: ${File(path).exists()}")
                }
                
                val success = pdfGenerator.createPdfFromImages(finalImagePaths, pdfFile.absolutePath)
                
                // Clean up scanned images if they were created
                if (applyScanEffect) {
                    finalImagePaths.forEach { File(it).delete() }
                }
                
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    
                    if (success) {
                        val pdf = PdfFile(
                            name = pdfName,
                            folderId = folder.id,
                            filePath = pdfFile.absolutePath
                        )
                        database.insertPdf(pdf)
                        
                        val effectText = if (applyScanEffect) " with scan effect" else ""
                        Toast.makeText(
                            this@ImagePreviewActivity,
                            "PDF saved to Downloads/AfnoNote/${folder.name}$effectText",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@ImagePreviewActivity,
                            "Failed to create PDF. Check logs for details.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@ImagePreviewActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
