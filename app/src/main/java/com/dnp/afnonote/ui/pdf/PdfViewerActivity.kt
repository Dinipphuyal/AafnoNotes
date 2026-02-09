package com.dnp.afnonote.ui.pdf

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.ui.ai.AiChatActivity
import com.dnp.afnonote.utils.PdfGenerator
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import java.io.FileOutputStream


class PdfViewerActivity : AppCompatActivity() {
    
    private lateinit var rvPdfPages: RecyclerView
    private lateinit var tvPdfTitle: TextView
    private lateinit var tvPageInfo: TextView
    private lateinit var tvZoomLevel: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnZoomIn: ImageButton
    private lateinit var btnZoomOut: ImageButton
    private lateinit var btnAddImages: ImageButton
    
    private var pdfRenderer: PdfRenderer? = null
    private var currentZoom = 1.0f
    private val pages = mutableListOf<Bitmap>()
    private var currentPdfPath: String? = null
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            addImagesToPdf(uris)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_viewer)
        
        initViews()
        
        val pdfPath = intent.getStringExtra("PDF_PATH")
        val pdfName = intent.getStringExtra("PDF_NAME")
        
        currentPdfPath = pdfPath
        tvPdfTitle.text = pdfName ?: "PDF Document"
        
        if (pdfPath != null) {
            loadPdf(pdfPath)
        } else {
            Toast.makeText(this, "PDF path not found", Toast.LENGTH_SHORT).show()
            finish()
        }
        
        setupClickListeners()
    }
    
    private fun initViews() {
        rvPdfPages = findViewById(R.id.rv_pdf_pages)
        tvPdfTitle = findViewById(R.id.tv_pdf_title)
        tvPageInfo = findViewById(R.id.tv_page_info)
        tvZoomLevel = findViewById(R.id.tv_zoom_level)
        progressBar = findViewById(R.id.progress_bar)
        btnZoomIn = findViewById(R.id.btn_zoom_in)
        btnZoomOut = findViewById(R.id.btn_zoom_out)
        btnAddImages = findViewById(R.id.btn_add_images)
        
        rvPdfPages.layoutManager = LinearLayoutManager(this)
        
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }
    }
    
    private fun loadPdf(pdfPath: String) {
        val file = File(pdfPath)
        if (!file.exists()) {
            Toast.makeText(this, "PDF file not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        progressBar.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val fileDescriptor = ParcelFileDescriptor.open(
                    file,
                    ParcelFileDescriptor.MODE_READ_ONLY
                )
                pdfRenderer = PdfRenderer(fileDescriptor)
                
                val pageCount = pdfRenderer?.pageCount ?: 0
                pages.clear()
                
                for (i in 0 until pageCount) {
                    val page = pdfRenderer?.openPage(i)
                    page?.let {
                        val bitmap = Bitmap.createBitmap(
                            (it.width * currentZoom).toInt(),
                            (it.height * currentZoom).toInt(),
                            Bitmap.Config.ARGB_8888
                        )
                        it.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        pages.add(bitmap)
                        it.close()
                    }
                }
                
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    tvPageInfo.text = "$pageCount pages"
                    updateZoomLevel()

                    val adapter = PdfPageAdapter(pages) { pageIndex ->
                        deletePage(pageIndex)
                    }
                    rvPdfPages.adapter = adapter

                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@PdfViewerActivity,
                        "Error loading PDF: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        btnZoomIn.setOnClickListener {
            if (currentZoom < 3.0f) {
                currentZoom += 0.25f
                reloadPdf()
            }
        }
        
        btnZoomOut.setOnClickListener {
            if (currentZoom > 0.5f) {
                currentZoom -= 0.25f
                reloadPdf()
            }
        }
        
        btnAddImages.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
    }
    private fun deletePage(pageIndex: Int) {
        if (pages.size <= 1) {
            Toast.makeText(this, "Cannot delete the last page", Toast.LENGTH_SHORT).show()
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Delete Page")
            .setMessage("Are you sure you want to delete page ${pageIndex + 1}?")
            .setPositiveButton("Delete") { _, _ ->
                // Remove page from list
                pages.removeAt(pageIndex)

                // Update adapter
                rvPdfPages.adapter?.notifyItemRemoved(pageIndex)
                rvPdfPages.adapter?.notifyItemRangeChanged(pageIndex, pages.size)

                // Update page info
                tvPageInfo.text = "${pages.size} pages"

                // Save updated PDF
                saveUpdatedPdf()

                Toast.makeText(this, "Page deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveUpdatedPdf() {
        val pdfPath = currentPdfPath ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Save all remaining pages as new PDF
                val tempImages = mutableListOf<String>()

                pages.forEachIndexed { index, bitmap ->
                    val tempFile = File(cacheDir, "temp_page_$index.jpg")
                    FileOutputStream(tempFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                    tempImages.add(tempFile.absolutePath)
                }

                // Regenerate PDF with remaining pages
                val pdfGenerator = PdfGenerator(this@PdfViewerActivity)
                pdfGenerator.createPdfFromImages(tempImages, pdfPath)

                // Clean up temp files
                tempImages.forEach { File(it).delete() }

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@PdfViewerActivity,
                        "PDF updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@PdfViewerActivity,
                        "Error updating PDF: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun addImagesToPdf(uris: List<Uri>) {
        progressBar.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Copy images to temporary files
                val tempImagePaths = mutableListOf<String>()
                uris.forEach { uri ->
                    val tempFile = File(cacheDir, "temp_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input ->
                        tempFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    tempImagePaths.add(tempFile.absolutePath)
                }
                
                // Append images to PDF
                val pdfGenerator = PdfGenerator(this@PdfViewerActivity)
                val success = currentPdfPath?.let { pdfGenerator.appendImagesToPdf(it, tempImagePaths) } ?: false
                
                // Clean up temp files
                tempImagePaths.forEach { File(it).delete() }
                
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (success) {
                        Toast.makeText(
                            this@PdfViewerActivity,
                            "${uris.size} image(s) added to PDF",
                            Toast.LENGTH_SHORT
                        ).show()
                        // Reload the PDF to show new pages
                        currentPdfPath?.let { loadPdf(it) }
                    } else {
                        Toast.makeText(
                            this@PdfViewerActivity,
                            "Failed to add images to PDF",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@PdfViewerActivity,
                        "Error adding images: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    private fun reloadPdf() {
        val pdfPath = intent.getStringExtra("PDF_PATH")
        if (pdfPath != null) {
            loadPdf(pdfPath)
        }
    }
    
    private fun updateZoomLevel() {
        val zoomPercent = (currentZoom * 100).toInt()
        tvZoomLevel.text = "$zoomPercent%"
    }
    
    private fun extractTextAndGetAiHelp(pageIndex: Int, bitmap: Bitmap) {
        progressBar.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Use OCR to extract text from the PDF page
                val extractedText = extractTextFromBitmap(bitmap)
                
                if (extractedText.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        progressBar.visibility = View.GONE
                        Toast.makeText(
                            this@PdfViewerActivity,
                            "No text found on page ${pageIndex + 1}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }
                
                // Call AI with extracted text
                val response = callTextAI(extractedText, pageIndex)
                
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    
                    // Open AI Chat with the response
                    val intent = Intent(this@PdfViewerActivity, AiChatActivity::class.java).apply {
                        putExtra("INITIAL_MESSAGE", "📄 **Page ${pageIndex + 1} Analysis**\n\n**Extracted Text:**\n$extractedText\n\n**AI Analysis:**\n$response")
                    }
                    startActivity(intent)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@PdfViewerActivity,
                        "Error analyzing page: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    private suspend fun extractTextFromBitmap(bitmap: Bitmap): String = suspendCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val extractedText = visionText.text
                continuation.resume(extractedText)
            }
            .addOnFailureListener { e ->
                continuation.resumeWithException(e)
            }
    }
    
    private fun callTextAI(extractedText: String, pageIndex: Int): String {
        val apiKey = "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"
        val apiUrl = "https://openrouter.ai/api/v1/chat/completions"
        
        val prompt = """
            I extracted the following text from page ${pageIndex + 1} of a PDF document:
            
            "$extractedText"
            
            Please analyze this content and:
            1. Summarize the main points
            2. If there are math problems, solve them step by step
            3. If there are questions, provide answers
            4. Explain any complex concepts in simple terms
            5. Provide helpful insights or additional context
        """.trimIndent()
        
        val jsonBody = JSONObject().apply {
            put("model", "arcee-ai/trinity-large-preview:free")
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
        }
        
        val requestBody = jsonBody.toString()
            .toRequestBody("application/json".toMediaType())
        
        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()
        
        val client = OkHttpClient()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("API Error: ${response.code} - ${response.message}")
            }
            
            val responseBody = response.body?.string() ?: throw IOException("Empty response")
            val jsonResponse = JSONObject(responseBody)
            
            return jsonResponse
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        pdfRenderer?.close()
        pages.forEach { it.recycle() }
        pages.clear()
    }
}
