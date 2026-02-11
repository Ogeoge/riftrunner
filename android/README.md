# RiftRunner (Android)

This directory contains the Android application source code for RiftRunner.

## Prerequisites

- Android Studio (latest stable version recommended)
- Java Development Kit (JDK) 17 or higher
- Android SDK with API level 34

## Building and Running

1.  Open this `android` directory as a project in Android Studio.
2.  Let Gradle sync and download dependencies.
3.  Select an emulator or connect a physical device (API 26+).
4.  Click the "Run 'app'" button (▶️) in the toolbar.

Alternatively, you can build and install from the command line from within the `android` directory:

```bash
# Build a debug APK
./gradlew assembleDebug

# Install the debug APK on a connected device/emulator
./gradlew installDebug
```

## Testing

The project includes unit tests and instrumentation (Compose UI) tests.

### Unit Tests

These tests run on the JVM without needing an Android device or emulator. They cover domain logic, view model logic, and data mapping.

To run unit tests from the command line:

```bash
./gradlew testDebugUnitTest
```

Test reports are generated in `app/build/reports/tests/testDebugUnitTest/`.

### Instrumentation Tests

These tests run on an Android device or emulator. They cover UI behavior and navigation.

To run instrumentation tests from the command line:

```bash
./gradlew connectedAndroidTest
```

Test reports are generated in `app/build/reports/androidTests/connected/`.

## Code Style and Formatting

This project uses **Spotless** with **ktlint** to enforce a consistent code style. It is configured to run automatically as part of the CI pipeline.

To check for formatting issues locally:

```bash
./gradlew spotlessCheck
```

To automatically apply formatting fixes:

```bash
./gradlew spotlessApply
```

## Continuous Integration (CI)

The CI pipeline is defined in `.github/workflows/android-ci.yml` (not generated in this context, but assumed to exist).

On every push and pull request, the CI server automatically runs:

1.  `./gradlew spotlessCheck` (Code Formatting Check)
2.  `./gradlew testDebugUnitTest` (Unit Tests)
3.  `./gradlew connectedAndroidTest` (Instrumentation Tests)

Builds will fail if any of these steps do not pass.
