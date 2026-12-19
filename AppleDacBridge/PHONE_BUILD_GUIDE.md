# Build and download the APK using only your Android phone

This project is source code. The APK is not included yet. GitHub Actions can compile it in the cloud, so you do not need a PC.

1. In your phone browser, open https://github.com/new and create a **Public** repository named `AppleDacBridge` (a private repository also works if Actions is enabled).
2. Extract `AppleDacBridge-AndroidStudio.zip` using your phone's Files app.
3. Open the new repository on GitHub in Chrome. Use the browser menu's **Desktop site** option if needed.
4. Choose **Add file → Upload files**. Upload the contents of the extracted `AppleDacBridge` folder, including the hidden `.github` folder and its `workflows/build-apk.yml` file. If your phone's file picker hides `.github`, create the workflow on GitHub using **Add file → Create new file** and name it `.github/workflows/build-apk.yml`, then paste the contents from the included file.
5. Commit the files to the `main` branch.
6. Open the repository's **Actions** tab. Select **Build Apple DAC Bridge APK**, then **Run workflow** if it has not started automatically.
7. Wait for the run to finish. Open the successful run and scroll to **Artifacts**. Download `Apple-DAC-Bridge-debug-apk`.
8. Extract the downloaded artifact ZIP and tap `app-debug.apk` to install. If Android asks, allow Chrome or Files to install unknown apps.

The APK is a debug build. Android may show an installation warning because it is not distributed through Play Store.

## Important limitation
The app detects USB audio output capabilities and requests Android's bit-perfect mixer preference for its own audio. It cannot intercept Apple Music or change Apple Music's playback path. A successful Android preference request is not proof of bit-identical output.
