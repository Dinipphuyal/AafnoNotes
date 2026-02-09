package com.dnp.afnonote.ui.folders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.model.Folder
import java.text.SimpleDateFormat
import java.util.*

class FolderAdapter(
    private val onFolderClick: (Folder) -> Unit,
    private val onFolderDelete: (Folder) -> Unit
) : RecyclerView.Adapter<FolderAdapter.FolderViewHolder>() {
    
    private var folders = listOf<Folder>()
    
    fun submitList(newFolders: List<Folder>) {
        folders = newFolders
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FolderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_folder, parent, false)
        return FolderViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: FolderViewHolder, position: Int) {
        holder.bind(folders[position])
    }
    
    override fun getItemCount() = folders.size
    
    inner class FolderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_folder_name)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_folder_date)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_folder)
        
        fun bind(folder: Folder) {
            tvName.text = folder.name
            tvDate.text = formatDate(folder.createdDate)
            
            itemView.setOnClickListener { onFolderClick(folder) }
            btnDelete.setOnClickListener { onFolderDelete(folder) }
        }
        
        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}
