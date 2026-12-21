# CassetteDeck

A tactile Android music album library built with **Jetpack Compose** and **Material 3 Expressive** (`androidx.compose.material3:material3:1.5.0` via Compose BOM `2026.12.00`).

## Features
- **Vertical Cassette Spines:** Albums line up upright on cassette shelves showing only their rotated spine, accent stripe, and catalog code (`C-01`, `C-02`, ...).
- **Two-Tap Expressive Interaction:**
  1. **First tap** swipes the cassette smoothly upward using `MotionScheme.expressive()` spatial spring physics and reveals the album cover spotlight card.
  2. **Second tap** (on the raised spine or spotlight card) launches the album directly in the Spotify app (with browser fallback).
- **Manual Album Entry:** Tap **Add Album** to enter the album name, artist name, Spotify link, spine color, and album cover (either picked from your phone gallery or pasted as an image URL).
- **Offline Local Storage:** Albums and gallery-picked covers are stored locally on-device.

## How to Compile

### Option 1: Android Studio (Local)
1. Unzip `CassetteDeck-Android-App.zip`.
2. Open the `CassetteDeck` folder in **Android Studio** (Panda 3 / 2025.3.3+ with Android SDK 37 & JDK 17).
3. Wait for Gradle Sync to finish, then click **Build → Build Bundle(s) / APK(s) → Build APK(s)** or run directly on your Android phone via USB debugging.

### Option 2: GitHub Actions (No Android Studio Required)
1. Create a new GitHub repository and upload the contents of the `CassetteDeck` folder (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab in GitHub and run **Build CassetteDeck Debug APK** (or push to `main`).
3. Download the compiled `CassetteDeck-debug-apk` artifact and install `app-debug.apk` on your Android phone.
