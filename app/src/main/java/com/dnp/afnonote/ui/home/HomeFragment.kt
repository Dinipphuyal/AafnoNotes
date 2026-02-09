package com.dnp.afnonote.ui.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.dnp.afnonote.R
import com.dnp.afnonote.utils.PermissionHelper
import com.google.android.material.button.MaterialButton
import java.io.File

class HomeFragment : Fragment() {
    
    private var currentPhotoUri: Uri? = null
    private val capturedImages = mutableListOf<String>()

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Image already added to list in openCamera()
            if (capturedImages.isNotEmpty()) {
                openImagePreview(fromCamera = true)
            }
        } else {
            // Remove the path if capture was cancelled
            if (capturedImages.isNotEmpty()) {
                capturedImages.removeAt(capturedImages.size - 1)
            }
        }
    }


    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.clipData?.let { clipData ->
                for (i in 0 until clipData.itemCount) {
                    val uri = clipData.getItemAt(i).uri
                    val path = getRealPathFromUri(uri)
                    if (path != null) capturedImages.add(path)
                }
            } ?: result.data?.data?.let { uri ->
                val path = getRealPathFromUri(uri)
                if (path != null) capturedImages.add(path)
            }

            if (capturedImages.isNotEmpty()) {
                openImagePreview(fromCamera = false)
            }
        }
    }


    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                importPdfFile(uri)
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Check storage permission on start
        checkStoragePermission()
        
        view.findViewById<MaterialButton>(R.id.btn_capture_photo).setOnClickListener {
            if (PermissionHelper.checkCameraPermission(requireActivity())) {
                openCamera()
            } else {
                PermissionHelper.requestCameraPermission(requireActivity())
            }
        }
        
        view.findViewById<MaterialButton>(R.id.btn_import_images).setOnClickListener {
            if (PermissionHelper.checkStoragePermission(requireActivity())) {
                openGallery()
            } else {
                PermissionHelper.requestStoragePermission(requireActivity())
            }
        }
        
        view.findViewById<MaterialButton>(R.id.btn_import_pdf).setOnClickListener {
            if (PermissionHelper.checkStoragePermission(requireActivity())) {
                openPdfPicker()
            } else {
                PermissionHelper.requestStoragePermission(requireActivity())
            }
        }
        
        view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fab_settings)?.setOnClickListener {
            val intent = Intent(requireContext(), com.dnp.afnonote.ui.settings.SettingsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun checkStoragePermission() {
        if (!PermissionHelper.checkStoragePermission(requireActivity())) {
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Storage Permission Required")
                .setMessage("This app needs access to your storage to save PDFs to the Downloads folder. Please grant the permission.")
                .setPositiveButton("Grant") { _, _ ->
                    PermissionHelper.requestStoragePermission(requireActivity())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    
    private fun openCamera() {
        val photoFile = File(requireContext().cacheDir, "photo_${System.currentTimeMillis()}.jpg")
        currentPhotoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )
        
        // Store the actual file path, not URI path
        capturedImages.add(photoFile.absolutePath)
        
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri)
        }
        cameraLauncher.launch(intent)
    }
    
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        galleryLauncher.launch(intent)
    }

    private fun openImagePreview(fromCamera: Boolean = false) {
        val intent = Intent(requireContext(), com.dnp.afnonote.ui.pdf.ImagePreviewActivity::class.java).apply {
            putStringArrayListExtra("IMAGE_PATHS", ArrayList(capturedImages))
            putExtra("FROM_CAMERA", fromCamera)
        }
        startActivity(intent)
        capturedImages.clear()
    }


    private fun getRealPathFromUri(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().cacheDir, "temp_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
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
            
            // Show folder selection dialog
            showFolderSelectionForImport(uri, fileName)
        } catch (e: Exception) {
            Toast.makeText(context, "Error importing PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun getFileNameFromUri(uri: Uri): String? {
        var fileName: String? = null
        requireContext().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }
    
    private fun showFolderSelectionForImport(uri: Uri, fileName: String) {
        val database = com.dnp.afnonote.data.database.AppDatabase.getInstance(requireContext())
        val folders = database.getAllFolders()
        
        if (folders.isEmpty()) {
            showCreateFolderDialogForImport(uri, fileName)
            return
        }
        
        val folderNames = folders.map { it.name }.toTypedArray()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Folder")
            .setItems(folderNames) { _, which ->
                savePdfToFolder(uri, fileName, folders[which])
            }
            .setNeutralButton("New Folder") { _, _ ->
                showCreateFolderDialogForImport(uri, fileName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showCreateFolderDialogForImport(uri: Uri, fileName: String) {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Folder Name"
        }
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Create Folder")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val folderName = input.text.toString().trim()
                if (folderName.isNotEmpty()) {
                    val database = com.dnp.afnonote.data.database.AppDatabase.getInstance(requireContext())
                    val folder = com.dnp.afnonote.data.model.Folder(name = folderName)
                    val folderId = database.insertFolder(folder)
                    savePdfToFolder(uri, fileName, folder.copy(id = folderId))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun savePdfToFolder(uri: Uri, fileName: String, folder: com.dnp.afnonote.data.model.Folder) {
        try {
            // Save to Downloads folder instead of app data folder
            val pdfDir = File(android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS), "AfnoNote/${folder.name}")
            if (!pdfDir.exists()) {
                pdfDir.mkdirs()
            }
            
            val pdfFile = File(pdfDir, fileName)
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                pdfFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            val database = com.dnp.afnonote.data.database.AppDatabase.getInstance(requireContext())
            val pdfName = fileName.removeSuffix(".pdf")
            val pdf = com.dnp.afnonote.data.model.PdfFile(
                name = pdfName,
                folderId = folder.id,
                filePath = pdfFile.absolutePath
            )
            database.insertPdf(pdf)
            
            Toast.makeText(context, "PDF saved to Downloads/AfnoNote/${folder.name}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
