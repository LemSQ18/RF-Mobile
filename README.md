# RF Auto Spa POS — Android APK (v1.1)

This folder compiles `app/src/main/assets/rf_android_ui.html` into an installable Android `.apk` using **GitHub Actions** (no Android Studio needed on your PC).

## What's Included in v1.1

- **Latest POS UI (`rf_android_ui.html`)**: Includes Basic Wash, IGC Spray Wax, Soft99 Polish, Motorcycles (`Regular` & `Big Bike` with Rupes Wax and Graphene Coating), Decon Wash packages, Premium Auto Detailing (`Exterior`, `Interior`, `Full`, `Graphene Coating`), and Other Services (`Bac to Zero`, `Glass Acid Rain Removal`, `Headlight Polish`, `Asphalt Removal`, `Black Trim Restoration`, `Engine Wash`).
- **Camera & Gallery Proof Picker**: Upgraded Android WebView file chooser supports direct camera capture or gallery selection for GCash payment proof photos.
- **Sync & Summary Fixes**: Syncs split-map detailing pricing from PC and keeps local ticket edits reflected immediately in Shift Summary.

## How to Build & Install on Your Phone

1. Create a new repository on **GitHub** (public or private).
2. Upload **all files and folders** from this package into the repository root (make sure the hidden `.github/workflows/build-apk.yml` folder is included).
3. On GitHub, open the **Actions** tab and wait ~1–2 minutes for **Build RF Auto Spa Android APK** to finish with a green check mark.
4. Click the finished workflow run, scroll down to **Artifacts**, download **`RF-AutoSpa-POS-APK`**, extract **`RF-AutoSpa-POS.apk`**, and tap it on your Android phone to install.

## Connecting to Your Shop PC

1. Open **RF Auto Spa POS** on your phone.
2. Tap **Shift Summary** at the bottom.
3. Under **PC WI-FI SYNC**, enter the green `http://...` link shown on your Windows PC POS (for example `http://192.168.1.8:8080`) and tap **Save & Sync**.
4. You can still log tickets, mark payments, and finish washes even when the PC is turned off—everything is saved on your phone and pushes automatically to the PC as soon as it turns on.
