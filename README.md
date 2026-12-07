# Employee Profile Management App

A professional **Employee Profile Management** mobile application built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**, targeting Android and iOS.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Features](#3-features)
4. [Architecture](#4-architecture)
5. [Algorithms & Data Structures](#5-algorithms--data-structures)
6. [Database & Persistence](#6-database--persistence)
7. [Testing](#7-testing)
8. [Setup & Installation](#8-setup--installation)
9. [Platform Support & Limitations](#9-platform-support--limitations)
10. [Screenshots & Demo](#10-screenshots--demo)
11. [Deliverables & Links](#11-deliverables--links)

---

## 1. Project Overview

The **Employee Profile Management App** (ProfileHub) is designed as a production-ready technical assignment demonstrating advanced Kotlin Multiplatform discipline, Compose Multiplatform UI craftsmanship, local Room database persistence, robust form validation, document handling, and high-performance algorithmic operations.

It enables recruiters and HR managers to create, edit, view, search, filter, sort, export, and analyze employee profiles seamlessly across platforms.

---

## 2. Technology Stack

- **Language:** Kotlin `2.4.21`
- **Multiplatform Framework:** Kotlin Multiplatform (KMP)
- **UI Framework:** Compose Multiplatform `1.13.0` (Material 3)
- **Architecture:** MVVM (Model-View-ViewModel) with Clean Architecture separation
- **Local Database:** Room KMP `2.8.5` with SQLite bundled driver and KSP code generation (`2.3.12`)
- **Dependency Injection:** Koin `4.2.2` (Core & Compose ViewModel support)
- **Concurrency:** Kotlin Coroutines & Flow
- **Testing:** Kotlin Multiplatform Test (`kotlin-test`)

---

## 3. Features

- **Employee CRUD:** Complete creation, reading, editing, and deletion of employee records with Room database persistence.
- **Form Validation:** Real-time and field-blur (focus loss) validation with inline error messages. Submit button remains disabled until all required fields are valid.
- **Duplicate Prevention:** O(1) detection preventing duplicate employee Names, Emails, and Normalized Phone numbers, with self-exclusion rules during edits.
- **Profile Photo Picker:** Camera capture (with EXIF rotation handling) and Gallery selection with runtime permission handling, permanent denial app-settings redirect, and local file path storage in Room.
- **Resume Document Upload:** SAF document picker restricted strictly to **PDF**, **DOC**, and **DOCX** formats (rejecting images and unsupported files) with a **5 MB** maximum size limit and metadata persistence (path, filename, size, MIME type).
- **Department-Dependent Skills:** Skills chips dynamically update based on the selected Department (Engineering, HR, Sales, Finance, Design, Ops), automatically clearing invalid selections when switching departments.
- **Search, Filter & Sort:**
  - Real-time case-insensitive search across **Full Name**, **Email**, and **Department** with search match highlighting (`AnnotatedString`).
  - ModalBottomSheet filter panel supporting multi-select Departments, Employee Status (**Active** / **Inactive**), and Employment Types (**Full-Time**, **Part-Time**, **Contract**), combining categories via **AND** logic and within-category selections via **OR** logic.
  - Active filter count badge on the filter icon.
  - Six sorting options (Name A-Z/Z-A, Joining Date Newest/Oldest, Salary High/Low).
  - Stable LazyColumn scrolling position locked at the top when sorting/filtering.
- **Pagination:** Infinite-scroll cursor/page-slicing pagination (page size = 20) with a bottom loading indicator.
- **Analytics Dashboard:** Overview statistics cards (Total, Active, Inactive), department distribution summary, and Top-N Highest-Paid Employees list.
- **Configurable Top-N Stepper:** Interactive `−` and `+` stepper controls in Dashboard allowing N to be adjusted from 1 to 10 (default N = 5).
- **Undo Delete:** `ArrayDeque`-based undo stack with a 5-second snackbar undo action (maximum capacity 10).
- **PDF Report Export:** Storage Access Framework (`ACTION_CREATE_DOCUMENT`) allowing users to save PDF roster reports with default filename `Employee_Report.pdf` directly to Downloads or Documents, with an instant **OPEN** action.
- **Theme Support & Settings:** System Default, Light, and Dark theme modes with dynamic status bar contrast adjustments, accessible via the Settings gear icon.
- **Indian Rupee Formatting (₹):** Salaries formatted in Indian Rupees using Indian number grouping (lakhs and thousands, e.g. `₹75,000`, `₹3,33,333`).

---

## 4. Architecture

The project follows a modular **Kotlin Multiplatform** architecture:

```text
shared/
  src/
    commonMain/kotlin/com/bookxpert/profilemanagement/
      data/            # Repository implementations and data mappers
      data/local/      # Room database, entity, DAOs, and TypeConverters
      domain/          # Domain models, enums, repositories, and algorithms
      domain/algorithm/# DuplicateDetector, MinHeap, SalaryRanker, UndoDeleteManager, EmployeeTrie
      presentation/    # ViewModels, UI state, theme preferences, and Compose screens
      presentation/compose/ # EmployeeListScreen, EmployeeFormScreen, EmployeeDetailScreen, EmployeeDashboardScreen, SettingsScreen
      util/            # EmployeeValidator, DateFormatter, CurrencyFormatter, MediaPicker, PdfExporter
    androidMain/       # Android-specific implementations (Database builder, Camera/Gallery/Document pickers, PDF exporter)
    iosMain/           # iOS-specific implementations (Database builder, View controller, platform pickers)
    commonTest/        # Multiplatform unit tests (AlgorithmAndValidationTest)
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
   - Uses HashSets for normalized names, emails, and phone numbers (stripping spaces, dashes, parentheses, `+`, country code `91`, and leading `0`).
   - **Time Complexity:** Average O(1) membership check.
   - **Space Complexity:** O(N) where N = number of employees.
2. **Top-N Highest Salaries (`SalaryRanker.kt` / `MinHeap.kt`)**:
   - Fixed-size binary Min-Heap (`MinHeap`) for top-N salary ranking.
   - **Time Complexity:** O(M log N) where M = total employees, N = top count (1..10).
   - **Space Complexity:** O(N).
3. **Undo Delete Stack (`UndoDeleteManager.kt`)**:
   - Stack (`ArrayDeque`) managing deletion history up to max depth 10 with a 5-second validity window.
   - **Time / Space Complexity:** O(1) push/pop, O(K) space (K ≤ 10).
4. **Prefix Search Trie (`EmployeeTrie.kt`)**:
   - Trie data structure indexing employee names for instant case-insensitive prefix searching.
   - **Time Complexity:** O(L) insert, O(P + K) prefix search.
   - **Space Complexity:** O(N * L).

---

## 6. Database & Persistence

- **Local Storage:** Room KMP `2.8.5` with Bundled SQLite Driver.
- **Entity (`EmployeeEntity`)**: Contains 19 fields including auto-generated primary key ID, personal info, metadata, and comma-separated skills mapped via `EmployeeConverters`.
- **Persistence:** All queries execute asynchronously on `Dispatchers.IO`, ensuring UI responsiveness across app restarts.

---

## 7. Testing

Comprehensive multiplatform unit tests under `shared/src/commonTest/kotlin/com/bookxpert/profilemanagement/AlgorithmAndValidationTest.kt` cover:
- Form validation rules (name length, email format, phone 10 digits, address length, future joining date check, salary positivity).
- Name, Email, and Phone duplicate detection with self-exclusion during editing.
- Phone normalization (handling country prefixes `91` and leading `0`).
- Min-Heap salary ranking logic (testing datasets with top 5 and fewer than 5 items).
- Undo delete stack capacity limit eviction and expiration behavior.
- Prefix search Trie operations.

**Test Execution Command:**
```bash
./gradlew :shared:testAndroidHostTest
```
*(Verified Result: **20 PASSED, 0 FAILED**)*

---

## 8. Setup & Installation

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17 or higher
- Android SDK 37

### Build & Run Instructions (Windows / macOS / Linux)

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Priyanshu2332/EmployeeProfileManagement.git
   ```
2. **Open in Android Studio:**
   - Launch Android Studio and select **Open**.
   - Select the cloned project root directory (`EmployeeProfileManagement`).
3. **Sync Gradle:**
   - Allow Android Studio to synchronize Gradle dependencies automatically.
4. **Run Unit Tests:**
   ```bash
   ./gradlew :shared:testAndroidHostTest
   ```
5. **Build & Install Android App:**
   - Connect an Android device or start an emulator.
   - Run the app using the **Run** (`▶`) button in Android Studio or execute:
     ```bash
     ./gradlew :androidApp:assembleDebug
     ```

---

## 9. Platform Support & Limitations

- **Android:** Fully developed, compiled, and verified on physical Android devices.
- **iOS:** Configured with iOS ARM64 and Simulator ARM64 multiplatform targets. Shared business logic, database factories, and algorithms are fully compatible with iOS.
- **Testing Limitation:** Development is performed on a Windows development environment without access to macOS/Xcode. iOS Simulator builds and video recordings have not yet been executed locally due to the lack of a Mac environment.

---

## 10. Screenshots & Demo

The following screenshots demonstrate the Android application's user interface.

### Dashboard
![Dashboard](docs/screenshots/dashboard.png)

### Employee Homepage
![Employee List](docs/screenshots/homepage.png)

### Add / Edit Employee Form
![Employee Form](docs/screenshots/profile_form.png)

### Additional Screenshots

More screenshots covering employee details, filtering, settings, and other features will be added here.

## 11. Deliverables & Links

- **GitHub Repository:** [https://github.com/Priyanshu2332/EmployeeProfileManagement](https://github.com/Priyanshu2332/EmployeeProfileManagement)
- **Android Debug APK:** *[Pending Link / Release Attachment]*
- **Android Demo Video:** *[Pending Link / Recording]*
- **iOS Demo Video:** *[Pending Link - Requires macOS Environment]*
