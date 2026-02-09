package com.dnp.afnonote.ui.pdf

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import android.widget.ImageButton

class PdfPageAdapter(
    private val pages: MutableList<Bitmap>,
    private val onPageDelete: (Int) -> Unit
) : RecyclerView.Adapter<PdfPageAdapter.PageViewHolder>() {

    inner class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPdfPage: ImageView = itemView.findViewById(R.id.iv_pdf_page)
        val tvPageNumber: TextView = itemView.findViewById(R.id.tv_page_number)
        val btnDeletePage: ImageButton = itemView.findViewById(R.id.btn_delete_page)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pdf_page, parent, false)
        return PageViewHolder(view)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val bitmap = pages[position]
        holder.ivPdfPage.setImageBitmap(bitmap)
        holder.tvPageNumber.text = "Page ${position + 1}"

        holder.btnDeletePage.setOnClickListener {
            onPageDelete(position)
        }
    }

    override fun getItemCount() = pages.size
}
