# AafnoNotes - Student Note Management App

A simple Android app for students to manage study notes offline. Capture photos, create PDFs, organize in folders, and write memos.

## Features

- 📸 **Capture Photos** - Use camera to capture handwritten notes
- 🖼️ **Import Images** - Select multiple images from gallery
- 📄 **Create PDFs** - Convert images to PDF documents
- 📁 **Organize Folders** - Keep your notes organized
- 📝 **Write Memos** - Quick text notes with highlighting
- 📥 **Import PDFs** - Add existing PDF files
- 🔒 **Fully Offline** - No internet required

## Tech Stack

- **Language**: Kotlin
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34
- **Architecture**: MVVM pattern
- **UI**: Material Design Components
- **Database**: In-memory storage (upgradeable to Room)

## Project Structure

```
app/src/main/java/com/dnp/afnonote/
├── ui/
│   ├── MainActivity.kt
│   ├── home/HomeFragment.kt
│   ├── folders/FoldersFragment.kt
│   └── memos/MemosFragment.kt
├── data/
│   ├── model/
│   │   ├── Folder.kt
│   │   ├── PdfFile.kt
│   │   └── Memo.kt
│   └── database/AppDatabase.kt
└── utils/
    ├── PdfGenerator.kt
    └── PermissionHelper.kt
```

## Color Theme

- Primary Green: `#25F865`
- Primary Purple: `#984EF2`
- Secondary Light Green: `#6AFA96`
- Secondary Light Purple: `#BF91F7`
- Background: `#F9F9F9`

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Run on device or emulator (API 24+)

## Permissions Required

- `CAMERA` - To capture photos
- `READ_MEDIA_IMAGES` - To import images from gallery
- `READ_EXTERNAL_STORAGE` - For older Android versions

## Build & Run

```bash
# Build the project
./gradlew build

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
```

## Development Roadmap

- [x] Basic project setup
- [x] Navigation structure
- [x] Folder management
- [x] Memo CRUD operations
- [ ] PDF generation from images
- [ ] Page reordering
- [ ] PDF import functionality
- [ ] Text highlighting in memos
- [ ] Room database integration

## Future Enhancements

- OCR text extraction from images
- Cloud backup support
- Dark mode
- Search functionality
- Export/Share PDFs

## License

This project is for educational purposes.
