package com.dnp.afnonote.ui.memos

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dnp.afnonote.R
import com.dnp.afnonote.data.model.Memo
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MemoAdapter(
    private val onMemoClick: (Memo) -> Unit,
    private val onMemoDelete: (Memo) -> Unit
) : RecyclerView.Adapter<MemoAdapter.MemoViewHolder>() {
    
    private var memos = listOf<Memo>()
    
    fun submitList(newMemos: List<Memo>) {
        memos = newMemos
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_memo, parent, false)
        return MemoViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: MemoViewHolder, position: Int) {
        holder.bind(memos[position])
    }
    
    override fun getItemCount() = memos.size
    
    inner class MemoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_memo_title)
        private val tvContent: TextView = itemView.findViewById(R.id.tv_memo_content)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_memo_date)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_memo)
        private val ivDrawing: ImageView? = itemView.findViewById(R.id.iv_drawing)
        
        fun bind(memo: Memo) {
            tvTitle.text = memo.title
            
            // Check if this is a drawing memo
            if (memo.content.startsWith("[Drawing:") && memo.content.endsWith("]")) {
                val drawingPath = memo.content.substring(10, memo.content.length - 1)
                val drawingFile = File(drawingPath)
                
                if (drawingFile.exists()) {
                    // Show drawing image
                    ivDrawing?.visibility = View.VISIBLE
                    tvContent.visibility = View.GONE
                    
                    val bitmap = BitmapFactory.decodeFile(drawingPath)
                    ivDrawing?.setImageBitmap(bitmap)
                } else {
                    // Drawing file not found
                    ivDrawing?.visibility = View.GONE
                    tvContent.visibility = View.VISIBLE
                    tvContent.text = "Drawing not found"
                }
            } else {
                // Regular text memo
                ivDrawing?.visibility = View.GONE
                tvContent.visibility = View.VISIBLE
                tvContent.text = memo.content
            }
            
            tvDate.text = formatDate(memo.modifiedDate)
            
            itemView.setOnClickListener { onMemoClick(memo) }
            btnDelete.setOnClickListener { onMemoDelete(memo) }
        }
        
        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}
