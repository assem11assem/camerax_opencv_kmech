# About
Check the results of real-time processing of images from a camera using the OpenCV library.

- OpenCV official website: https://opencv.org/ 
- OpenCV official GitHub page: https://github.com/opencv/opencv

# Run on Your Android Phone

This fork makes it easy to build and run the app on your device.

## Option 1: Download Pre-built APK from GitHub Actions

1. Go to the [Actions tab](https://github.com/kjmeichtry/camerax_opencv_kmech/actions/workflows/build-apk.yml)
2. Click on the latest successful workflow run (green checkmark)
3. Scroll down to **Artifacts** section
4. Download `debug-apk`
5. Extract the ZIP file to get `app-debug.apk`
6. Transfer the APK to your phone and install it
   - You may need to enable "Install from Unknown Sources" in your phone's settings
7. Grant camera and storage permissions when prompted

## Option 2: Build and Run from Android Studio

1. Clone this repository:
   ```bash
   git clone https://github.com/kjmeichtry/camerax_opencv_kmech.git
   cd camerax_opencv_kmech
   ```

2. Open the project in Android Studio

3. Connect your Android phone via USB with USB debugging enabled

4. Click the **Run** button (green play icon) or press `Shift+F10`

5. Select your device from the deployment target dialog

6. Grant camera and storage permissions when the app launches

## Required Permissions

The app requires the following permissions to function:
- **Camera**: To capture and process real-time video
- **Storage/Media Images**: To select and process images from gallery (Android 13+)

These permissions will be requested at runtime when you first launch the app.

## Build Requirements

- OpenCV 4.10.0 (automatically downloaded via Gradle/Maven - no manual setup required)
- Android SDK 22 or higher
- JDK 17

# GooglePlayStore

https://play.google.com/store/apps/details?id=com.momomomo111.camerax_opencv

# PrivacyPolicy(English)

https://momomomo111.github.io/camerax_opencv/PrivacyPolicy/English

# プライバシーポリシー(日本語)

https://momomomo111.github.io/camerax_opencv/PrivacyPolicy/Japanese
