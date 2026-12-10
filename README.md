# Ren

**Ren** is a native Android app for batch-renaming files in a user-selected folder. It creates a numbered filename sequence, preserves each file's existing extension, and lets you review the proposed names before confirming the operation.

> **Version:** 1.0.0  
> **Application ID:** `dev.mfm.ren`  
> **Minimum Android version:** Android 8.0 (API 26)

## Features

- Select a folder using Android's Storage Access Framework (SAF).
- Rename eligible files directly inside the selected folder.
- Preview proposed filenames before making changes.
- Generate names using the pattern `BaseName-001.extension`.
- Preserve the original extension, including its capitalization.
- Sort files by:
  - Modified date — oldest first
  - Modified date — newest first
  - Name — A to Z
  - Name — Z to A
- Use numeric-aware name sorting (for example, `file2` before `file10`).
- Adjust numbering to avoid existing names; the app is designed not to overwrite existing entries.
- Support light and dark themes.
- Retain access to a selected folder when Android grants persistable SAF permission.

## How it works

1. Open Ren and select a folder.
2. Enter a base name.
3. Choose the desired sorting order.
4. Generate and review the preview.
5. Confirm the rename operation.
6. Review the operation result.

Ren processes files directly inside the selected folder. It does not recursively process subfolders.

The filename pattern is:

```text
{baseName}-{number}{extension}
```

Example:

```text
IMG_20260101.jpg  ->  Vacation-001.jpg
IMG_20260102.jpg  ->  Vacation-002.jpg
IMG_20260103.png  ->  Vacation-003.png
```

Numbering starts at `001` and expands when more digits are required.

## Privacy and storage access

Ren uses Android's Storage Access Framework. The user chooses the folder that the app can access.

- Ren does not require broad shared-storage permissions for its folder workflow.
- File operations are performed through the selected storage provider.
- Ren does not need an account or Ren-operated cloud service for its core functionality.
- Provider capabilities and permissions can vary. A provider may reject an otherwise valid rename operation.

The app's manifest does not declare `READ_EXTERNAL_STORAGE` or `WRITE_EXTERNAL_STORAGE`; access is based on the folder selected by the user through SAF.

## Requirements

The project is configured with:

- Android minimum SDK: **26**
- Compile SDK: **37**
- Target SDK: **37**
- Java / Kotlin JVM target: **21**
- Kotlin
- Jetpack Compose
- Material 3
- AndroidX DocumentFile
- Kotlin Coroutines and Lifecycle ViewModel
- Gradle Wrapper

Use a JDK 21 installation and install Android SDK Platform 37 to build the project with the current configuration.

## Build from source

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/Ren.git
cd Ren
```

Replace `<your-username>` and `Ren` with the actual GitHub account and repository name.

### 2. Build the debug APK

On macOS or Linux:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
gradlew.bat assembleDebug
```

The debug APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 3. Run unit tests

```bash
./gradlew testDebugUnitTest
```

### 4. Run both checks

```bash
./gradlew testDebugUnitTest assembleDebug
```

Open the project in Android Studio or a compatible Android IDE if you prefer building and running it through the IDE.

## Project structure

```text
Ren/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/dev/mfm/ren/
│   │   │   │   ├── data/       # Rename logic, ordering, preview models
│   │   │   │   ├── ui/         # Compose screens and components
│   │   │   │   ├── viewmodel/  # Screen state and operation coordination
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/            # App resources and launcher icons
│   │   │   └── AndroidManifest.xml
│   │   └── test/               # Local unit tests
│   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew
```

## Current v1 scope and limitations

Ren v1 focuses on straightforward batch renaming within one selected folder.

The following are not part of the current v1 implementation:

- Recursive subfolder renaming.
- Text replacement in filenames.
- Uppercase or lowercase conversion.
- Custom extension assignment.
- Custom export directories.
- Deleting original files.
- Cloud synchronization.
- Automatic rollback of a partially completed batch.
- Background batch execution through a Foreground Service or WorkManager.

Rename operations depend on the selected storage provider. Some files may be unavailable or may not support renaming. A batch can therefore partially complete; check the result reported by the app.

## Testing

Run the local unit tests with:

```bash
./gradlew testDebugUnitTest
```

Before publishing a release, also test on physical Android devices and with the storage providers you intend to support. In particular, verify folder selection, permission persistence, collision handling, provider rename behavior, and partial failures.

Do not describe a build or test as passing until it has been run successfully in your own environment.

## Contributing

Issues and pull requests are welcome. When reporting a bug, include:

- Android version and device model.
- Storage provider and selected folder location (do not share private filenames).
- Steps to reproduce the problem.
- Expected and actual behavior.
- Relevant error output, with personal information removed.

For code changes, run the unit tests and build the debug APK before opening a pull request.

## License

[MIT Licensed](./LICENSE)
