package com.dnp.afnonote.ui.ai

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.Folder
import com.dnp.afnonote.data.model.PdfFile
import com.dnp.afnonote.utils.PdfGenerator
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

class AiChatActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatAdapter
    private lateinit var inputField: TextInputEditText
    private lateinit var sendButton: ImageButton
    private lateinit var exportButton: ImageButton
    private lateinit var progressBar: ProgressBar
    private lateinit var database: AppDatabase
    
    private val messages = mutableListOf<ChatMessage>()
    private val client = OkHttpClient()
    
    // OpenRouter API configuration
    private val apiKey = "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"
    private val apiUrl = "https://openrouter.ai/api/v1/chat/completions"
    private val modelName = "arcee-ai/trinity-large-preview:free"

    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_chat)
        
        database = AppDatabase.getInstance(this)
        
        // Initialize views
        recyclerView = findViewById(R.id.rv_chat)
        inputField = findViewById(R.id.et_message)
        sendButton = findViewById(R.id.btn_send)
        exportButton = findViewById(R.id.btn_export_pdf)
        progressBar = findViewById(R.id.progress_bar)
        
        // Setup RecyclerView
        adapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        
        // Add welcome message
        addMessage(ChatMessage(
            text = "Hello! I'm your AI assistant powered by the **Brain of God**. Ask me anything!",
            isUser = false
        ))
        
        // Check for initial message from PDF
        val initialMessage = intent.getStringExtra("INITIAL_MESSAGE")
        if (initialMessage != null) {
            // Auto-send the initial message
            inputField.setText(initialMessage)
            sendMessage()
        }
        
        // Setup click listeners
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }
        
        sendButton.setOnClickListener {
            sendMessage()
        }
        
        exportButton.setOnClickListener {
            exportChatToPdf()
        }
    }

    
    private fun sendMessage() {
        val message = inputField.text.toString().trim()
        if (message.isEmpty()) return
        
        // Add user message
        addMessage(ChatMessage(text = message, isUser = true))
        inputField.text?.clear()
        
        // Show loading
        progressBar.visibility = View.VISIBLE
        sendButton.isEnabled = false
        
        // Get AI response
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = callOpenRouterAPI(message)
                
                withContext(Dispatchers.Main) {
                    addMessage(ChatMessage(text = response, isUser = false))
                    progressBar.visibility = View.GONE
                    sendButton.isEnabled = true
                }
            } catch (e: Exception) {
                android.util.Log.e("AiChat", "Error getting AI response", e)
                withContext(Dispatchers.Main) {
                    val errorMessage = "**Error**\n\n${e.message}\n\nPlease check your internet connection and try again."
                    addMessage(ChatMessage(text = errorMessage, isUser = false))
                    progressBar.visibility = View.GONE
                    sendButton.isEnabled = true
                }
            }
        }
    }

    
    private fun callOpenRouterAPI(userMessage: String): String {
        // Create JSON request body
        val jsonBody = JSONObject().apply {
            put("model", modelName)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userMessage)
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

    
    private fun addMessage(message: ChatMessage) {
        messages.add(message)
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
    }
    
    private fun exportChatToPdf() {
        if (messages.size <= 1) {
            Toast.makeText(this, "No conversation to export", Toast.LENGTH_SHORT).show()
            return
        }
        
        showFolderSelectionDialog()
    }
    
    private fun showFolderSelectionDialog() {
        val folders = database.getAllFolders()
        
        if (folders.isEmpty()) {
            showCreateFolderDialog()
            return
        }
        
        val folderNames = folders.map { it.name }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Select Folder")
            .setItems(folderNames) { _, which ->
                showPdfNameDialog(folders[which])
            }
            .setNeutralButton("New Folder") { _, _ ->
                showCreateFolderDialog()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    
    private fun showCreateFolderDialog() {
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
                    showPdfNameDialog(folder.copy(id = folderId))
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showPdfNameDialog(folder: Folder) {
        val input = EditText(this).apply {
            hint = "PDF Name"
            setText("AI_Chat_${System.currentTimeMillis()}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("PDF Name")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val pdfName = input.text.toString().trim()
                if (pdfName.isNotEmpty()) {
                    createPdfFromChat(folder, pdfName)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    
    private fun createPdfFromChat(folder: Folder, pdfName: String) {
        progressBar.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val pdfDir = File(android.os.Environment.getExternalStoragePublicDirectory(
                    android.os.Environment.DIRECTORY_DOWNLOADS), "AfnoNote/${folder.name}")
                if (!pdfDir.exists()) {
                    pdfDir.mkdirs()
                }
                
                val pdfFile = File(pdfDir, "$pdfName.pdf")
                val pdfGenerator = PdfGenerator(this@AiChatActivity)
                
                val success = pdfGenerator.createPdfFromText(
                    generateTextFromChat(),
                    pdfFile.absolutePath
                )
                
                if (success) {
                    val pdf = PdfFile(
                        name = pdfName,
                        folderId = folder.id,
                        filePath = pdfFile.absolutePath
                    )
                    database.insertPdf(pdf)
                    
                    withContext(Dispatchers.Main) {
                        progressBar.visibility = View.GONE
                        Toast.makeText(
                            this@AiChatActivity,
                            "Chat exported to Downloads/AfnoNote/${folder.name}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        progressBar.visibility = View.GONE
                        Toast.makeText(
                            this@AiChatActivity,
                            "Failed to create PDF",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@AiChatActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    private fun generateTextFromChat(): String {
        val sb = StringBuilder()
        sb.append("AI Chat Conversation\n")
        sb.append("Powered by Brain of God\n")
        sb.append("=".repeat(50))
        sb.append("\n\n")
        
        messages.forEach { message ->
            val label = if (message.isUser) "You" else "AI Assistant"
            sb.append("$label:\n")
            sb.append(message.text)
            sb.append("\n\n")
            sb.append("-".repeat(50))
            sb.append("\n\n")
        }
        
        return sb.toString()
    }
}
