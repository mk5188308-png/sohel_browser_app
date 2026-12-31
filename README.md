# SOHEL VAI BROWSER

This repository contains the public Android browser source and its logo. GitHub Actions builds the Android APK automatically; you do not need Android Studio on your phone or computer to build it.

## Repository layout

- `android-app/` — Android application source code (the actual app project).
- `github-browser-only/` — public browser branding/logo and notes for this GitHub repository.
- `.github/workflows/android-build.yml` — GitHub Actions workflow that builds the APK.

Private Admin Panel, Cloudflare Worker source, User Panel JavaScript, database credentials, and secrets are intentionally excluded from this repository.

## Upload to GitHub

Upload the **contents of this ZIP** to the root of a new repository named `SOHEL-VAI-BROWSER`. Keep the folders at the root exactly as shown. Do not upload the outer ZIP as a single file.

## Download the Android app without Android Studio

1. Open the GitHub repository and select the **Actions** tab.
2. Open the latest successful **Build SOHEL VAI Browser APK** run.
3. Under **Artifacts**, download `SOHEL-VAI-BROWSER-APK` and extract it. The APK is `app-debug.apk`.
4. On Android, allow installation from the browser/file manager if prompted, then open the APK to install.

For a permanent download link, create and push a tag such as `v2.0.1`. When the workflow succeeds, GitHub creates a Release containing `app-debug.apk`. Download it from the repository's **Releases** page.

## Notes

- The first GitHub Actions build may take several minutes.
- GitHub does not install an Android source project directly. GitHub Actions must compile the source into an APK first.
- This workflow creates a debug APK for testing, not a Play Store release-signed APK.
- Remote Admin/Worker features still depend on the separately deployed service and its API configuration.
