# NEXORA-AI Android APK

`apk/NEXORA-AI.apk` (78 MB, verified signed debug APK) is built on the server, **however Google AI Studio's web file explorer automatically hides `.apk` binary files** from the sidebar tree.

## How to Download Your APK File

1. **Inside Google AI Studio (Fastest):**
   Open the **Settings** menu (gear icon at the top) and choose **Generate APK** / **Generate AAB**.

2. **One-Click Cloud APK via GitHub (No PC Setup Needed):**
   - Click **Push to GitHub** in Google AI Studio.
   - Open your GitHub repository → **Actions** tab → **Build NEXORA-AI Debug APK**.
   - Click the completed workflow run and download **`NEXORA-AI-apk`** (`NEXORA-AI.apk`) directly to your phone or computer.

3. **Local Build from Exported ZIP:**
   - Export the project as a ZIP from Google AI Studio and unzip it.
   - Run:
     ```bash
     base64 -d debug.keystore.base64 > debug.keystore
     ./gradlew :app:exportApkToProject
     ```
   - Your APK will be created right here at `apk/NEXORA-AI.apk` (and `app/build/outputs/apk/debug/app-debug.apk`).

## Companion Website Files
- **Full Matching Web App (All Android Sections + Programming):** `website/nexora-app.html`
- **APK Installer & Download Page:** `nexarvis-download.html`
- **Showcase Website:** `website/index.html`
