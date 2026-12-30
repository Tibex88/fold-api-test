# Foldie · Fold API test

Fold an Android phone or an iPhone Duo and watch the face fall asleep. Open it partway and it winks. Lay it flat and it smiles. The gauge shows the hinge angle in degrees as it changes.

This is a small test of **hinge input**, not a screen-width breakpoint demo. Both platforms run the same [Kotlin drawing and state logic](Foldie.kt). The native code reads the hinge and draws the shapes and text that Kotlin requests.

## Screenshots

These are captures from the **Android Emulator** (7.6-inch foldable, API 36.1) and **iPhone Duo Simulator** (iOS 27.3), not physical devices. Select an image to see the original.

| Android Emulator | iPhone Duo Simulator |
| :---: | :---: |
| [<img src="screenshots/android-closed.png" height="220" alt="Android closed at 15 degrees with a purple sleeping face">](screenshots/android-closed.png) | [<img src="screenshots/duo-closed.png" height="220" alt="Duo outer display at 0 degrees with a purple sleeping face">](screenshots/duo-closed.png) |
| **Closed · 15°** | **Closed · 0°** |
| [<img src="screenshots/android-partial.png" height="220" alt="Android partially open at 90 degrees with an orange wink">](screenshots/android-partial.png) | [<img src="screenshots/duo-partial.png" height="220" alt="Duo inner display partially open at 129 degrees with an orange wink">](screenshots/duo-partial.png) |
| **Partially open · 90°** | **Partially open · 129°** |
| [<img src="screenshots/android-open.png" height="220" alt="Android fully open at 180 degrees with a green smile">](screenshots/android-open.png) | [<img src="screenshots/duo-open.png" height="220" alt="Duo inner display fully open at 180 degrees with a green smile">](screenshots/duo-open.png) |
| **Fully open · 180°** | **Fully open · 180°** |

## What runs where?

- **Shared Kotlin** — [Foldie.kt](Foldie.kt) chooses the expression and color, scales the face, draws the gauge, and formats the angle. It compiles for the JVM on Android and into a static Kotlin/Native framework on iOS.
- **Android · Kotlin** — [Main.kt](android/Main.kt) listens to `Sensor.TYPE_HINGE_ANGLE` and passes degrees directly to Kotlin. For this emulator profile, the sample treats 30° or less as closed and 150° or more as open. These are demo thresholds, not universal Android rules.
- **iOS · Objective-C** — [main.m](ios/main.m) attaches `UIHingeInteraction` to a UIKit view, converts radians to degrees, and forwards the system hinge status. When available, that status takes precedence over the angle thresholds.

The app follows the active display; it doesn't drive both displays simultaneously. Without hinge data, it shows **No hinge reading** instead of guessing from the window size.

## Run the test

Run the commands from the repository root. These are standalone macOS build scripts, not Gradle or Xcode projects. They write local outputs to `out/`.

### Android

Use Android Studio with its bundled Kotlin compiler and JBR, Android SDK platform 36, Build Tools 36.1.0, platform-tools, and a standard Android debug keystore at `~/.android/debug.keystore`. Start one foldable AVD with a hinge sensor.

```sh
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
bash android/compile.sh
adb -e install -r out/Foldie.apk
adb -e shell am start -n demo.foldie/.Main
```

Use the emulator fold controls, or run these commands one at a time:

```sh
adb -e emu fold                       # asleep
adb -e emu sensor set hinge-angle0 90 # peeking
adb -e emu unfold                     # wide awake
```

### iPhone Duo

Use an Apple silicon Mac with Xcode 27.3, the iOS 27.3 simulator runtime, Kotlin/Native 2.4.20, and a JDK. Set `KONAN_HOME` to your Kotlin/Native distribution if it's outside the default location in [the build script](ios/compile.sh). Set `JAVA_HOME` if you don't use Android Studio's JBR.

Start **iPhone Duo** in Device Hub. With the Duo as the only booted simulator:

```sh
bash ios/compile.sh
xcrun simctl install booted out/Foldie.app
xcrun simctl launch booted demo.foldie
```

Select **Closed → Partially Open → Open** below the simulator. The face should change without relaunching the app. The iOS build targets the ARM64 simulator, not a physical phone.
