# Pashu-Aahar

Pashu-Aahar is a Kotlin Android app that helps farmers create low-cost balanced cattle feed recipes from locally available ingredients such as maize, cottonseed cake, dry fodder, and mineral mix.

## Folder Structure

```text
Pashu-Aahar/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/pashuaahar/
│       │   ├── data/
│       │   │   ├── local/          # Room entity, DAO, database
│       │   │   ├── model/          # Cow, recipe, ingredient, tip models
│       │   │   └── remote/         # Firebase Firestore data source
│       │   ├── navigation/         # Navigation routes and NavHost
│       │   ├── repository/         # Offline-first repository
│       │   ├── ui/
│       │   │   ├── components/     # Reusable Compose cards and fields
│       │   │   ├── screens/        # Splash, home, profile, recipe, cost, tips, reports
│       │   │   └── theme/          # Material 3 light/dark theme
│       │   ├── utils/              # Nutrition calculator
│       │   └── viewmodel/          # MVVM state holders
│       └── res/                    # App icon, strings, theme resources
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/
```

## Dependencies

- Kotlin 2.2.10
- Android Gradle Plugin 9.0.1
- Jetpack Compose with Material 3
- Navigation Compose
- ViewModel and lifecycle runtime Compose
- Room 2.8.4 for offline saved reports
- Firebase Analytics and Firestore
- MPAndroidChart 3.1.0 for bar and pie charts
- Kotlin coroutines Play Services integration

## Firebase Setup

1. Create a Firebase project.
2. Add an Android app with package name `com.pashuaahar`.
3. Download `google-services.json`.
4. Place it at `app/google-services.json`.
5. In `app/build.gradle.kts`, add this plugin to the `plugins` block after adding the JSON file:

```kotlin
id("com.google.gms.google-services")
```

The app already includes Firebase SDK dependencies and gracefully works offline if Firebase is not configured.

## Build And Run

Open the folder in Android Studio, sync Gradle, and run the `app` configuration on an emulator or Android device.

Command-line build:

```powershell
.\gradlew.bat assembleDebug
```

## Implemented Features

- Splash screen with logo, app name, loading animation, and 2-second navigation.
- Material 3 home dashboard with agriculture-themed feature cards.
- Cow profile form with breed dropdown and field validation.
- Dynamic feed recipe calculator based on breed, weight, and milk yield target.
- Nutrition summary with protein, energy, daily cost, and dummy AI recommendation.
- Cost tracker with daily/monthly savings, MPAndroidChart bar chart, and pie chart.
- Veterinary tips with practical hygiene, fodder, water, and vaccination guidance.
- Saved feed reports stored locally using Room.
- Offline-first repository with best-effort Firebase Firestore sync.
- MVVM architecture, Compose state handling, loading states, snackbars, and dark mode support.
