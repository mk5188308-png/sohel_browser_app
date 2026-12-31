# SOHEL VAI BROWSER — Android Browser App

This repository is for the Android browser application only. It is intentionally separate from the Admin Panel and the User Panel source code.

## Architecture

- **GitHub:** Android app source, launcher icon, and GitHub Actions build workflow only.
- **Netlify:** Host the Admin Panel separately. Open it using its private URL and protect it with the Admin login. The browser app does not show an Admin button or embed the Admin Panel.
- **Cloudflare Worker:** Keep the Worker deployed directly in Cloudflare. The Admin Panel saves the User Panel JavaScript (`panelJs`) to the Worker. The browser requests the saved script from `/v1/panel/bootstrap` only when the current HTTPS hostname is in the allowlist.
- **Browser home controls:** The home page reads public browser settings from `/api/admin/panel-config` and refreshes them every 15 seconds. It applies the browser title, logo URL, welcome title/subtitle, footer text, and platform shortcut buttons when those values are present in the saved configuration.

## Before building the APK

1. Confirm the Cloudflare Worker is deployed at `https://sohel-vai-unified-api.mk5188308.workers.dev`.
2. Confirm its public `GET /api/admin/panel-config` response omits private fields such as `vipPasscode`. The public response must not include the saved `panelJs` source.
3. Confirm `POST /v1/panel/bootstrap` validates the HTTPS host and returns the saved `bootstrapJs` only for approved hosts.
4. Open the separate Netlify Admin Panel, sign in, confirm its API URL points to the Worker above, then save the User Panel code in the UserScript upload section.
5. The Netlify Admin Panel URL is deliberately not embedded in the browser app. Keep it private and use the Admin login; do not add an Admin shortcut to the public browser home page.

## Build APK using GitHub Actions

1. Upload the contents of this project to the `main` branch of your GitHub repository.
2. Open **Actions** → **Build SOHEL VAI BROWSER APK**.
3. Run the workflow (or push a commit to `main`).
4. After the workflow succeeds, open its run → **Artifacts** → download `SOHEL-VAI-BROWSER-APK`.
5. Install the downloaded debug APK on your Android phone and test the supported sites.

## Browser features in this build

- Chrome-inspired dark home screen with the SOHEL VAI BROWSER logo
- Google search / URL address bar
- Back, Forward, New Tab, tab switcher, and menu
- Bookmarks and browsing history (in-memory for the current app session)
- Desktop-site toggle
- Supported-site User Panel bootstrap from Cloudflare Worker
- Public home-page configuration sync from Cloudflare Worker

## Supported HTTPS hosts

- `dkwin9.com` and `www.dkwin9.com`
- `18bdwin24.com` and `www.18bdwin24.com`
- `bdwin24.one` and `www.bdwin24.one`
- `hgzy36.com` and `www.hgzy36.com`

The Worker must use the same host allowlist. If you add or remove a supported site, update both the app and Worker allowlists.

## Important limitations

- This is Android Studio source code, not a precompiled APK. GitHub Actions builds the APK.
- This is a WebView-based browser, not Google's proprietary Chrome engine or Chrome Sync.
- The Admin Panel can control the configuration fields exposed by its Browser App Control tab and can publish the User Panel script. It cannot remotely control every native Android browser action (such as forcing another user's device to navigate or refresh) unless a separate authenticated remote-command feature is designed and added.
- User Panel injection is performed in the top-level page. Injection into cross-origin iframes is not guaranteed.
- Test the final APK on a real device before distributing it.
