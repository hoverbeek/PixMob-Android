# PixMob-Android
Native Android infrared controller for the PixMob LED wristband

## Version 0.1
Experimental native Java Android project, no network permissions or dependencies. Open this folder in Android Studio with JDK 17, SDK 35 and Gradle 8.9 (install/select local Gradle distribution if prompted; wrapper not included). Enable USB debugging on the Redmi, select it in Android Studio and Run. Aim at wristband from 10–30 cm. Try red twice. `adb logcat -s PixMob` shows transmissions. Successful API return does not confirm reception. Color commands are temporary effects; explicit OFF deferred. Target SDK 28 chosen for simple prototype UI compatibility; compile SDK 35.
Timing data from https://github.com/danielweidman/pixmob-ir-reverse-engineering/issues/10 (April 2023 community Pronto codes). Hardware reference https://github.com/jamesw343/PixMob_IR . No Android SDK available in creation environment: not compiled or hardware-tested.
