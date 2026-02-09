package com.dnp.afnonote.ui.folders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.model.PdfFile
import java.text.SimpleDateFormat
import java.util.*

class PdfAdapter(
    private val onPdfClick: (PdfFile) -> Unit,
    private val onPdfDelete: (PdfFile) -> Unit
) : RecyclerView.Adapter<PdfAdapter.PdfViewHolder>() {
    
    private var pdfs = listOf<PdfFile>()
    
    fun submitList(newPdfs: List<PdfFile>) {
        pdfs = newPdfs
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PdfViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pdf, parent, false)
        return PdfViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: PdfViewHolder, position: Int) {
        holder.bind(pdfs[position])
    }
    
    override fun getItemCount() = pdfs.size
    
    inner class PdfViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_pdf_name)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_pdf_date)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_pdf)
        
        fun bind(pdf: PdfFile) {
            tvName.text = pdf.name
            tvDate.text = formatDate(pdf.createdDate)
            
            itemView.setOnClickListener { onPdfClick(pdf) }
            btnDelete.setOnClickListener { onPdfDelete(pdf) }
        }
        
        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}
