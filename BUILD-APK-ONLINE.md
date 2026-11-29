# Build LIFE QUEST APK automatically in GitHub Actions

This project includes `.github/workflows/android-apk.yml` to build a debug APK online. It builds on GitHub's runner; no Android Studio/SDK is needed on your PC.


## One-time setup
1. Create/sign in to a GitHub account.
2. Create a new repository (e.g. `life-quest-android`). You can choose Private.
3. Upload the contents of this folder to the repository root (including `.github` folder). Or use GitHub's web upload: Add file > Upload files.
4. Commit the files to the repository's default branch.

## Build the APK
1. Open the repository on GitHub.
2. Select the **Actions** tab.
3. Select **Build LIFE QUEST APK** on the left.
4. Click **Run workflow** > **Run workflow**.
5. Wait for the run to finish with a green check.
6. Open that completed run; under **Artifacts**, download **LIFE-QUEST-debug-apk**.
7. Extract the downloaded artifact ZIP; it contains `app-debug.apk`.
8. Send `app-debug.apk` to your Android phone and install it. If Android asks, allow installation from that source.

This is a debug APK, suitable for personal installation/testing. The workflow does not publish the app to Google Play.
