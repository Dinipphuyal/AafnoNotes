# AafnoNotes Development Documentation

## Project Structure (Android Native)
- **ui/**: Activity and Fragment screens (MainActivity, HomeFragment, FoldersFragment, MemosFragment)
- **data/model/**: Data models (Folder, PdfFile, Memo)
- **data/database/**: Local storage implementation (AppDatabase)
- **utils/**: Helper classes (PdfGenerator, PermissionHelper)
- **res/**: Resources (layouts, colors, strings, menus)

## Key Features Implementation
1. **Capture/Import**: Android Camera Intent and Gallery Picker
2. **PDF Generation**: Android PdfDocument API for merging images
3. **Page Management**: RecyclerView with drag-and-drop support
4. **Folder Organization**: In-memory database with SharedPreferences
5. **Memo Module**: Simple text editing with Material Design dialogs

## Technology Stack
- Android SDK 24+ (Kotlin)
- Material Design Components
- RecyclerView & CardView
- FileProvider for camera images
- PdfDocument API for PDF generation

## Current Implementation Status
✅ Project setup with Kotlin
✅ Custom theme colors (Green #25F865, Purple #984EF2)
✅ Bottom navigation (Home, Folders, Memos)
✅ Camera & Gallery permissions
✅ Basic folder management
✅ Basic memo CRUD operations
✅ Material Design UI components

## Next Steps
- Implement PDF creation from captured images
- Add page reordering functionality
- Implement PDF import from device storage
- Add text highlighting in memos
- Enhance database with Room persistence