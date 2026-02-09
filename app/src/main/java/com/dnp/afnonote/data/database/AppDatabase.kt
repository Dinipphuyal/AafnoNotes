package com.dnp.afnonote.data.database

import android.content.Context
import com.dnp.afnonote.data.model.Folder
import com.dnp.afnonote.data.model.Memo
import com.dnp.afnonote.data.model.PdfFile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppDatabase private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("aafno_notes_db", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        @Volatile
        private var instance: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: AppDatabase(context.applicationContext).also { instance = it }
            }
        }
    }
    
    // Persistent storage using SharedPreferences
    private val folders: MutableList<Folder>
        get() {
            val json = prefs.getString("folders", "[]")
            val type = object : TypeToken<MutableList<Folder>>() {}.type
            return gson.fromJson(json, type) ?: mutableListOf()
        }
    
    private val pdfFiles: MutableList<PdfFile>
        get() {
            val json = prefs.getString("pdfFiles", "[]")
            val type = object : TypeToken<MutableList<PdfFile>>() {}.type
            return gson.fromJson(json, type) ?: mutableListOf()
        }
    
    private val memos: MutableList<Memo>
        get() {
            val json = prefs.getString("memos", "[]")
            val type = object : TypeToken<MutableList<Memo>>() {}.type
            return gson.fromJson(json, type) ?: mutableListOf()
        }
    
    private fun saveFolders(folders: List<Folder>) {
        prefs.edit().putString("folders", gson.toJson(folders)).apply()
    }
    
    private fun savePdfFiles(pdfFiles: List<PdfFile>) {
        prefs.edit().putString("pdfFiles", gson.toJson(pdfFiles)).apply()
    }
    
    private fun saveMemos(memos: List<Memo>) {
        prefs.edit().putString("memos", gson.toJson(memos)).apply()
    }
    
    private var folderIdCounter: Long
        get() = prefs.getLong("folderIdCounter", 1L)
        set(value) = prefs.edit().putLong("folderIdCounter", value).apply()
    
    private var pdfIdCounter: Long
        get() = prefs.getLong("pdfIdCounter", 1L)
        set(value) = prefs.edit().putLong("pdfIdCounter", value).apply()
    
    private var memoIdCounter: Long
        get() = prefs.getLong("memoIdCounter", 1L)
        set(value) = prefs.edit().putLong("memoIdCounter", value).apply()
    
    // Folder operations
    fun insertFolder(folder: Folder): Long {
        val id = folderIdCounter
        folderIdCounter = id + 1
        
        val currentFolders = folders
        currentFolders.add(folder.copy(id = id))
        saveFolders(currentFolders)
        
        return id
    }
    
    fun getAllFolders(): List<Folder> = folders.toList()
    
    fun deleteFolder(folderId: Long) {
        val currentFolders = folders
        currentFolders.removeIf { it.id == folderId }
        saveFolders(currentFolders)
        
        val currentPdfFiles = pdfFiles
        currentPdfFiles.removeIf { it.folderId == folderId }
        savePdfFiles(currentPdfFiles)
    }
    
    // PDF operations
    fun insertPdf(pdf: PdfFile): Long {
        val id = pdfIdCounter
        pdfIdCounter = id + 1
        
        val currentPdfFiles = pdfFiles
        currentPdfFiles.add(pdf.copy(id = id))
        savePdfFiles(currentPdfFiles)
        
        return id
    }
    
    fun getPdfsByFolder(folderId: Long): List<PdfFile> {
        return pdfFiles.filter { it.folderId == folderId }
    }
    
    fun deletePdf(pdfId: Long) {
        val currentPdfFiles = pdfFiles
        currentPdfFiles.removeIf { it.id == pdfId }
        savePdfFiles(currentPdfFiles)
    }
    
    // Memo operations
    fun insertMemo(memo: Memo): Long {
        val id = memoIdCounter
        memoIdCounter = id + 1
        
        val currentMemos = memos
        currentMemos.add(memo.copy(id = id))
        saveMemos(currentMemos)
        
        return id
    }
    
    fun getAllMemos(): List<Memo> = memos.toList()
    
    fun getMemoById(memoId: Long): Memo? {
        return memos.find { it.id == memoId }
    }
    
    fun updateMemo(memo: Memo) {
        val currentMemos = memos
        val index = currentMemos.indexOfFirst { it.id == memo.id }
        if (index != -1) {
            currentMemos[index] = memo.copy(modifiedDate = System.currentTimeMillis())
            saveMemos(currentMemos)
        }
    }
    
    fun deleteMemo(memoId: Long) {
        val currentMemos = memos
        currentMemos.removeIf { it.id == memoId }
        saveMemos(currentMemos)
    }
}
