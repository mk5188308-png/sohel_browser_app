# Build and test checklist

- [ ] Deploy updated Worker and verify `/health` reports version 2.0.0.
- [ ] Confirm D1 binding `DB` and `ADMIN_SETUP_KEY` secret are configured.
- [ ] Create first admin at `/setup`.
- [ ] Confirm Admin Panel login, VIP user creation/list/status, and config save.
- [ ] Save the full User Panel JS through UserScript Upload.
- [ ] Confirm public `GET /api/admin/panel-config` does not contain `vipPasscode`.
- [ ] Confirm `POST /v1/panel/bootstrap` for each allowed host returns `allowed: true` and non-empty `bootstrapJs`.
- [ ] Confirm a non-allowlisted host returns 403.
- [ ] Build and install on a real Android device; verify browser back/reload/address entry and script panel.
- [ ] Test each site, iframe behavior, login, panel UI, and config refresh before distributing.
