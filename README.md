# Android To-Do App — Walkthrough & Build Guide

## ✅ What Was Built

A complete **personal Android To-Do List app** using **Kotlin + Jetpack Compose + Room DB**.

### Features Implemented

| Feature | Implementation |
|---|---|
| First-launch setup | Time picker → saves daily reminder time |
| Dashboard | Today's date + task list with delete |
| Add Task | Name input + time picker → saves to Room DB |
| Task notifications | AlarmManager fires at exact task time |
| "Start" button | Notification action → cancels vibration, deletes task |
| Vibration reminders | Every 1 min until Start pressed (chained AlarmManager) |
| Daily reminder | WorkManager periodic worker at user's chosen time |
| Boot persistence | BootReceiver re-schedules all pending alarms |
| Permissions | POST_NOTIFICATIONS (API 33+), VIBRATE, EXACT_ALARM |

### Project Structure

```
d:\Android TO-DO\
├── build.gradle.kts              # Root Gradle config
├── settings.gradle.kts           # Project settings
├── gradle.properties             # JVM & AndroidX flags
├── gradle/wrapper/               # Gradle 8.11.1 wrapper
└── app/
    ├── build.gradle.kts          # App dependencies (Compose, Room, WorkManager)
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml   # Permissions & receivers
        ├── res/                  # Strings, themes, colors, icons
        └── java/com/todo/personal/
            ├── MainActivity.kt        # Entry point + NavHost
            ├── TodoApplication.kt     # App-wide singletons
            ├── data/                  # Room DB layer
            │   ├── Task.kt            # Entity
            │   ├── TaskDao.kt         # DAO
            │   ├── AppDatabase.kt     # DB singleton
            │   ├── TaskRepository.kt  # Repository
            │   └── PreferencesManager.kt
            ├── viewmodel/
            │   └── TodoViewModel.kt   # UI state management
            ├── ui/
            │   ├── SetupScreen.kt     # First-launch setup
            │   ├── DashboardScreen.kt # Home screen
            │   ├── AddTaskScreen.kt   # Task creation
            │   └── theme/             # Material3 theme
            ├── notification/
            │   ├── AlarmScheduler.kt          # Alarm scheduling
            │   ├── NotificationHelper.kt      # Notification builder
            │   ├── TaskAlarmReceiver.kt       # Task time trigger
            │   ├── TaskStartReceiver.kt       # Start button handler
            │   ├── VibrationReminderReceiver.kt # 1-min vibration chain
            │   └── BootReceiver.kt            # Reboot recovery
            └── worker/
                └── DailyReminderWorker.kt     # Daily reminder
```

---

## 📱 How to Open in Android Studio

1. Open **Android Studio**
2. Click **File → Open**
3. Navigate to `d:\Android TO-DO` and click **OK**
4. Wait for **Gradle sync** to complete (may take a few minutes on first open)
5. Connect a device or start an emulator (API 26+)
6. Click **Run ▶** to launch the app

---

## 🔐 Step-by-Step: Build a Signed APK

### Method 1: Android Studio GUI (Recommended)

#### Step 1: Generate a Signing Key

1. In Android Studio, go to **Build → Generate Signed Bundle / APK**
2. Select **APK** → click **Next**
3. Under Key store path, click **Create new...**
4. Fill in the form:

| Field | Value |
|---|---|
| **Key store path** | Choose a safe location, e.g. `D:\my-keystore.jks` |
| **Password** | Your keystore password (remember this!) |
| **Alias** | `todo-key` |
| **Key password** | Your key password |
| **Validity (years)** | `25` |
| **First and Last Name** | Your name |

5. Click **OK** to create the keystore

#### Step 2: Build the Signed APK

1. After creating the keystore, you're back in the signing dialog
2. Your keystore path, passwords, and alias should be filled in
3. Click **Next**
4. Select build variant: **release**
5. Select signature version: ✅ **V1 (Jar Signature)** and ✅ **V2 (Full APK Signature)**
6. Click **Create**
7. Wait for the build to complete

#### Step 3: Find Your APK

- The signed APK will be at: `d:\Android TO-DO\app\release\app-release.apk`
- Android Studio will show a notification with a **locate** link when done

---

### Method 2: Command Line

#### Step 1: Generate a Keystore

```bash
keytool -genkey -v -keystore D:\my-keystore.jks -keyalg RSA -keysize 2048 -validity 9125 -alias todo-key
```

Follow the prompts to set passwords and identity info.

#### Step 2: Create `keystore.properties` (DO NOT commit to Git)

Create `d:\Android TO-DO\keystore.properties`:

```properties
storeFile=D:/my-keystore.jks
storePassword=your_keystore_password
keyAlias=todo-key
keyPassword=your_key_password
```

#### Step 3: Update `app/build.gradle.kts`

Add signing config before `buildTypes`:

```kotlin
// Load keystore properties
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = java.util.Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(keystorePropertiesFile.inputStream())
}

android {
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            // ...
        }
    }
}
```

#### Step 4: Build the APK

```bash
cd d:\Android TO-DO
gradlew.bat assembleRelease
```

The signed APK will be at `app\build\outputs\apk\release\app-release.apk`.

---

## ⚠️ Important Notes

> **⛔ Never lose your keystore file or passwords!** You need them to update the app. Back up `my-keystore.jks` securely.

> **💡 Tip:** To install the APK on your phone: transfer it via USB/email and enable **"Install from unknown sources"** in your phone settings.
