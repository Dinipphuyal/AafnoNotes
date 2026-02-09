package com.dnp.afnonote.ui.folders

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.Folder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class FoldersFragment : Fragment() {
    
    private lateinit var database: AppDatabase
    private lateinit var adapter: FolderAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_folders, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        database = AppDatabase.getInstance(requireContext())
        
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_folders)
        adapter = FolderAdapter(
            onFolderClick = { folder ->
                val intent = Intent(requireContext(), FolderDetailActivity::class.java).apply {
                    putExtra("FOLDER_ID", folder.id)
                    putExtra("FOLDER_NAME", folder.name)
                }
                startActivity(intent)
            },
            onFolderDelete = { folder ->
                database.deleteFolder(folder.id)
                loadFolders()
                Toast.makeText(context, "Folder deleted", Toast.LENGTH_SHORT).show()
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        
        view.findViewById<FloatingActionButton>(R.id.fab_add_folder).setOnClickListener {
            showCreateFolderDialog()
        }
        
        loadFolders()
    }
    
    private fun loadFolders() {
        val folders = database.getAllFolders()
        adapter.submitList(folders)
    }
    
    private fun showCreateFolderDialog() {
        val input = EditText(context).apply {
            hint = getString(R.string.folder_name)
        }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Create Folder")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val folderName = input.text.toString().trim()
                if (folderName.isNotEmpty()) {
                    val folder = Folder(name = folderName)
                    database.insertFolder(folder)
                    loadFolders()
                    Toast.makeText(context, "Folder created", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
