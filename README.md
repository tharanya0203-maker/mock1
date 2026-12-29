# FoodPrep — Emergency Food Preparation and Readiness

A native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** using a clean layered architecture (`domain` / `data` / `ui` / `di`) for planning, tracking, and rotating emergency household food and water supplies completely offline.

## Features

- **Readiness Dashboard**: Live 0–100% readiness score ring combining food calories (45%), water reserves (35%), and checklist completion (20%), with expiry penalties, priority alerts, and a FIFO rotation queue.
- **Emergency Pantry (Food & Water Inventory)**: Full CRUD tracking for shelf-stable food items (quantity adjustments, expiry status badges, category filters, search, storage locations) and water reserves (6-month rotation reminders and one-tap rotate logging).
- **Supply Plan Calculator**: Adjust adults, children, seniors, pets, climate, and target duration (3, 7, 14, 30, or 90 days) to calculate exact calorie and water requirements plus recommended staple quantities with one-tap add to pantry.
- **Readiness Checklists**: Categorized emergency preparedness checklists (Power Outage, Water & Sanitation, Storage & Rotation, Grab-and-Go Kit) with custom task creation, completion tracking, and reset.
- **Offline Safety Guides**: Searchable, expandable reference guides covering power-outage fridge/freezer safety, water disinfection, FIFO storage rotation, shelf-life timelines, and off-grid cooking safety.

## Architecture

```
app/src/main/java/com/foodprep/app/
├── FoodPrepApplication.kt          # Application entry point
├── MainActivity.kt                 # Edge-to-edge Compose host
├── di/AppContainer.kt              # Manual dependency injection container
├── domain/
│   ├── model/                      # Pure Kotlin domain models & enums
│   ├── repository/                 # Repository interface
│   └── usecase/                    # Readiness & supply plan calculation use cases
├── data/
│   ├── local/                      # DataStore Preferences + Gson persistence & seed data
│   └── repository/                 # FoodPrepRepository implementation
└── ui/
    ├── theme/                      # Material 3 light/dark color system & typography
    ├── components/                 # Reusable Compose components
    ├── navigation/                 # Navigation Compose destinations & bottom bar host
    └── screens/                    # Dashboard, Pantry, Calculator, Checklist, Guides (MVVM)
```

## Build Configuration

- **Android Gradle Plugin**: `9.1.1` (built-in Kotlin support)
- **Gradle**: `9.5.0`
- **Kotlin / Compose Compiler**: `2.2.20`
- **Compose BOM**: `2025.12.00` (Material 3 `1.4.0`)
- **Min / Target / Compile SDK**: `26` / `36` / `36`
- **JDK**: `17`
- **Persistence**: `androidx.datastore:datastore-preferences:1.1.7` + `gson:2.11.0`

## Running & Testing

```powershell
# Generate / run debug APK build
.\gradlew.bat assembleDebug

# Run JVM unit tests
.\gradlew.bat testDebugUnitTest
```

Open this folder (`Mock1`) directly in Android Studio to run on an emulator or physical Android device (API 26+).
