# Cloudflare Worker deployment

This is the supplied Worker with one security correction: anonymous config/bootstrap responses omit `vipPasscode`; authenticated Admin GET still receives the full config and panel JS.

Deploy this file as the Worker entry point and keep the existing D1 binding named `DB`. Configure the secret `ADMIN_SETUP_KEY` before first-admin setup. Do not paste secrets into source code.

After deployment, verify `/health`, then open `/setup` once to create the first administrator. The setup endpoint closes after the first admin is created.

The Worker currently uses wildcard CORS and has no rate limiter or device-control command channel. Put Cloudflare rate limiting / WAF rules in front of authentication endpoints before public production use.
