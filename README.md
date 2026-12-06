# Employee Profile Management App

A professional **Employee Profile Management** mobile application built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, targeting Android and iOS.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technology Stack](#technology-stack)
3. [Features](#features)
4. [Architecture](#architecture)
5. [Algorithms & Data Structures](#algorithms--data-structures)
6. [Database & Persistence](#database--persistence)
7. [Testing](#testing)
8. [Setup & Installation](#setup--installation)
9. [Platform Support & Limitations](#platform-support--limitations)
10. [Screenshots & Demo](#screenshots--demo)
11. [Deliverables](#deliverables)

---

## 1. Project Overview

The **Employee Profile Management App** is designed as a technical assignment demonstrating advanced Kotlin Multiplatform discipline, Compose Multiplatform UI craftsmanship, local Room database persistence, robust form validation, document handling, and high-performance algorithmic operations. 

It provides end-to-end management of employee records, allowing recruiters and managers to create, edit, view, search, filter, sort, export, and analyze employee profiles seamlessly across platforms.

---

## 2. Technology Stack

- **Language:** Kotlin 2.4.21
- **Multiplatform Framework:** Kotlin Multiplatform (KMP)
- **UI Framework:** Compose Multiplatform 1.13.0 (Material 3)
- **Architecture:** MVVM (Model-View-ViewModel) with Clean Architecture separation
- **Local Database:** Room KMP 2.8.5 with SQLite bundled driver and KSP code generation
- **Dependency Injection:** Koin 4.2.2 (Core & Compose ViewModel support)
- **Concurrency:** Kotlin Coroutines & Flow
- **Testing:** Kotlin Multiplatform Test (`kotlin-test`)

---

## 3. Features

- **Employee CRUD:** Create, read, update, and delete employee profiles with persistent storage.
- **Form Validation:** Real-time and field-blur (focus loss) validation with inline error reporting and submission gating until valid.
- **Duplicate Prevention:** O(1) detection preventing duplicate names, emails, and normalized phone numbers with self-exclusion during edits.
- **Profile Photo Picker:** Camera capture (preview) and Gallery selection with runtime permission handling, permanent denial app-settings redirect, and local file path storage.
- **Resume Document Upload:** SAF document picker restricted strictly to PDF, DOC, and DOCX formats (rejecting images and unsupported files) with a 5 MB size limit validation and metadata persistence.
- **Search, Filter & Sort:**
  - Real-time search across Full Name, Email, and Department with search match highlighting.
  - ModalBottomSheet filter panel supporting multi-select Departments, Employee Status (Active/Inactive), and Employment Types combined via AND logic across categories and OR logic within categories.
  - Six sorting options (Name A-Z/Z-A, Joining Date Newest/Oldest, Salary Highest/Lowest).
  - Reactive Flow combination using Kotlin `combine()`.
- **Pagination:** Infinite-scroll cursor-based pagination (page size = 20) with loading indicators.
- **Analytics Dashboard:** Total, active, and inactive statistics cards, department distribution summary, and Top 5 Highest-Paid Employees list.
- **Undo Delete:** ArrayDeque-based undo stack with a 5-second snackbar undo action (max depth 10).
- **PDF Report Export:** Android Storage Access Framework (`ACTION_CREATE_DOCUMENT`) allowing users to save professional PDF roster reports directly to Downloads or Documents with instant Open action.
- **Theme Support:** System Default, Light, and Dark theme modes with dynamic status bar contrast adjustments.

---

## 4. Architecture

The project follows a modular **Kotlin Multiplatform** architecture:

```text
shared/
  src/
    commonMain/kotlin/com/bookxpert/profilemanagement/
      data/            # Repository implementations and data mappers
      domain/          # Domain models, repositories, and algorithm implementations
      presentation/    # ViewModels, UI state, and Compose Multiplatform screens
      util/            # Validators, formatters, and platform pickers
    androidMain/       # Android-specific implementations (Database builder, Media picker, PDF export)
    iosMain/           # iOS-specific implementations (Database builder, View controller)
    commonTest/        # Multiplatform unit tests
androidApp/
  src/main/kotlin/     # Android application entry point (MainActivity)
```

- **Presentation Layer:** Jetpack Compose / Compose Multiplatform UI observing ViewModels via StateFlow.
- **Domain Layer:** Business logic, use cases, algorithm modules (`DuplicateDetector`, `SalaryRanker`, `UndoDeleteManager`, `EmployeeTrie`), and repository interfaces.
- **Data Layer:** Room database (`EmployeeDatabase`, `EmployeeDao`, `EmployeeEntity`, `EmployeeConverters`), mapping entities to domain models.
- **DI:** Koin modules defined in `commonMain` and initialized idempotently.

---

## 5. Algorithms & Data Structures

All required algorithms are implemented in pure Kotlin `commonMain` with detailed KDoc complexity documentation:

1. **Duplicate Detection (`DuplicateDetector.kt`)**:
   - Uses HashSets for normalized names, emails, and phone numbers.
   - **Time Complexity:** Average O(1) membership check.
   - **Space Complexity:** O(n) where n = number of employees.
2. **Top-N Highest Salaries (`SalaryRanker.kt`)**:
   - Fixed-size binary Min-Heap (`MinHeap`) for top-N salary ranking.
   - **Time Complexity:** O(m log n) where m = total employees, n = top count.
   - **Space Complexity:** O(n).
3. **Undo Delete Stack (`UndoDeleteManager.kt`)**:
   - Stack (`ArrayDeque`) managing deletion history up to max depth 10 with a 5-second validity window.
   - **Time / Space Complexity:** O(1) push/pop, O(k) space (k ≤ 10).
4. **Prefix Search Trie (`EmployeeTrie.kt`)**:
   - Trie data structure indexing employee names for instant case-insensitive prefix searching.
   - **Time Complexity:** O(L) insert, O(P + K) prefix search.
   - **Space Complexity:** O(N * L).

---

## 6. Database & Persistence

- **Local Storage:** Room KMP with Bundled SQLite Driver.
- **Entity (`EmployeeEntity`)**: Contains 19 fields including auto-generated primary key ID, personal info, metadata, and JSON/comma-separated skills mapped via `EmployeeConverters`.
- **Persistence:** All queries execute asynchronously on `Dispatchers.IO`, ensuring UI responsiveness across app restarts.

---

## 7. Testing

Comprehensive multiplatform unit tests under `shared/src/commonTest/kotlin/com/bookxpert/profilemanagement/AlgorithmAndValidationTest.kt` cover:
- Form validation rules (name, email, phone, address, future joining date, salary).
- Duplicate detection and phone normalization (handling country prefixes `91` and leading `0`).
- Min-Heap salary ranking logic.
- Undo delete stack depth and expiry.
- Prefix search Trie operations.

**Test Execution Command:**
```bash
./gradlew :shared:testAndroidHostTest
```
*(Verified: **17 passed, 0 failed**)*

---

## 8. Setup & Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/EmployeeProfileManagement.git
   ```
2. **Open in Android Studio:**
   - Launch Android Studio and select **Open**.
   - Choose the cloned project root directory (`employee`).
3. **Sync Gradle:**
   - Allow Android Studio to synchronize Gradle dependencies automatically.
4. **Run the Android App:**
   - Connect an Android device or start an emulator.
   - Click the **Run** (`▶`) button or execute:
     ```bash
     ./gradlew :androidApp:assembleDebug
     ```

---

## 9. Platform Support & Limitations

- **Android:** Fully developed, compiled, and verified on physical Android devices.
- **iOS:** Configured with iOS ARM64 and Simulator ARM64 multiplatform targets. Shared business logic, database factories, and algorithms are fully compatible with iOS. However, native iOS Simulator testing and compilation require macOS and Xcode, which are unavailable in the current Windows development environment.

---

## 10. Screenshots & Demo

*(Placeholders for UI screenshots)*

| Dashboard | Employee List | Add/Edit Form |
| :---: | :---: | :---: |
| *[Dashboard Screenshot]* | *[Employee List Screenshot]* | *[Form Screenshot]* |

| Employee Details | Filter Bottom Sheet | Settings & Theme |
| :---: | :---: | :---: |
| *[Details Screenshot]* | *[Filter Screenshot]* | *[Settings Screenshot]* |

---

## 11. Deliverables

- **GitHub Repository:** [Public Repository Link](https://github.com/your-username/EmployeeProfileManagement)
- **Android APK:** Attached to GitHub Releases or available via build output (`androidApp/build/outputs/apk/debug/androidApp-debug.apk`).
- **Demo Recording:** Available in repository documentation or via Google Drive link.
