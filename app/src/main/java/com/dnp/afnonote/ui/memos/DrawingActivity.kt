package com.dnp.afnonote.ui.memos

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.dnp.afnonote.R
import com.dnp.afnonote.data.database.AppDatabase
import com.dnp.afnonote.data.model.Memo
import java.io.File
import java.io.FileOutputStream

class DrawingActivity : AppCompatActivity() {

    private lateinit var drawingView: DrawingView
    private lateinit var database: AppDatabase
    private var currentColor = Color.BLACK
    private var currentStrokeWidth = 8f
    private var existingDrawingPath: String? = null
    private var memoId: Long = 0
    private var memoTitle: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_drawing)

        database = AppDatabase.getInstance(this)
        drawingView = findViewById(R.id.drawing_view)
        
        // Check if editing existing drawing
        existingDrawingPath = intent.getStringExtra("DRAWING_PATH")
        memoId = intent.getLongExtra("MEMO_ID", 0)
        memoTitle = intent.getStringExtra("MEMO_TITLE")
        
        if (existingDrawingPath != null) {
            loadExistingDrawing(existingDrawingPath!!)
        }

        setupToolbar()
        setupColorPalette()
        setupBrushSize()
    }
    
    private fun loadExistingDrawing(path: String) {
        try {
            val bitmap = android.graphics.BitmapFactory.decodeFile(path)
            if (bitmap != null) {
                drawingView.loadBitmap(bitmap)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error loading drawing: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupToolbar() {
        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<ImageButton>(R.id.btn_undo).setOnClickListener {
            drawingView.undo()
        }

        findViewById<ImageButton>(R.id.btn_clear).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear Drawing")
                .setMessage("Are you sure you want to clear the entire drawing?")
                .setPositiveButton("Yes") { _, _ ->
                    drawingView.clear()
                }
                .setNegativeButton("No", null)
                .show()
        }

        findViewById<ImageButton>(R.id.btn_save).setOnClickListener {
            showSaveDialog()
        }
    }

    private fun setupColorPalette() {
        findViewById<ImageButton>(R.id.btn_color_black).setOnClickListener {
            setColor(Color.BLACK)
        }

        findViewById<ImageButton>(R.id.btn_color_red).setOnClickListener {
            setColor(Color.RED)
        }

        findViewById<ImageButton>(R.id.btn_color_blue).setOnClickListener {
            setColor(Color.BLUE)
        }

        findViewById<ImageButton>(R.id.btn_color_green).setOnClickListener {
            setColor(Color.GREEN)
        }

        findViewById<ImageButton>(R.id.btn_color_yellow).setOnClickListener {
            setColor(Color.YELLOW)
        }

        findViewById<ImageButton>(R.id.btn_color_purple).setOnClickListener {
            setColor(Color.parseColor("#984EF2"))
        }

        findViewById<ImageButton>(R.id.btn_color_orange).setOnClickListener {
            setColor(Color.parseColor("#FF9800"))
        }

        findViewById<ImageButton>(R.id.btn_color_pink).setOnClickListener {
            setColor(Color.parseColor("#E91E63"))
        }
    }

    private fun setupBrushSize() {
        val seekBar = findViewById<SeekBar>(R.id.brush_size_seekbar)
        val sizeText = findViewById<TextView>(R.id.tv_brush_size)

        seekBar.progress = currentStrokeWidth.toInt()
        sizeText.text = "Brush Size: ${currentStrokeWidth.toInt()}"

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentStrokeWidth = progress.toFloat().coerceAtLeast(2f)
                drawingView.setStrokeWidth(currentStrokeWidth)
                sizeText.text = "Brush Size: ${currentStrokeWidth.toInt()}"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setColor(color: Int) {
        currentColor = color
        drawingView.setColor(color)
    }

    private fun showSaveDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        val titleInput = EditText(this).apply {
            hint = "Drawing Title"
            setText(memoTitle ?: "Drawing ${System.currentTimeMillis()}")
        }

        layout.addView(titleInput)

        AlertDialog.Builder(this)
            .setTitle(if (existingDrawingPath != null) "Update Drawing" else "Save Drawing")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()
                if (title.isNotEmpty()) {
                    saveDrawing(title)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveDrawing(title: String) {
        try {
            // Get the drawing bitmap
            val bitmap = drawingView.getBitmap()

            // Save bitmap to internal storage
            val drawingsDir = File(filesDir, "drawings")
            if (!drawingsDir.exists()) {
                drawingsDir.mkdirs()
            }

            val fileName = if (existingDrawingPath != null) {
                // Update existing file
                File(existingDrawingPath!!).name
            } else {
                // Create new file
                "drawing_${System.currentTimeMillis()}.png"
            }
            
            val file = File(drawingsDir, fileName)

            FileOutputStream(file).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            }

            if (existingDrawingPath != null && memoId != 0L) {
                // Update existing memo
                val memo = database.getMemoById(memoId)
                if (memo != null) {
                    val updatedMemo = memo.copy(
                        title = title,
                        modifiedDate = System.currentTimeMillis()
                    )
                    database.updateMemo(updatedMemo)
                    Toast.makeText(this, "Drawing updated!", Toast.LENGTH_SHORT).show()
                }
            } else {
                // Save new memo with drawing path
                val memo = Memo(
                    title = title,
                    content = "[Drawing: ${file.absolutePath}]",
                    highlightColor = null
                )
                database.insertMemo(memo)
                Toast.makeText(this, "Drawing saved as memo!", Toast.LENGTH_SHORT).show()
            }

            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Error saving drawing: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
