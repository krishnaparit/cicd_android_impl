# 🚀 Android CI/CD with GitHub Actions & Firebase

![Android CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=github-actions&logoColor=white)
![Firebase](https://img.shields.io/badge/CD-Firebase%20App%20Distribution-FFCA28?logo=firebase&logoColor=black)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)

A professional-grade CI/CD implementation for Android projects. This repository demonstrates a fully automated pipeline that handles testing, building, signing, and distributing Android applications to testers.

## 📲 Try the App

You can join the testing group and download the latest version of the app via Firebase App Distribution:

**[Join the Testers Group](https://appdistribution.firebase.dev/i/aa9ff87b082b055d)**

## 🌟 Key Features

- **Automated Testing:** Runs Unit Tests on every Pull Request to ensure code quality.
- **Auto-Merge Workflow:** Optional GitHub CLI integration to automatically merge PRs once quality gates pass.
- **Secure Build Pipeline:**
  - Dynamic `google-services.json` injection.
  - On-the-fly Keystore decoding from GitHub Secrets.
  - Environment-aware Gradle configuration (supports both `local.properties` and CI Environment Variables).
- **Automated Distribution:** Builds and uploads signed Release APKs to **Firebase App Distribution** upon merging to the `main` branch.

## 🏗️ The CI/CD Pipeline

The pipeline is split into two primary triggers:

### 1. Pull Request Workflow (`pull_request.yml`)
- **Trigger:** Any PR targetted at `main`.
- **Steps:**
  - Setup JDK 17 (Required for modern AGP).
  - Execute `./gradlew testDebugUnitTest`.
  - Enable Auto-merge via GitHub CLI (Optional).

### 2. Release Workflow (`release_to_firebase.yml`)
- **Trigger:** Merges/Pushes to `main`.
- **Steps:**
  - Decodes `google-services.json`.
  - Decodes the `.jks` Keystore file.
  - Builds the signed Release APK using secrets.
  - Uploads the binary to the `testers` group in Firebase.

## 🛠️ Tech Stack & Tools

- **CI/CD:** GitHub Actions
- **Distribution:** Firebase App Distribution
- **Build System:** Gradle (Kotlin DSL)
- **Security:** GitHub Secrets (Environment Variables)
- **Language:** Kotlin / Jetpack Compose

## 📖 Lessons Learned

During this implementation, several critical Android CI/CD challenges were solved:
- **R8 Optimization:** Configured `optimization { enable = false }` to balance build speed and minification in CI.
- **Authentication:** Moved from basic login to **Service Account JSON** authentication for secure, headless Firebase uploads.
- **Keystore Management:** Implemented a secure way to store and decode JKS files in a CI environment without exposing sensitive files to the repository.
- **Secret Fallbacks:** Wrote custom Gradle logic to seamlessly switch between `local.properties` for local development and `System.getenv()` for CI builds.

## 🚀 How to Replicate

1. **Secrets Configuration:**
   - `FIREBASE_APP_ID`: Your Firebase Android App ID.
   - `FIREBASE_CREDENTIALS_JSON`: Service Account JSON for Firebase Admin SDK.
   - `KEYSTORE_BASE64`: Base64 encoded string of your `.jks` file.
   - `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`: Your signing credentials.
   - `FIREBASE_SERVICES_JSON`: Base64 encoded `google-services.json`.

2. **Environment Awareness:**
   Ensure your `build.gradle.kts` uses a helper function to read secrets from environment variables:
   ```kotlin
   fun getSecret(key: String): String {
       return localProperties.getProperty(key) ?: System.getenv(key) ?: ""
   }
   ```

---
*Created with ❤️ to showcase automated Android delivery.*
