# Multi Tasks - Android Task Management App

A comprehensive Android application for managing multiple types of tasks with an intuitive and modern interface.

## Features

### ✅ Core Task Management
- **Create Tasks**: Add new tasks with title, description, category, and priority
- **Edit Tasks**: Modify existing task details
- **Delete Tasks**: Remove tasks you no longer need
- **Mark Complete**: Toggle task completion status

### 📅 Scheduling & Reminders
- **Due Dates**: Set deadlines for your tasks
- **Reminders**: Schedule notifications to stay on track
- **Date/Time Pickers**: Easy-to-use date and time selection

### 🍅 Pomodoro Timer
- **Work Sessions**: 25-minute focused work periods
- **Smart Breaks**: Automatic short (5min) and long (15min) breaks
- **Session Tracking**: Count completed Pomodoro sessions
- **Task Integration**: Start Pomodoro timer directly from any task
- **Customizable Settings**: Adjust work and break durations
- **Visual Progress**: Circular progress indicator with session-specific colors
- **Notifications**: Get notified when sessions complete
- **Background Timer**: Continue timing even when app is minimized

### 🏷️ Organization
- **Categories**: Organize tasks by type (Work, Personal, Shopping, Health, Education, Travel)
- **Priorities**: Set importance levels (Low, Medium, High, Urgent)
- **Visual Indicators**: Color-coded priority levels and category badges

### 📱 Modern UI/UX
- **Material Design 3**: Latest Android design guidelines
- **Responsive Layout**: Optimized for different screen sizes
- **Intuitive Navigation**: Easy-to-use interface with floating action buttons
- **Visual Feedback**: Strike-through completed tasks, priority colors

## Technical Stack

### Architecture
- **MVVM Pattern**: Model-View-ViewModel architecture
- **Repository Pattern**: Clean separation of data sources
- **LiveData**: Reactive data observation
- **Room Database**: Local SQLite database with object mapping

### Technologies
- **Language**: Kotlin
- **UI Framework**: Android Views with Material Design Components
- **Database**: Room (SQLite)
- **Async Operations**: Kotlin Coroutines
- **Navigation**: Android Navigation Components

### Key Dependencies
```gradle
// Architecture Components
androidx.lifecycle:lifecycle-viewmodel-ktx
androidx.lifecycle:lifecycle-livedata-ktx

// Database
androidx.room:room-runtime
androidx.room:room-ktx

// UI Components
com.google.android.material:material
androidx.recyclerview:recyclerview
androidx.cardview:cardview

// Background Work
androidx.work:work-runtime-ktx
```

## Project Structure

```
app/src/main/
├── java/com/multitasks/
│   ├── MainActivity.kt                 # Main task list screen
│   ├── AddTaskActivity.kt             # Add new task screen
│   ├── TaskDetailActivity.kt          # Task details screen
│   ├── adapter/
│   │   └── TaskAdapter.kt             # RecyclerView adapter
│   ├── database/
│   │   ├── TaskDatabase.kt            # Room database
│   │   ├── TaskDao.kt                 # Data access object
│   │   └── Converters.kt              # Type converters
│   ├── model/
│   │   └── Task.kt                    # Task data model
│   ├── repository/
│   │   └── TaskRepository.kt          # Data repository
│   └── viewmodel/
│       └── TaskViewModel.kt           # ViewModel for UI logic
├── res/
│   ├── layout/                        # XML layout files
│   ├── values/                        # Colors, strings, themes
│   └── drawable/                      # Drawable resources
└── AndroidManifest.xml
```

## Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0)
- Kotlin 1.8+

### Building the Project
1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on device or emulator

### Building with Gradle
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

## Database Schema

### Task Entity
```kotlin
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.GENERAL,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val dueDate: Date? = null,
    val reminderTime: Date? = null
)
```

## Future Enhancements

### Planned Features
- [ ] Search and filter functionality
- [ ] Task statistics and analytics
- [ ] Export/import tasks
- [ ] Cloud synchronization
- [ ] Widget support
- [ ] Dark theme
- [ ] Recurring tasks
- [ ] Task sharing
- [ ] Voice input
- [ ] Backup and restore

### Technical Improvements
- [ ] Unit tests
- [ ] UI tests
- [ ] CI/CD pipeline
- [ ] Performance optimization
- [ ] Accessibility improvements

## Contributing
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License
This project is licensed under the MIT License - see the LICENSE file for details.

## Support
For support, please open an issue in the GitHub repository or contact the development team.

---

**Built with ❤️ for productivity enthusiasts**
