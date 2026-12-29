<div align="center">
  <img src="store/ic_launcher_512.png" alt="HomeClean Logo" width="120" height="120">
  <h1>HomeClean</h1>
  <p><strong>Your intelligent companion for planning, tracking, and automating home cleaning and maintenance chores.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%--37)-blue.svg" alt="Platform">
    <img src="https://img.shields.io/badge/Kotlin-2.0%2B-purple.svg" alt="Kotlin">
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-brightgreen.svg" alt="Jetpack Compose">
    <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20Room-orange.svg" alt="Architecture">
    <img src="https://img.shields.io/badge/License-MIT-lightgrey.svg" alt="License">
  </p>
</div>

---

## 🏠 About HomeClean

**HomeClean** is a modern, privacy-focused Android application designed to take the mental load out of household chores and maintenance. Whether you're managing a busy household, keeping track of deep-cleaning cycles, or planning seasonal home maintenance, HomeClean provides robust scheduling, smart notifications, and detailed tracking—all running locally on your device with zero cloud dependencies.

---

## ✨ Key Features

### 🛋️ Room & Zone Management
* Organize tasks by specific rooms (Kitchen, Bathroom, Living Room, Bedroom, Garage, etc.).
* Personalize rooms with predefined icons or custom photos from your device gallery.

### 🔄 Flexible Repeating Schedules
* Configure chores to repeat **Weekly**, **Bi-Weekly**, **Monthly**, **Yearly**, or define custom intervals (days, weeks, months, years).
* Choose exact days of the week, specific calendar dates of the month, or manual tracking.
* **Planning Rules:** Choose between a **Fixed Schedule** (due dates stay on regular calendar intervals) or **Shift from Completion** (next due date calculates dynamically from when you actually finished the task).

### ✅ Subtasks & Interactive Checklists
* Break complex chores (e.g., *"Deep Clean Kitchen"*) down into bite-sized subtasks with progress tracking.
* Add notes, tips, or product instructions to any task.

### ⏰ Smart Reminders & WorkManager
* Background notification checks powered by Android's **WorkManager**.
* Configure global daily reminder times or per-task reminders.
* Flexible reminder modes: *Due Date Only* or *Until Done* (with configurable repeat caps).

### 🏖️ Vacation Mode
* Going away? Easily enable Vacation Mode to pause all notifications and active schedule shifts while you're away.

### 📊 Data Export, Backup & Professional PDF Reports
* **JSON Backup & Restore:** Securely backup your entire house configuration, rooms, task history, and photos, and restore them anytime.
* **CSV Export:** Export your task lists for spreadsheet analysis.
* **PDF Report Generation:** Generate beautifully formatted, multi-page PDF reports of your cleaning schedules and task history directly on your device.

---

## 🛠️ Tech Stack & Architecture

HomeClean is built using modern, production-grade Android development best practices:
* **UI:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material 3](https://m3.material.io/) design system and Edge-to-Edge support.
* **Architecture:** Unidirectional Data Flow (UDF) with reactive Kotlin `StateFlow` and Jetpack ViewModels.
* **Persistence:** [Room Database](https://developer.android.com/training/data-storage/room) with KSP annotation processing and automated migration support.
* **Background Processing:** [WorkManager](https://developer.android.com/training/background/work-manager) for reliable background reminder checks.
* **Data Interchange:** `kotlinx.serialization` for robust JSON backup serialization.
* **Reporting:** Native Android `PdfDocument` API for zero-dependency high-performance PDF rendering.

---

## 🚀 Getting Started / Building from Source

### Prerequisites
* **Android Studio:** Latest stable release.
* **SDK:** Android 17 (API 37) SDK installed.
* **Java:** JDK 17.

### Step-by-Step Build Instructions
1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/HomeClean.git
   cd HomeClean
   ```
2. **Open in Android Studio:**
   Launch Android Studio and select *Open* pointing to the `HomeClean` directory.
3. **Gradle Sync:**
   Android Studio will automatically sync Gradle dependencies.
4. **Run the App:**
   Select an emulator or physical device (running Android 8.0 Oreo / API 26 or higher) and click **Run `app`**.

---

## 📄 License

Distributed under the MIT License. See [LICENSE](LICENSE) for more information.
