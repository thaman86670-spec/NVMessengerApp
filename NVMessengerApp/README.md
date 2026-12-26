# NV Messenger Android Wrapper

This project wraps `https://nvmessenger.lovable.app` as an Android app with:
- Automatic removal of the **Edit with Lovable** badge
- Runtime permissions for **Camera**, **Microphone**, **Location**, and **Notifications**
- High-priority **Messages** and **Calls** notification channels bridged to the web app's `Notification` API

## Build the APK in the cloud (no installs needed)

1. Go to [github.com](https://github.com) and create a new repository (you can sign in yourself—no need to share credentials).
2. Upload the contents of this `NVMessengerApp` folder (including the `.github` folder).
3. Open the **Actions** tab, wait for **Build Android APK** to finish, and download **NVMessenger-debug-apk** from the Artifacts section.
