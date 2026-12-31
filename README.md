# SOHEL VAI BROWSER — Android Studio source project

This ZIP contains an Android Studio project, the supplied User Panel JavaScript (with its userscript header removed, an explicit four-host guard added, and the API base changed to the Unified Worker), the supplied Admin Panel (with the Browser tab switch bug fixed), and the supplied Cloudflare Worker with public `vipPasscode` filtering.

## Build
1. Install Android Studio (Ladybug or newer) and Android SDK Platform 35.
2. Open this folder (`SOHEL_VAI_BROWSER`) in Android Studio.
3. Allow Gradle sync; use JDK 17.
4. Run the `app` configuration on an Android device (Android 6.0+).
5. To make an APK: Build → Build Bundle(s) / APK(s) → Build APK(s).

## First setup
1. Deploy `worker/worker.js` to the existing Cloudflare Worker. Keep D1 binding named `DB`.
2. Add `ADMIN_SETUP_KEY` as a Worker secret before creating the first admin.
3. Visit `https://sohel-vai-unified-api.mk5188308.workers.dev/setup` once and create the admin account. Setup closes after the first admin exists.
4. Open SOHEL VAI BROWSER → Admin and sign in. Upload/save your current User Panel JS in the UserScript Upload tab.
5. Open one of the supported HTTPS sites from the browser. The app requests `/v1/panel/bootstrap` and runs the saved panel JS on that page.

## Supported sites
- `dkwin9.com`
- `18bdwin24.com`
- `bdwin24.one`
- `www.hgzy36.com`

The same host allowlist is present in the Android app and Worker. If you add a host, update both.

## Important limitations / security notes
- This is a **source project ZIP**, not a compiled APK. An Android SDK/Gradle build environment is required to compile an APK.
- The Browser Control tab in the supplied Admin Panel edits home/welcome content fields; the supplied Worker does not implement remote device commands such as remote refresh/navigation. This project does not claim those commands exist.
- The User Panel remains the original supplied panel logic; only the API URL and host execution guard were adjusted.
- The app injects on the top-level page after navigation. Cross-origin iframe injection is not guaranteed by this initial WebView integration; the original script's iframe relay may therefore have reduced coverage compared with a full userscript manager.
- Admin API authentication is bearer-token based. Use a strong unique admin password and configure Cloudflare rate limiting/WAF. The Worker currently retains wildcard CORS.
- Public config/bootstrap responses now omit `vipPasscode`; admin-authenticated config reads retain it. Do not treat a client-side passcode as secure authentication.
- No APK has been generated or device-tested in this environment.
