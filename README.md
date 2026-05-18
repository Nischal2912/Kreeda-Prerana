# 🏃 Kreeda-Prerana

**Kreeda-Prerana** is a native Android application that acts as a "Digital Scout" for physical education teachers to track grassroots sports talent. 

## 📖 Problem Statement
Identifying sports talent at the grassroots level relies heavily on manual tracking, paper records, and anecdotal observation. Physical education teachers currently lack a streamlined, data-driven tool to consistently log athletic metrics over time. Without a proper digital system to track progression timelines and benchmark performances against standard qualification thresholds, students with the potential to compete at state or national levels can easily slip through the cracks.

## 🚀 Features
* **Athlete Profiles & Batch Entry:** Quickly create student profiles or add entire classes at once using the batch entry tool.
* **Built-in Trial Logger:** A high-precision digital stopwatch to accurately log sprints, jumps, and throws directly into the database.
* **Talent Curve Visualization:** A chronological timeline of an athlete's trials to easily spot performance improvements over time.
* **Dynamic Leaderboards:** Automatically sort and filter top performers across different athletic events (e.g., 100m Sprint, Long Jump).
* **Automated Badges:** Students automatically earn "District Level Ready" badges when their logged scores pass specific, predefined benchmarks.

## 🛠 Technologies Used
* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material Design 3)
* **Local Database:** Room (SQLite)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Asynchronous Programming:** Kotlin Coroutines & StateFlow
* **Routing:** Jetpack Navigation Compose

## 📱 How to Run Locally
1. Clone the repository: `git clone https://github.com/Nischal2912/KreedaPrerana.git`
2. Open the project in **Android Studio**.
3. Allow Gradle to sync the dependencies.
4. Click the **Run** button to launch the app on an emulator (API 34+) or a physical Android device.
