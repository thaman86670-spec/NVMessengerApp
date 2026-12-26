# NV Messenger (iOS / Xcode)

SwiftUI `WKWebView` wrapper for `https://nvmessenger.lovable.app`.

## Setup in Xcode
1. Open **Xcode** → **File** → **New** → **Project**.
2. Select **iOS** → **App**.
3. Set **Product Name** to `NVMessenger`, **Interface** to `SwiftUI`, **Language** to `Swift`.
4. Replace/add these files from `NVMessenger/` into your Xcode project target:
   - `NVMessengerApp.swift`
   - `ContentView.swift`
   - `WebView.swift`
5. Add the privacy keys from `Info.plist` under your target's **Info** tab if your app uses camera, microphone, or photo library access.
6. Select an iPhone Simulator or device and press **⌘R**.
