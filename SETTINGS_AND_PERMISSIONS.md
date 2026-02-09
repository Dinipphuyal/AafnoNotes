# Settings Page & Storage Permissions Update

## New Features Added

### 1. Storage Permission Request
- App now requests storage permission on first launch
- Permission dialog explains why the app needs access to storage
- Required for saving PDFs to the Downloads folder
- Handles different Android versions (Android 9, 10+, 13+)

### 2. Settings Page
- New Settings activity accessible via FAB button on home screen
- Beautiful neon-themed design matching the app style
- Shows app information and creator credit

### Settings Page Content:
- **App Info Card**
  - App icon and name
  - Version number (1.0.0)
  - Creator credit: "Created by Dinip Phuyal"
  - Copyright notice

- **Storage Location Card**
  - Shows where PDFs are saved
  - Path: `Downloads/AfnoNote/`

- **Features Card**
  - Lists all app features
  - Create PDFs from images
  - Add images to existing PDFs
  - Organize in folders
  - Save to Downloads folder

## Files Created

### New Files:
1. `app/src/main/java/com/dnp/afnonote/ui/settings/SettingsActivity.kt`
   - Settings activity with back button

2. `app/src/main/res/layout/activity_settings.xml`
   - Beautiful settings page layout
   - Three cards: App Info, Storage Location, Features
   - Displays "Created by Dinip Phuyal"

## Files Modified

### HomeFragment.kt
- Added `checkStoragePermission()` method
- Shows permission dialog on first launch
- Added settings FAB button click handler

### fragment_home.xml
- Added floating action button (FAB) for settings
- Purple gradient background
- Positioned at bottom-right corner

### PermissionHelper.kt
- Enhanced storage permission handling
- Supports Android 9 (READ + WRITE)
- Supports Android 10+ (READ only)
- Supports Android 13+ (READ_MEDIA_IMAGES)

### FolderDetailActivity.kt
- Added permission check before importing PDFs
- Requests permission if not granted

### AndroidManifest.xml
- Registered SettingsActivity

## How It Works

### Permission Flow:
1. User opens app for the first time
2. Dialog appears: "Storage Permission Required"
3. User taps "Grant"
4. System permission dialog appears
5. User grants permission
6. App can now save PDFs to Downloads folder

### Settings Access:
1. Tap the purple settings button (gear icon) on home screen
2. Settings page opens showing:
   - App name and version
   - "Created by Dinip Phuyal"
   - Storage location info
   - Feature list
3. Tap back button to return

## Android Version Support

- **Android 9 and below**: Requires READ + WRITE_EXTERNAL_STORAGE
- **Android 10-12**: Requires READ_EXTERNAL_STORAGE
- **Android 13+**: Requires READ_MEDIA_IMAGES

The app automatically requests the correct permissions based on the Android version.
