# Dialer App 📞

A sleek, modern Android calling application built with **Kotlin** and **Jetpack Compose**. This project serves as a demonstration of Android fundamentals, UI handling, and state management using the MVVM architecture.

---

## 🎯 Objective

The primary goal of this app is to simulate a basic call flow with realistic screen transitions, demonstrating proficiency in managing complex UI states without requiring actual SIM/backend integration.

## 🏗 Approach & Architecture

The application is built using the **MVVM (Model-View-ViewModel)** architecture to ensure a clean separation of concerns:

- **Model layer**: Defines the core data structures such as `CallState` (a sealed class mapping exactly to the app's routing states), `CallLog` for history tracking, and `ContactUtils` for simulating caller names.
- **ViewModel layer (`CallViewModel`)**: Acts as the single source of truth for the app's state. It uses Kotlin Coroutines and `StateFlow` to manage everything independently of the UI. This includes handling call timers, simulated delays for ringing, and toggles for mute/speaker functions.
- **View layer (Jetpack Compose)**: Completely declarative UI built with Jetpack Compose. A central `NavHost` automatically and reactively transitions between the 4 main screens (Dial Pad, Outgoing, Incoming, Active) by simply observing the `CallState` emitted by the ViewModel.

### Why this approach?

Managing call states can easily become a tangled web of callbacks. By using a `sealed class` for state (`Idle`, `Calling`, `Ringing`, `Active`, `Ended`) alongside `StateFlow`, the UI simply observes and reacts to changes. This guarantees that if a call is abruptly ended (e.g., from the Active screen), the ViewModel instantly flips the state to `Ended` -> `Idle`, and the Navigation graph immediately pops back to the Dial Pad, completely preventing edge-case bugs.

---

## ✨ Features Implemented

### Core Requirements:

1. **Dial Pad Screen**: Fully functional numeric keypad with localized formatting, backspace, and a pulsing dial button.
2. **Outgoing Call**: Displays dialed number with a "Calling..." status and an end call option.
3. **Incoming Call**: Features a "Simulate Incoming" button on the dial pad to trigger a realistic incoming call delay, complete with a pulsing radar animation and Accept/Reject actions.
4. **Active Call**: Once a call begins, a live coroutine-backed call timer starts tracking the duration. Includes visual UI toggles for Mute and Speaker.

### ⭐ Standout Features (Bonus):

- **Interactive Call History**: When the dial pad is empty, it dynamically overlays your recent call history (Missed, Accepted, Outgoing) complete with timestamps and durations. Tapping a log instantly repopulates the dialer.
- **Dynamic Colorful Avatars**: Instead of generic grey placeholder icons, the app extracts the contact's initials (e.g., "Rahul Sharma" → "RS") and generates a vibrant, dynamically colored circle avatar.
- **Contact Name Mapping**: A hardcoded utility maps demo dummy phone numbers (e.g., `9876543210`) to realistic names to make the simulation feel authentic.
- **Premium Dark Theme**: Built entirely with a custom phone-dialer inspired Material 3 dark theme palette for a highly polished, human-written feel.

---

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose (Material 3)
- **Architecture**: MVVM
- **State Management**: Kotlin Coroutines & StateFlow
- **Navigation**: Compose Navigation (`androidx.navigation:navigation-compose`)

---

## 🚀 How to Run

1. Clone or download this repository.
2. Open the project folder `DialerApp` in **Android Studio** (Koala or later recommended).
3. Allow Gradle to sync all dependencies (including Compose compiler and Navigation libs).
4. Connect an Android Emulator or a physical device via USB Debugging.
5. Click the green **Run** (▶️) button in Android Studio, or build via terminal:
   ```bash
   ./gradlew installDebug
   ```

_Note: This app does not require actual SIM integration, phone permissions, or a backend server._
