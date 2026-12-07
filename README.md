<div align="center">
<img src="logo.png" alt="JNotes Logo" width="120" />
<h1>JNotes</h1>
<h3>Offline Android grade and subject manager built in Kotlin with Jetpack Compose</h3>
<strong>Lightweight, offline-first Android application for organizing subjects, tracking grades on a 0 to 20 scale, managing categories, and importing or exporting JSON records.</strong>
<br />
<br />
<img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square" alt="Kotlin" />
<img src="https://img.shields.io/badge/Platform-Android%206.0%2B%20(API%2023%2B)-3DDC84?style=flat-square" alt="Platform" />
<img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square" alt="UI" />
<img src="https://img.shields.io/badge/Version-2.1.10-1F242E?style=flat-square" alt="Version" />
</div>

---

## Introduction

JNotes addresses the need for a fast, local student grade and subject tracker without accounts, cloud dependencies, or background tracking. Built with Kotlin and Jetpack Compose, it targets students and educators who want instant average calculations, category grouping, and portable JSON backups on Android devices running API 23 and above.

## Overview

The application stores subjects and categories locally using Jetpack DataStore and presents an overview screen displaying grouped subjects, per-category averages, and an overall score out of 20. Users can add, edit, and delete subjects and categories from bottom sheets, trigger actions from an expandable floating action button menu, and export or import data in JSON format.

## Features

### Subjects and Grades Management

- Create subjects with a required name, an optional grade from 0 to 20 (supporting comma or dot decimal separators), and an optional category
- Edit existing subjects in a bottom sheet with a category dropdown selector and pre-populated subject fields
- Delete individual subjects directly from the list
- Format grades on a /20 scale with color-coded indicators for scores below 5, between 5 and 10, and at or above 10
- Automatic calculation of category averages and the overall average across graded subjects

### Categories and Quick Actions

- Create and delete custom categories from a bottom sheet manager, automatically removing subjects belonging to a deleted category
- Remember the last selected category when opening the add-subject bottom sheet
- Expandable floating action button menu providing quick access to Add, Categories, JSON Import, and JSON Export

### JSON Import and Export

- Export subjects and categories to JSON via a bottom sheet that prompts for a name and class, generating a file named using the name, class, and current date
- Save exported JSON files to the device Downloads directory (via MediaStore Downloads on Android 10 and newer, or public Downloads on Android 9 and older)
- Import JSON files through the system document picker to restore categories and subjects into local storage

## User Interface

JNotes uses a Material 3 light interface built with Jetpack Compose and edge-to-edge layout support. Forms for adding subjects, editing subjects, managing categories, and exporting JSON open as bottom sheets, while an expandable floating action button keeps primary actions accessible without cluttering the main list view.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Kotlin | Primary application programming language |
| Jetpack Compose and Material 3 | Declarative UI components, bottom sheets, and theming |
| Jetpack DataStore Preferences | Persistent local storage for subjects and categories |
| Kotlin Coroutines | Asynchronous DataStore read/write operations |
| Gradle and Android Gradle Plugin | Build automation, R8 minification, and resource shrinking |

## Project Structure

- JNotes/
  - app/
    - build.gradle.kts
    - proguard-rules.pro
    - src/
      - androidTest/
        - java/
          - com/
            - notesjojoh/
              - mg/
                - ExampleInstrumentedTest.kt
      - main/
        - AndroidManifest.xml
        - java/
          - com/
            - notesjojoh/
              - mg/
                - MainActivity.kt
                - data/
                  - Subject.kt
                  - SubjectCodec.kt
                  - SubjectJsonIo.kt
                  - SubjectRepository.kt
                - ui/
                  - screens/
                    - AverageCard.kt
                    - GradeFormat.kt
                    - SubjectItem.kt
                    - SubjectListScreen.kt
                    - dialogs/
                      - AddSubjectDialog.kt
                      - CategoryManagerDialog.kt
                      - EditSubjectDialog.kt
                      - ExportJsonBottomSheet.kt
                  - theme/
                    - Color.kt
                    - Theme.kt
                    - Type.kt
        - res/
          - values/
            - colors.xml
            - performance.xml
            - strings.xml
            - themes.xml
          - xml/
            - backup_rules.xml
            - data_extraction_rules.xml
      - test/
        - java/
          - com/
            - notesjojoh/
              - mg/
                - ExampleUnitTest.kt
  - build.gradle.kts
  - gradle.properties
  - gradle/
    - gradle-daemon-jvm.properties
    - libs.versions.toml
    - wrapper/
      - gradle-wrapper.properties
  - gradlew
  - gradlew.bat
  - logo.png
  - README.md
  - settings.gradle.kts

### Source Code Organization

| File | Responsibility |
| --- | --- |
| MainActivity.kt | Application entry point, edge-to-edge setup, and repository lifecycle |
| data/Subject.kt | Subject data model and unique identifier generation |
| data/SubjectCodec.kt | Escaping, serialization, and deserialization of subjects and categories |
| data/SubjectJsonIo.kt | JSON export to Downloads and JSON import parsing |
| data/SubjectRepository.kt | State management, average calculation, and DataStore persistence |
| ui/screens/SubjectListScreen.kt | Main screen, grouped subject list, expandable FAB menu, and import launcher |
| ui/screens/AverageCard.kt | Overall average summary card |
| ui/screens/GradeFormat.kt | Grade formatting and score color thresholds |
| ui/screens/SubjectItem.kt | Individual subject row with edit and delete actions |
| ui/screens/dialogs/AddSubjectDialog.kt | Bottom sheet for adding a new subject with category dropdown |
| ui/screens/dialogs/EditSubjectDialog.kt | Bottom sheet for editing an existing subject with category dropdown |
| ui/screens/dialogs/CategoryManagerDialog.kt | Bottom sheet for adding and deleting categories |
| ui/screens/dialogs/ExportJsonBottomSheet.kt | Bottom sheet for specifying name and class before JSON export |
| ui/theme/Color.kt, Theme.kt, Type.kt | Color tokens, Material 3 light theme, and typography definitions |

## Getting Started

### Prerequisites

- JDK 17 or newer (Gradle daemon JVM toolchain configured for version 21)
- Android SDK with compileSdk 37 and build-tools matching AGP 9.2.1
- Gradle Wrapper included in the repository

### Clone the Repository

    git clone https://github.com/Johanes-mg/JNotes.git
    cd JNotes

### Build

    ./gradlew assembleDebug

### Run / Install

    ./gradlew installDebug

## Design and Performance Architecture

- Uses `derivedStateOf` and `remember` in Compose to compute grouped categories and averages only when underlying lists change.
- Encodes and decodes list data in `SubjectCodec` using `StringBuilder` and explicit index scanning to avoid intermediate allocations.
- Performs DataStore reads and writes on `Dispatchers.IO` and clears coroutine scopes on disposal.
- Enables R8 full mode (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) for release builds.
- Operates completely offline with no network calls, analytics, or telemetry.

## Data Storage and Privacy

JNotes stores subjects and categories locally in a Jetpack DataStore preferences file named `jnotes` on the device, with backups disabled in `AndroidManifest.xml` (`android:allowBackup="false"`). Exported JSON files are written to the device Downloads folder when requested by the user, and imported JSON files are read only from the document URI selected by the user. No data is transmitted to external servers. Keeping periodic JSON exports is recommended if you switch devices or reinstall the application.

## Permissions and Runtime Dependencies

JNotes declares no runtime permissions in `app/src/main/AndroidManifest.xml`. JSON export on Android 10 and newer uses `MediaStore.Downloads` without requiring broad storage permissions, and JSON import uses the Android Storage Access Framework document picker (`ActivityResultContracts.OpenDocument`). All UI, DataStore, and coroutine libraries are bundled into the APK at build time.

## Roadmap

- [ ] Weighted grade coefficients per subject
- [ ] Export format options beyond JSON
- [ ] Customizable grade scale thresholds

## Contributing

Contributions are welcome through pull requests and issue reports.

1. Fork the repository and create a new branch from the main branch.
2. Make your changes following the existing Kotlin and Jetpack Compose style.
3. Run the Gradle build and tests to verify there are no compilation or test regressions.
4. Submit a pull request describing the changes clearly.

## Author

**Johanes-mg**

## License

License details are not specified in a standalone license file in this repository; contact the author for usage and redistribution terms.

<div align="center">
<strong>Offline grade and subject tracking in Kotlin and Jetpack Compose for Android.</strong>
<br />
<em>Fast local storage, clear averages, and portable JSON backups.</em>
</div>
