# PDF Updates - Downloads Folder & Add Images Feature

## Changes Made

### 1. PDFs Now Save to Downloads Folder
- **Location**: `Downloads/AfnoNote/[FolderName]/`
- PDFs are now saved in the public Downloads folder instead of the app's private data folder
- This makes PDFs accessible from file managers and other apps

### 2. Add Images to Existing PDFs
- Added "Add Images" button (+ icon) in the PDF viewer toolbar
- Click the button to select multiple images from your device
- Selected images will be appended as new pages to the existing PDF
- The PDF automatically reloads to show the new pages

## Modified Files

### PdfGenerator.kt
- Added `appendImagesToPdf()` method to add images to existing PDFs
- Added `getDownloadsDirectory()` helper method
- Imports PdfRenderer to read existing PDF pages

### FolderDetailActivity.kt
- Changed save location from `getExternalFilesDir()` to `Environment.getExternalStoragePublicDirectory(DIRECTORY_DOWNLOADS)`
- PDFs now save to: `Downloads/AfnoNote/[FolderName]/`
- Updated success message to show the new location

### PdfViewerActivity.kt
- Added "Add Images" button functionality
- Added image picker launcher using `GetMultipleContents()` contract
- Added `addImagesToPdf()` method to handle image selection and PDF update
- Automatically reloads PDF after adding images

### activity_pdf_viewer.xml
- Added `btn_add_images` ImageButton in the toolbar
- Positioned between the title and page info
- Uses cyan accent color to match the theme

## How to Use

### Viewing PDFs
1. Open any folder
2. Tap on a PDF to view it
3. Use zoom controls to adjust view

### Adding Images to PDF
1. While viewing a PDF, tap the "+" button in the top toolbar
2. Select one or more images from your device
3. Wait for processing (progress bar will show)
4. The PDF will reload with the new images added as pages at the end

## Notes
- Images are temporarily copied to cache during processing
- Original PDF is replaced with the updated version
- All PDFs are now stored in the Downloads folder for easy access
- The app requires storage permissions to save to Downloads
