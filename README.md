# Counter App Android

Simple counter: **+** button on top, the number in the center, **−** button at the bottom.

- On first launch you name a **session**; the count is saved to a local SQLite
  database on every press, so it survives closing the app or restarting the phone.
- **Clear** (top right) deletes the session and its count, then asks for a new session name.

Every push to `main` builds the APK with GitHub Actions. Download it from the
**Releases** page (or the workflow run's artifacts) and install it on your phone.
