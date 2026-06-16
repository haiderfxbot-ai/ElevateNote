# ElevateNote

A premium offline notepad application for Android, built with Kotlin and Material Design 3.

## Features

### Core Features
- Create, edit, and delete notes
- Rich text formatting (bold, italic, underline, headings, bullet lists)
- Pin important notes
- Favorite notes
- Archive notes
- Categories and tags
- Note color customization
- Search and sort notes
- Checklist support
- Character and word counter

### Organization
- Categories for organizing notes
- Tags for flexible labeling
- Sort by date, title, or color
- Filter by pinned, favorites, or archived

### Security
- Lock notes with PIN
- App lock with PIN
- Encrypted storage

### Data Management
- Export notes as TXT or PDF
- Import notes from TXT files
- Backup and restore from local storage
- Auto-save functionality

### UI/UX
- Material Design 3 components
- Dark mode and light mode
- Responsive design
- Smooth animations
- Clean, professional interface

## Technical Details

- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room (SQLite)
- **Language:** Kotlin
- **Min SDK:** 29 (Android 10)
- **Target SDK:** 34

## Project Structure

```
app/src/main/java/com/elevatenote/app/
├── data/
│   ├── dao/          # Data Access Objects
│   ├── database/     # Room Database
│   ├── entity/       # Data Entities
│   └── repository/   # Data Repository
├── ui/
│   ├── adapter/      # RecyclerView Adapters
│   ├── categories/   # Categories Screen
│   ├── editor/       # Note Editor
│   ├── home/         # Home Screen
│   ├── lock/         # Lock Screen
│   ├── search/       # Search Screen
│   ├── settings/     # Settings Screen
│   ├── tags/         # Tags Screen
│   └── trash/        # Trash Screen
├── util/             # Utility Classes
├── viewmodel/        # ViewModels
└── ElevateNoteApp.kt # Application Class
```

## Installation

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on device or emulator

## Requirements

- Android Studio Arctic Fox or later
- Android SDK 34
- Kotlin 1.9.22+

## License

This project is proprietary software.

## Contact

For support or inquiries, please open an issue on GitHub.
