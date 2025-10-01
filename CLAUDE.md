# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Android application project named "sms foward" (SMS forward) - currently in initial template stage with basic navigation architecture.

## Build System

**Gradle with Kotlin DSL** (`.kts` files)
- Wrapper: Gradle via `./gradlew`
- Android Gradle Plugin: 8.12.3
- Kotlin: 2.0.21
- Build configuration uses version catalogs (`gradle/libs.versions.toml`)

## Essential Commands

```bash
# Build the project
./gradlew build

# Clean and rebuild
./gradlew clean build

# Install debug APK on connected device/emulator
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests "org.terukusu.smsfoward.ExampleUnitTest"

# Check for dependency updates
./gradlew dependencyUpdates

# Lint checks
./gradlew lint

# Generate APK
./gradlew assembleDebug
./gradlew assembleRelease
```

## Project Structure

- **Package**: `org.terukusu.smsfoward`
- **Min SDK**: 27 (Android 8.1)
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11

## Architecture

**Navigation Component Architecture**
- Single activity with multiple fragments
- MainActivity hosts navigation graph
- Navigation defined in `res/navigation/nav_graph.xml`
- Currently has FirstFragment and SecondFragment as placeholders

**View Binding**
- Enabled for type-safe view references
- Access views through generated binding classes

## Key Dependencies

- AndroidX Core KTX
- AndroidX AppCompat
- Material Design Components
- ConstraintLayout
- Navigation Component (Fragment & UI KTX)
- JUnit for unit testing
- Espresso for UI testing

## Development Notes

When implementing SMS functionality:
- Add necessary permissions to AndroidManifest.xml (`RECEIVE_SMS`, `READ_SMS`, `SEND_SMS`)
- Request runtime permissions for Android 6.0+ (API 23+)
- Consider implementing SMS BroadcastReceiver for incoming messages
- Handle Android 12+ (API 31+) restrictions on SMS/Call Log permissions