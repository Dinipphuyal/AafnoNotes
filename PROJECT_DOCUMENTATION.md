# AfnoNote - Complete Project Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture & Design Patterns](#architecture--design-patterns)
3. [Core Features Explained](#core-features-explained)
4. [Technical Implementation](#technical-implementation)
5. [Data Flow & Storage](#data-flow--storage)
6. [Key Components Deep Dive](#key-components-deep-dive)
7. [Libraries & Dependencies](#libraries--dependencies)
8. [Challenges & Solutions](#challenges--solutions)
9. [Future Enhancements](#future-enhancements)

---

## Project Overview

**Project Name:** AfnoNote - Smart Note Taking & PDF Management App

**Purpose:** A comprehensive Android application for managing notes, creating PDFs from images, drawing digital notes, and getting AI assistance for document analysis.

**Target Users:** Students, professionals, and anyone who needs to organize notes and documents digitally.

**Platform:** Android (Minimum SDK 24, Target SDK 34)

**Programming Language:** Kotlin

**Development Environment:** Android Studio

---

## Architecture & Design Patterns

### 1. **MVC Pattern (Model-View-Controller)**

**Why MVC?**
- Separates business logic from UI
- Makes code maintainable and testable
- Industry-standard pattern for Android apps

**Implementation:**
- **Model:** Data classes (Folder, Memo, PdfFile) + AppDatabase
- **View:** XML layouts + Activities/Fragments
- **Controller:** Activities and Fragments handle user interactions

### 2. **Singleton Pattern**

**Used in:** AppDatabase

**Why?**
- Ensures only one database instance exists
- Prevents data inconsistency
- Saves memory

**Code Example:**
```kotlin
companion object {
    @Volatile
    private var instance: AppDatabase? = null
    
    fun getInstance(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            instance ?: AppDatabase(context).also { instance = it }
        }
    }
}
```

**Explanation:**
- `@Volatile` ensures thread-safety
- `synchronized` prevents multiple instances in multi-threaded environment
- Double-check locking pattern

### 3. **Adapter Pattern**

**Used in:** RecyclerView adapters (MemoAdapter, FolderAdapter, etc.)

**Why?**
- Converts data into views
- Efficiently displays large lists
- Reuses views for better performance

---

## Core Features Explained

### Feature 1: Folder & PDF Management

**How it works:**

1. **Creating Folders:**
   - User taps FAB button
   - Dialog appears for folder name input
   - Folder object created with unique ID
   - Saved to SharedPreferences via AppDatabase

2. **Adding PDFs to Folders:**
   - User selects images from gallery
   - Images displayed in preview grid
   - Optional scan effect applied (converts to document-like appearance)
   - PDF generated using Android's PdfDocument API
   - Saved to Downloads/AfnoNote/[FolderName]/

**Technical Flow:**
```
User Input → ImagePreviewActivity → PdfGenerator → File System → Database
```

### Feature 2: Memo System with Drawing

**Text Memos:**
- Simple note-taking with title and content
- Stored as text in database
- Can be edited and exported to PDF

**Drawing Memos:**
- Custom DrawingView with touch handling
- Path-based drawing system
- Multiple colors and brush sizes
- Saved as PNG images
- File path stored in database

**How Drawing Works:**

1. **Touch Events:**
   - ACTION_DOWN: Start new path
   - ACTION_MOVE: Add points to path
   - ACTION_UP: Save path and draw on canvas

2. **Path Storage:**
   ```kotlin
   data class PathData(val path: Path, val paint: Paint)
   ```
   - Each stroke is a Path with its own Paint (color, width)
   - Stored in a list for undo functionality

3. **Bitmap Generation:**
   - All paths drawn on a Bitmap
   - Bitmap saved as PNG file
   - File path stored in database as: `[Drawing: /path/to/file.png]`

### Feature 3: AI Chat Assistant

**Purpose:** Help users understand PDF content, solve problems, get explanations

**How it works:**

1. **PDF Page Analysis:**
   - User clicks "Get AI Help" on PDF page
   - ML Kit OCR extracts text from page image
   - Text sent to OpenRouter API (Trinity AI model)
   - AI analyzes and provides insights

2. **Chat Interface:**
   - RecyclerView with two view types (user/AI messages)
   - Markdown rendering for formatted responses
   - Export conversation to PDF

**Technical Implementation:**

**OCR Process:**
```kotlin
val image = InputImage.fromBitmap(bitmap, 0)
val recognizer = TextRecognition.getClient()
recognizer.process(image)
    .addOnSuccessListener { visionText ->
        val text = visionText.text
        // Send to AI
    }
```

**API Call:**
```kotlin
val jsonBody = JSONObject().apply {
    put("model", "arcee-ai/trinity-large-preview:free")
    put("messages", JSONArray().apply {
        put(JSONObject().apply {
            put("role", "user")
            put("content", userMessage)
        })
    })
}
```

**Why OpenRouter?**
- Free AI models available
- Simple REST API
- No complex authentication
- Good for educational projects

### Feature 4: Image to PDF Conversion

**Process:**

1. **Image Selection:**
   - Uses Android's Storage Access Framework
   - Multiple image selection supported
   - Images displayed in grid

2. **Scan Effect (Optional):**
   - Converts color image to grayscale
   - Increases contrast
   - Reduces colors to 2-bit (document-like)
   - Makes photos look like scanned documents

3. **PDF Generation:**
   ```kotlin
   val document = PdfDocument()
   val pageInfo = PdfDocument.PageInfo.Builder(width, height, pageNumber).create()
   val page = document.startPage(pageInfo)
   
   // Draw image on page
   page.canvas.drawBitmap(bitmap, 0f, 0f, null)
   
   document.finishPage(page)
   document.writeTo(FileOutputStream(file))
   ```

**Why PdfDocument?**
- Built into Android SDK
- No external dependencies
- Simple API
- Produces standard PDF files

---

## Technical Implementation

### 1. Data Persistence

**Problem:** How to save data permanently?

**Solution:** SharedPreferences with Gson

**Why not Room Database?**
- SharedPreferences is simpler for small datasets
- No need for complex migrations
- Faster to implement
- Suitable for this project's scale

**How it works:**

1. **Serialization:**
   ```kotlin
   val json = gson.toJson(memos)
   prefs.edit().putString("memos", json).apply()
   ```

2. **Deserialization:**
   ```kotlin
   val json = prefs.getString("memos", "[]")
   val type = object : TypeToken<MutableList<Memo>>() {}.type
   val memos: MutableList<Memo> = gson.fromJson(json, type)
   ```

**Data Structure:**
```json
{
  "memos": "[{\"id\":1,\"title\":\"Note\",\"content\":\"Text\"}]",
  "folders": "[{\"id\":1,\"name\":\"Work\"}]",
  "pdfFiles": "[{\"id\":1,\"name\":\"Doc.pdf\",\"folderId\":1}]",
  "memoIdCounter": 5,
  "folderIdCounter": 3,
  "pdfIdCounter": 10
}
```

### 2. Custom View - DrawingView

**Why Custom View?**
- Standard views don't support drawing
- Need custom touch handling
- Need to manage paths and paints

**Key Methods:**

1. **onSizeChanged():**
   - Called when view size is determined
   - Creates canvas bitmap
   - Initializes drawing surface

2. **onDraw():**
   - Called whenever view needs to be redrawn
   - Draws saved paths
   - Draws current path being drawn

3. **onTouchEvent():**
   - Handles user touch input
   - Creates and updates paths
   - Triggers redraw

**Performance Optimization:**
- Paths stored separately from bitmap
- Only current path redrawn on move
- Completed paths drawn on bitmap once

### 3. RecyclerView Implementation

**Why RecyclerView?**
- Efficient for large lists
- View recycling saves memory
- Smooth scrolling
- Built-in animations

**Adapter Pattern:**
```kotlin
class MemoAdapter(
    private val onMemoClick: (Memo) -> Unit,
    private val onMemoDelete: (Memo) -> Unit
) : RecyclerView.Adapter<MemoAdapter.MemoViewHolder>()
```

**ViewHolder Pattern:**
- Holds references to views
- Avoids repeated findViewById calls
- Improves performance

### 4. Coroutines for Async Operations

**Why Coroutines?**
- Modern way to handle async operations
- Easier than AsyncTask or Threads
- Built-in lifecycle awareness
- Exception handling

**Usage Example:**
```kotlin
CoroutineScope(Dispatchers.IO).launch {
    // Background work (file I/O, network)
    val result = heavyOperation()
    
    withContext(Dispatchers.Main) {
        // Update UI on main thread
        updateUI(result)
    }
}
```

**Dispatchers:**
- **Dispatchers.IO:** File operations, network calls
- **Dispatchers.Main:** UI updates
- **Dispatchers.Default:** CPU-intensive work

---

## Data Flow & Storage

### 1. App Data Flow

```
User Action
    ↓
Activity/Fragment (UI Layer)
    ↓
AppDatabase (Data Layer)
    ↓
SharedPreferences (Storage Layer)
    ↓
Device Storage
```

### 2. PDF Creation Flow

```
User Selects Images
    ↓
ImagePreviewActivity
    ↓
Apply Scan Effect (Optional)
    ↓
PdfGenerator.createPdfFromImages()
    ↓
PdfDocument API
    ↓
Save to Downloads/AfnoNote/
    ↓
Store path in Database
```

### 3. Drawing Flow

```
User Touch
    ↓
DrawingView.onTouchEvent()
    ↓
Create/Update Path
    ↓
DrawingView.onDraw()
    ↓
Display on Screen
    ↓
Save Button Clicked
    ↓
Generate Bitmap
    ↓
Save as PNG
    ↓
Store path in Database
```

### 4. AI Chat Flow

```
User Clicks "Get AI Help"
    ↓
Extract PDF Page as Bitmap
    ↓
ML Kit OCR (Text Recognition)
    ↓
Extracted Text
    ↓
Send to OpenRouter API
    ↓
Receive AI Response
    ↓
Display in Chat
```

---

## Key Components Deep Dive

### 1. AppDatabase.kt

**Purpose:** Central data management

**Key Concepts:**

**Singleton Pattern:**
- Only one instance throughout app lifecycle
- Thread-safe implementation
- Memory efficient

**CRUD Operations:**
- **Create:** insertFolder(), insertMemo(), insertPdf()
- **Read:** getAllFolders(), getAllMemos(), getPdfsByFolder()
- **Update:** updateMemo()
- **Delete:** deleteFolder(), deleteMemo(), deletePdf()

**ID Management:**
- Auto-incrementing IDs
- Stored in SharedPreferences
- Ensures uniqueness

### 2. PdfGenerator.kt

**Purpose:** Create PDF files from images and text

**Key Methods:**

**createPdfFromImages():**
```kotlin
fun createPdfFromImages(imagePaths: List<String>, outputPath: String): Boolean {
    val document = PdfDocument()
    
    imagePaths.forEachIndexed { index, path ->
        val bitmap = BitmapFactory.decodeFile(path)
        val pageInfo = PdfDocument.PageInfo.Builder(
            bitmap.width, 
            bitmap.height, 
            index + 1
        ).create()
        
        val page = document.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        document.finishPage(page)
    }
    
    document.writeTo(FileOutputStream(outputPath))
    document.close()
    return true
}
```

**createPdfFromText():**
- Creates PDF from text content
- Handles text wrapping
- Supports markdown formatting

### 3. DrawingView.kt

**Purpose:** Custom view for drawing

**Key Concepts:**

**Path System:**
- Path: Represents a stroke
- Paint: Defines color, width, style
- PathData: Combines Path + Paint

**Touch Handling:**
```kotlin
override fun onTouchEvent(event: MotionEvent): Boolean {
    when (event.action) {
        ACTION_DOWN -> drawPath.moveTo(x, y)
        ACTION_MOVE -> drawPath.lineTo(x, y)
        ACTION_UP -> {
            paths.add(PathData(Path(drawPath), Paint(drawPaint)))
            drawPath.reset()
        }
    }
    invalidate() // Trigger redraw
    return true
}
```

**Undo Functionality:**
- Removes last path from list
- Redraws canvas without that path
- Simple but effective

### 4. ImageProcessor.kt

**Purpose:** Apply scan effect to images

**How Scan Effect Works:**

1. **Convert to Grayscale:**
   ```kotlin
   val gray = (red * 0.299 + green * 0.587 + blue * 0.114).toInt()
   ```

2. **Increase Contrast:**
   ```kotlin
   val contrast = 1.5f
   val adjusted = ((gray - 128) * contrast + 128).toInt()
   ```

3. **Reduce Colors:**
   ```kotlin
   val threshold = 128
   val final = if (adjusted > threshold) 255 else 0
   ```

**Result:** Photo looks like a scanned document

### 5. AiChatActivity.kt

**Purpose:** AI chat interface

**Key Components:**

**RecyclerView with Two View Types:**
- User messages (right-aligned, blue)
- AI messages (left-aligned, purple)

**API Integration:**
```kotlin
private fun callOpenRouterAPI(message: String): String {
    val client = OkHttpClient()
    val json = JSONObject().apply {
        put("model", "arcee-ai/trinity-large-preview:free")
        put("messages", JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", message)
            })
        })
    }
    
    val request = Request.Builder()
        .url("https://openrouter.ai/api/v1/chat/completions")
        .addHeader("Authorization", "Bearer $apiKey")
        .post(json.toString().toRequestBody())
        .build()
    
    val response = client.newCall(request).execute()
    return parseResponse(response)
}
```

**Markdown Rendering:**
- Uses Markwon library
- Supports bold, italic, lists
- Makes AI responses readable

---

## Libraries & Dependencies

### 1. Core Android Libraries

**AndroidX:**
- `androidx.core:core-ktx` - Kotlin extensions
- `androidx.appcompat:appcompat` - Backward compatibility
- `androidx.constraintlayout` - Flexible layouts
- `androidx.recyclerview` - Efficient lists

**Why AndroidX?**
- Modern Android development standard
- Better performance
- Regular updates
- Jetpack components

### 2. Material Design

**com.google.android.material:material**

**Features Used:**
- MaterialCardView - Beautiful cards
- FloatingActionButton - Action buttons
- TextInputLayout - Enhanced text fields

**Why Material Design?**
- Professional look
- Consistent UI
- Built-in animations
- Accessibility features

### 3. Coroutines

**org.jetbrains.kotlinx:kotlinx-coroutines-android**

**Purpose:**
- Async operations
- Background tasks
- Network calls
- File I/O

**Advantages:**
- Simpler than threads
- Lifecycle-aware
- Exception handling
- Cancellation support

### 4. OkHttp

**com.squareup.okhttp3:okhttp**

**Purpose:** HTTP client for API calls

**Why OkHttp?**
- Industry standard
- Efficient connection pooling
- Automatic retries
- Easy to use

### 5. Gson

**com.google.code.gson:gson**

**Purpose:** JSON serialization/deserialization

**Why Gson?**
- Simple API
- Fast performance
- Handles complex objects
- Widely used

### 6. ML Kit

**com.google.mlkit:text-recognition**

**Purpose:** OCR (Optical Character Recognition)

**Why ML Kit?**
- Free to use
- Works offline
- Accurate
- Easy integration

### 7. Markwon

**io.noties.markwon:core**

**Purpose:** Markdown rendering

**Why Markwon?**
- Renders markdown in TextViews
- Supports tables, lists, formatting
- Lightweight
- Customizable

---

## Challenges & Solutions

### Challenge 1: Data Persistence

**Problem:** Data lost on app restart

**Initial Approach:** In-memory lists

**Issue:** Data cleared when app closed

**Solution:** SharedPreferences with Gson
- Serialize objects to JSON
- Save to SharedPreferences
- Load on app start

**Learning:** Always consider data persistence early in development

### Challenge 2: Drawing Performance

**Problem:** Slow drawing, laggy touch response

**Initial Approach:** Redraw everything on every touch

**Issue:** Too many draw calls

**Solution:** 
- Draw completed paths on bitmap once
- Only redraw current path during touch
- Use hardware acceleration

**Learning:** Optimize drawing by minimizing redraws

### Challenge 3: PDF Generation

**Problem:** Images different sizes, aspect ratios

**Initial Approach:** Fixed page size

**Issue:** Images stretched or cropped

**Solution:**
- Use image dimensions for page size
- Maintain aspect ratio
- Scale if needed

**Learning:** Handle variable input gracefully

### Challenge 4: AI Integration

**Problem:** Vision AI models returning 404 errors

**Initial Approach:** Send images directly to AI

**Issue:** Model doesn't support images

**Solution:**
- Use ML Kit OCR first
- Extract text from images
- Send text to AI
- Works with text-only models

**Learning:** Understand API capabilities before integration

### Challenge 5: Java Version Compatibility

**Problem:** Build failing with Java 25

**Initial Approach:** Use system Java

**Issue:** Gradle doesn't support Java 25

**Solution:**
- Use Android Studio's embedded JDK
- Set in gradle.properties
- Gradle 8.5 + Kotlin 1.9.23 compatible

**Learning:** Use stable, tested versions for production

---

## Future Enhancements

### 1. Cloud Sync
- Firebase integration
- Sync across devices
- Backup to cloud

### 2. Collaboration
- Share notes with others
- Real-time editing
- Comments and annotations

### 3. Advanced Drawing Tools
- Shapes (circle, rectangle, line)
- Text tool
- Eraser
- Layers

### 4. Voice Notes
- Record audio
- Attach to memos
- Speech-to-text

### 5. Search Functionality
- Search memos by content
- Search PDFs by name
- Filter by date

### 6. Export Options
- Export to Word
- Export to Google Drive
- Share via email

### 7. Themes
- Multiple color themes
- Dark mode improvements
- Custom colors

### 8. Widgets
- Home screen widgets
- Quick note widget
- Recent memos widget

---

## Conclusion

This project demonstrates:
- **Android Development Skills:** Activities, Fragments, Custom Views
- **Data Management:** Persistence, CRUD operations
- **UI/UX Design:** Material Design, Responsive layouts
- **API Integration:** REST APIs, JSON parsing
- **Image Processing:** OCR, Scan effects, PDF generation
- **Modern Practices:** Coroutines, MVVM concepts, Design patterns

**Key Takeaways:**
1. Plan data persistence from the start
2. Use appropriate libraries for complex tasks
3. Optimize performance for smooth UX
4. Handle errors gracefully
5. Test on real devices

This documentation should help you understand every aspect of your project and confidently answer questions during your presentation.

Good luck with your Bachelor's project! 🎓
