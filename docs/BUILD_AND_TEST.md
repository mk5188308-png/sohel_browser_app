# Build and test

1. Confirm the Cloudflare Worker is deployed and its public config response does not expose private Admin fields or the User Panel source.
2. Sign in to the separately hosted Netlify Admin Panel and confirm its API URL points to the deployed Worker.
3. Save the User Panel JavaScript through the Admin Panel's UserScript upload section.
4. Push this Android-only project to GitHub `main` (or manually run the Android build workflow).
5. Download the `SOHEL-VAI-BROWSER-APK` artifact from the successful GitHub Actions run.
6. Install the APK and test the address bar, Google search, back/forward, new tabs, tab switcher, menu, logo, and home shortcuts.
7. Test each supported HTTPS host and verify that the latest User Panel saved through the Admin Panel is loaded from the Worker.
8. Change Browser App Control settings in the Admin Panel and verify that the home page reflects the public settings after its refresh interval.

The GitHub repository contains only Android app files and the build workflow. The Admin Panel is hosted separately, the User Panel source is saved in the Worker, and the Worker source remains managed in Cloudflare.
