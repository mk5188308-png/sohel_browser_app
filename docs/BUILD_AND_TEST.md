# Build and test

1. Set the real Netlify Admin Panel URL in `MainActivity.java` (`ADMIN_URL`).
2. Confirm Cloudflare Worker deployment and D1 binding `DB`.
3. Push changes to `main`; GitHub Actions runs `assembleDebug`.
4. Download `SOHEL-VAI-BROWSER-APK` from the successful workflow run.
5. Install and test home, Netlify Admin, supported websites, panel bootstrap, navigation, and reload.
6. Test Admin Panel save/update and confirm the browser receives the latest User Panel script.

This project does not include the Admin Panel HTML, User Panel JS, or Worker source.
