SOHEL VAI Browser — Community Edition

Files:
- index.html: browser-style community home page
- manifest.webmanifest: installable PWA metadata
- sw.js: same-origin offline cache
- icons/: 192px and 512px app icons

How to test:
1. Extract the ZIP.
2. Upload the files to a static HTTPS host (Netlify, GitHub Pages, Cloudflare Pages, etc.).
3. Open the hosted index.html in Chrome/Lemur Browser.
4. Use browser menu > Add to Home screen / Install app if the browser offers it.

Admin API integration:
- Reads GET https://sohel-vai-unified-api.mk5188308.workers.dev/api/admin/panel-config
- Existing fields used: panelName, subTitle, tgText, tgUrl, urlDkwin, urlBdwin18, urlBdwinOne, urlHgzy, emblemUrl.
- New browser-specific fields are supported by the page but the supplied Admin Panel does not yet expose editors for them. We will add those controls when updating the Admin Panel: browserTitle, browserLogoUrl, welcomeTitle, welcomeSubtitle, welcomeText, telegramTitle, telegramText, telegramButtons (5), platformButtons (3), popupButtons (10), benefitsTitle, benefitsText, joinTitle, joinText, memberCount, memberLabel, memberSub, aboutTitle, aboutText, footerBrand, footerSubtitle, copyright, footerNote.

Limitations:
This is an installable web app/PWA shell, not a native Android browser APK. The OS browser remains responsible for real tab management, full browsing history, downloads and arbitrary website rendering. Search and website links open in browser tabs to avoid iframe restrictions on third-party websites.
