# PixMob-Android — Infrared LED wristband controller

Native Android infrared controller for the PixMob LED wristband, developed using AI under human technical guidance and verification.

## How it all started

I went to a Muse concert where everyone in the audience was given an LED wristband. During the concert, these wristbands lit up in different colors, turning the audience into part of the light show.

I took mine home and discovered that it was a PixMob wristband. Being curious about the technology behind it, I opened it up to see how it worked.

Could I control the wristband myself using an Android smartphone equipped with an infrared transmitter?

That question was the starting point for this project.

![PixMob wristbands at the Muse concert](images/PixMobMuseConcertAmsterdam29112026.jpg)

*PixMob LED wristbands illuminating the audience during the Muse concert in Amsterdam, November 29, 2026. Photograph by the author.*

## Table of contents

- [How it all started](#how-it-all-started)
- [About the project](#about-the-project)
- [Hardware](#hardware)
- [Hardware validation](#hardware-validation)
  - [Video demonstration](#video-demonstration)
- [Architecture and features](#architecture-and-features)
- [Build and installation](#build-and-installation)
  - [Install Android Studio](#2-install-android-studio)
  - [Build and install using Android Studio](#7-build-and-install-using-android-studio)
  - [Command-line alternative](#9-alternative-build-and-install-from-the-command-line)
  - [Troubleshooting](#10-troubleshooting)
- [AI-assisted development](#ai-assisted-development)
- [References](#references)
- [Version history](#version-history)
  - [0.1 — Initial infrared proof of concept](#01--initial-infrared-proof-of-concept)
  - [0.2 — Photo mode](#02--photo-mode)
  - [0.3 — Transmission diagnostics](#03--transmission-diagnostics)
  - [0.4 — Protocol explorer](#04--protocol-explorer)
  - [0.5 — RGB color control](#05--rgb-color-control)
- [Todo — v0.6: PixMob music mode via the microphone](#todo--v06-pixmob-music-mode-via-the-microphone)

## About the project

Can a smartphone with a built-in infrared transmitter control the LED wristbands used at concerts, without modifying the wristband or adding external hardware?

This project explores the reuse of PixMob wristbands outside their original concert environment. Potential applications include interactive games, lighting installations and programmable visual effects.

The initial target is a PixMob X2 Gen 3 wristband obtained at a Muse concert.

## Hardware

<img src="https://upload.wikimedia.org/wikipedia/commons/5/54/PixMob_PCB_and_case%2C_used_in_Zurich_2024.jpg" alt="PixMob wristband circuit board and case from Zurich 2024" width="260">

*PixMob wristband circuit board and case from the Taylor Swift concert in Zurich, July 2024. Photograph by [Dodo von den Bergen](https://commons.wikimedia.org/wiki/File:PixMob_PCB_and_case,_used_in_Zurich_2024.jpg), [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Unmodified image, displayed at reduced size. Reference hardware, not necessarily the exact PCB revision used in this project.*


| Component | Specification |
| --- | --- |
| Smartphone | Xiaomi Redmi 15 4G, Snapdragon 685 |
| Wristband | PixMob X2 Gen 3 |
| PCB revision | PALM V2.6r1 (20230629) |
| Communication | Infrared |
| Target carrier frequency | 38 kHz |
| Wristband batteries | 2 × CR2032 |

Physical inspection of the wristband revealed two RGB LEDs, an infrared receiver and a small controller PCB. The reverse side contains the battery contacts. No modification of the wristband is required for the intended experiments.

## Hardware validation

On November 30, 2026, the application successfully controlled two PixMob X2 Gen 3 wristbands using the Redmi 15's built-in infrared transmitter. All four preset colors were demonstrated without modifying the wristbands.

| Red | Green |
| --- | --- |
| ![Red](images/Red.jpg) | ![Green](images/Green.jpg) |
| **Blue** | **White** |
| ![Blue](images/Blue.jpg) | ![White](images/White.jpg) |

*Photographs by the author, showing both wristbands responding to the color commands.*

### Video demonstration

A real-world demonstration of PixMob Controller v0.5 controlling the wristbands using the Redmi 15's built-in infrared transmitter.

https://github.com/user-attachments/assets/eb7ddc6b-bc73-4002-9927-b58e138fc03c

[Download the original MP4](videos/PixMob-Demo-v0.5.mp4)

*Video filmed by © Mysc 2026*

### Known issue

Both wristbands temporarily stopped responding during testing and recovered after a period of rest. The cause is not yet established; continuous illumination and retransmission timing require further investigation.

## Architecture and features

- Native Android application written in Java.
- Android ConsumerIrManager API for transmitting custom infrared pulse sequences.
- Detection of the phone's infrared emitter and reporting of supported carrier frequency ranges.
- Four preset color-flash commands based on published community timing data.
- Optional repeated transmission to attempt to wake a sleeping wristband.
- Transmission diagnostics in the application and Android logcat.
- No external libraries, network permissions or additional transmitter hardware.

Communication is unidirectional. A successful Android API call does not establish that the wristband received or understood a command.

## Build and installation

This guide starts with a computer that has no Android development tools installed. The application is distributed as source code; there is no prebuilt APK provided here.

### 1. Check the hardware requirements

- A Windows, macOS or Linux computer with an internet connection.
- An Android phone running Android 6.0 (API 23) or later, with a built-in infrared transmitter accessible through Android's ConsumerIrManager API.
- A USB cable that supports data transfer.
- A compatible PixMob wristband with working batteries.

The Redmi 15 4G and PixMob X2 Gen 3 have been tested. Other phones and wristband generations may behave differently. An Android emulator cannot substitute for a physical infrared transmitter.

For other potentially suitable smartphones, see Wikipedia's [list of mobile phones with an infrared transmitter](https://en.wikipedia.org/wiki/Category:Mobile_phones_with_infrared_transmitter). Inclusion in this list does not guarantee compatibility with Android's ConsumerIrManager API or this application.

**iPhone compatibility:** iPhones do not have a general-purpose infrared transmitter accessible to apps, so direct wristband control is not supported. An external infrared transmitter and a separate iOS-compatible implementation would be required.

### 2. Install Android Studio

1. Download [Android Studio](https://developer.android.com/studio) for your operating system.
2. Run the installer and retain the standard Android SDK components.
3. Launch Android Studio and complete its initial setup wizard using the Standard configuration.
4. Accept the SDK licenses and allow the required components to download.

Android Studio includes a Java runtime. You do not normally need to install Java separately for the IDE workflow.

### 3. Install the Android SDK components

Open **SDK Manager** from the welcome screen (More Actions) or from **Tools > SDK Manager** in an open project.

- Under **SDK Platforms**, install **Android 15 (API Level 35)**.
- Under **SDK Tools**, install **Android SDK Platform-Tools** and **Android SDK Build-Tools**. Enable Show Package Details and select Build-Tools 34.0.0 if requested by the build.
- On Windows, install an appropriate USB driver if your phone is not recognized. See [OEM USB drivers](https://developer.android.com/studio/run/oem-usb).

Apply the changes and accept the licenses. An emulator and system image are not required.

### 4. Download the source code

Open the [PixMob-Android repository](https://github.com/hoverbeek/PixMob-Android). Select the main branch for the merged version, then choose **Code > Download ZIP**. Extract the ZIP into a normal writable folder.

Alternatively, if [Git](https://git-scm.com/downloads) is installed:

```sh
git clone https://github.com/hoverbeek/PixMob-Android.git
cd PixMob-Android
```

To test an experimental version, select its feature branch before downloading the ZIP, or check out that branch with Git.

### 5. Configure Gradle and open the project

The project uses Android Gradle Plugin 8.7.3, Gradle 8.9, Java 17 and compile SDK 35. A Gradle wrapper is not currently included.

1. Download the [Gradle 8.9 binary distribution](https://services.gradle.org/distributions/gradle-8.9-bin.zip) and extract it to a permanent folder.
2. In Android Studio, choose **Open** and select the extracted project root (the folder containing settings.gradle and build.gradle), not the app subfolder.
3. Open **Settings/Preferences > Build, Execution, Deployment > Build Tools > Gradle**. Select the local Gradle 8.9 installation as the Gradle distribution if needed. Set Gradle JDK to JDK 17; if unavailable, use the IDE's Download JDK option or install [Eclipse Temurin 17](https://adoptium.net/temurin/releases/?version=17).
4. Sync the project with Gradle and wait for dependencies to download. Accept any required SDK licenses. Do not automatically upgrade the Android Gradle Plugin or Gradle version just to build this prototype.

Menu names may differ slightly between Android Studio versions. If the IDE cannot sync a project without a wrapper, use the command-line build below, or run the installed Gradle 8.9 executable with the task `wrapper --gradle-version 8.9` from the project root and reopen the project. This generates local wrapper files.

### 6. Enable USB debugging on the phone

On the Redmi (HyperOS):

1. Open **Settings > About phone**.
2. Tap the OS version several times (typically seven) until developer mode is enabled.
3. Open **Settings > Additional settings > Developer options**.
4. Enable **USB debugging**.
5. Connect the unlocked phone to the computer with the USB data cable.
6. Accept the **Allow USB debugging?** prompt on the phone.

On other Android devices, developer mode is usually enabled by tapping **Build number** seven times under About phone. Menu names vary by manufacturer. Some Xiaomi devices also require **Install via USB** in Developer options if deployment is blocked.

### 7. Build and install using Android Studio

Select the **app** run configuration and your physical phone in the device selector at the top of Android Studio. Click the green **Run** button (or choose Run > Run 'app').

Android Studio builds the debug APK, installs it on the phone and launches the application. No Google Play account or release signing key is needed for this debug build.

### 8. Test the wristband

- Check that the application reports **IR emitter: true** and that 38 kHz is supported.
- Aim the phone's infrared transmitter at the wristband from approximately 10–30 cm away; move closer if needed.
- Disable timed mode initially and try Red, Green, Blue and White.
- Try timed mode with a short duration and a 100 ms delay for continuous illumination on the tested hardware.
- Use Stop repeating to end transmission. This is not a dedicated wristband OFF command.

### 9. Alternative: build and install from the command line

Install [JDK 17](https://adoptium.net/temurin/releases/?version=17), [Gradle 8.9](https://services.gradle.org/distributions/gradle-8.9-bin.zip) and the SDK components described above. Set JAVA_HOME to the JDK directory and ANDROID_HOME to the SDK directory shown in SDK Manager. Add the Java bin, Gradle bin and Android SDK platform-tools directories to PATH. On macOS/Linux, configure these variables in your shell rather than Windows environment settings.

Open a terminal in the project root and verify the installation:

```sh
java -version
gradle -v
adb version
gradle assembleDebug
```

The generated APK is located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Connect and authorize the phone, then run:

```sh
adb devices -l
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.pixmob.controller/.MainActivity
adb logcat -s PixMob
```

If multiple devices are connected, use `adb -s SERIAL` instead of `adb` for each device-specific command, replacing SERIAL with the desired device ID. Press Ctrl+C to stop logcat.

### 10. Troubleshooting

| Problem | Suggested solution |
| --- | --- |
| SDK location not found | Set ANDROID_HOME or configure the SDK location in Android Studio. |
| Gradle sync fails | Verify Gradle 8.9, JDK 17, internet access and SDK licenses. |
| Phone not listed | Try another data cable or USB port, unlock the phone and check USB debugging and drivers. |
| ADB reports unauthorized | Accept the USB debugging prompt on the phone. |
| Installation blocked | Check the phone's USB installation settings. |
| IR emitter: false | Verify the phone has a compatible built-in IR transmitter; software cannot add missing hardware. |
| Wristband does not respond | Move closer, aim directly at the receiver, check batteries and try a known preset. |

For additional help, see the official [Android Studio installation guide](https://developer.android.com/studio/install) and [Run apps on a hardware device](https://developer.android.com/studio/run/device).

After testing, USB debugging can be disabled again.

## AI-assisted development

This project is also an experiment in AI-driven software development. Like the two HP-35 projects, the application code is developed using AI (ChatGPT), under human technical guidance and verification.

AI is used throughout the development lifecycle: requirements, architecture, implementation, debugging, test procedures, refactoring and documentation. The human developer defines the objectives, makes technical decisions, examines the physical hardware and validates the results on the actual devices.

The infrared protocol and timing data build on existing community reverse-engineering work; these are not claimed as original AI-generated discoveries.

The objective is to explore how far AI can take a software project from an initial idea to a working application interacting with real hardware. Successful compilation and physical hardware testing remain essential; AI-generated code is not assumed to be correct without verification.

Related AI-developed projects:

- [HP35_esp32](https://github.com/hoverbeek/HP35_esp32) — clean-room reimplementation of the HP-35 calculator.
- [HP35_USING_ORIGINAL_ROM](https://github.com/hoverbeek/HP35_USING_ORIGINAL_ROM) — emulator executing the original HP-35 ROM microcode.

## References

- [PixMob IR reverse engineering by Daniel Weidman and contributors](https://github.com/danielweidman/pixmob-ir-reverse-engineering) — protocol experiments and community timing data ([issue #10](https://github.com/danielweidman/pixmob-ir-reverse-engineering/issues/10)).
- [PixMob IR by James](https://github.com/jamesw343/PixMob_IR) — hardware and firmware reverse engineering.
- [Android ConsumerIrManager](https://developer.android.com/reference/android/hardware/ConsumerIrManager) — native infrared transmission API.

## Version history

### 0.1 — Initial infrared proof of concept

The purpose of this version is to establish whether the Redmi 15 can directly control the PixMob X2 Gen 3 wristband.

- Display the application version and infrared hardware detection result.
- Report the carrier frequency ranges supported by the phone.
- Provide RED FLASH, GREEN FLASH, BLUE FLASH and WHITE FLASH buttons.
- Convert preset hexadecimal timing values into alternating infrared pulse and pause durations and transmit at 38 kHz.
- Optionally send each command twice to attempt to wake the wristband.
- Log transmission results and exceptions for debugging.

#### Suggested hardware test

1. Install and launch the application on the Redmi 15 4G.
2. Verify that an infrared emitter is detected and that 38 kHz is supported.
3. Aim the top of the phone at the wristband from approximately 10–30 cm.
4. Enable repeated transmission and press RED FLASH.
5. Repeat with green, blue and white, recording the actual wristband response.
6. Compare observed behavior with the transmission log.

**Status:** Successfully compiled, installed and tested on physical hardware. All four preset colors demonstrated; intermittent responsiveness remains under investigation.

An explicit OFF command, arbitrary RGB selection, brightness control, fading and programmable sequences are deferred to later versions. No APK or formal GitHub release is currently provided.

### 0.2 — Photo mode

- Optional 30-second repeated color transmission with a 250 ms delay between transmissions.
- Stop repeating button and cancellation when selecting another color.
- Continuous illumination and reliability remain experimental.

Version branches: [feature/v0.1-ir-proof-of-concept](https://github.com/hoverbeek/PixMob-Android/tree/feature/v0.1-ir-proof-of-concept) and [feature/v0.2-photo-mode](https://github.com/hoverbeek/PixMob-Android/tree/feature/v0.2-photo-mode).

### 0.3 — Transmission diagnostics

- Timed test mode with adjustable delay (100–2,000 ms, default 500 ms) and duration (1–60 s, default 10 s).
- Per-test attempted, returned and error counters; mean and maximum API call duration.
- Timestamped per-packet logs, packet duration, test settings and final summary in logcat.
- Stop and clear controls, automatic cancellation when switching colors, and screen kept awake during tests.
- Original four color packets and 38 kHz carrier retained. Optional initial double transmission retained.
- A returned API call is not proof of physical IR emission or reception.

#### Suggested hardware test

1. With timed mode disabled, verify all four colors.
2. Enable timed mode, disable initial double transmission, and test one color for 10 seconds at 1,000 ms delay.
3. Repeat at 500 ms and then 250 ms, allowing recovery between tests if needed.
4. Note the time of any loss of response and whether both wristbands are affected.
5. Compare observations with logcat. Stop if responsiveness fails; do not repeatedly stress the hardware.

```powershell
adb logcat -v threadtime -s PixMob | Tee-Object -FilePath pixmob-v03.txt
```

**Status:** Implemented on [feature/v0.3-transmission-diagnostics](https://github.com/hoverbeek/PixMob-Android/tree/feature/v0.3-transmission-diagnostics); compiled and hardware tested. Merged into main.

#### Hardware results

At 100 ms delay, four complete 10-second tests returned 55 calls per color, 220 total, without API errors. Both wristbands remained visibly continuously illuminated. At 150 ms and higher tested delays, all four colors visibly flashed. The illumination timeout is not yet measured directly. Moving the wristbands closer restored responsiveness during earlier testing without battery resets.

### 0.4 — Protocol explorer

- Editable hexadecimal timing words (Pronto divisor 006D, without header) and raw microsecond durations.
- Preset loading, HEX-to-raw conversion and adjustable carrier for custom commands.
- Local named command storage and copy/paste JSON import/export.
- Delay slider 0–2,000 ms in 5 ms increments, default 100 ms.
- Original preset packets and diagnostics retained.

**Status:** Implemented; compilation and hardware validation pending.

Test presets first, then load Red in the explorer and transmit at 38 kHz. Convert to raw and repeat. Save, reload and import the JSON. Test 110–125 ms delays to investigate the illumination threshold. Use short tests for unvalidated commands and very short delays.

### 0.5 — RGB color control

- RGB sliders (0–255) with requested-color preview and nearest known palette match.
- Thirteen selectable palette entries: four original presets and nine additional community commands (light green, yellow green, light blue, magenta, yellow, pink, orange, whitish and turquoise).
- Explicit send buttons; changing sliders does not transmit automatically.
- Additional timing data from [Dani Weidman's PixMob_main.ir](https://github.com/danielweidman/flipper-pixmob-ir-codes/blob/main/PixMob_main.ir), under MIT; see [third-party license](THIRD_PARTY_LICENSES.md). A 50 ms trailing space is appended to odd-length raw patterns.
- RGB swatches are approximate labels, not measured LED intensities. Arbitrary RGB encoding and OFF are not implemented.

**Status:** Implemented; compilation and hardware validation pending.

Test the original presets, then each additional palette entry with timed mode disabled. Record observed colors on both wristbands. Test RGB selection and short timed transmissions separately; community packets may have different timing and illumination behavior.

## Todo — v0.6: PixMob music mode via the microphone

**Goal:** Make both Muse wristbands flash in time with music playing through a speaker. Spotify or TIDAL runs on a PC or Galaxy Z Fold 5. The Redmi listens through its microphone and sends infrared commands.

- [ ] **0.6.1 — Metronome mode. Test IR rhythm.** At 120 BPM, send one short color command every 500 ms (start-to-start) using the existing IR transmission path. Verify that both wristbands flash evenly for 30 seconds.
- [ ] **0.6.2 — Microphone and music mode UI.** Create a screen with Start, Stop and a detected-beat indicator. Request microphone permission when Start is pressed, and stop listening and transmitting when leaving the mode.
- [ ] **0.6.3 — Kick detection.** Read short audio blocks using `AudioRecord`, filter for low frequencies and detect sudden increases in bass energy. Use an adaptive volume threshold and a short refractory period to prevent duplicate detections.
- [ ] **0.6.4 — Beat-triggered IR transmission.** Start with one existing color. Skip a flash if the previous transmission is still running, rather than queueing delayed flashes.
- [ ] **0.6.5 — Latency measurement.** Play an audible metronome and film both wristbands with the sound included. Check whether flash latency is consistent or variable. Add beat prediction only if measurements show that it would help.
- [ ] **0.6.6 — Music testing and tuning.** Start with a track with a clear kick drum, then try Muse's *Hysteria*. Record missed beats, duplicate flashes and occasions when the bass guitar triggers a flash. Adjust sensitivity accordingly.

- [ ] **0.6.7 — Multicolor music effects.** After validating the single-color mode, add optional color changes on detected beats.

### 0.6.1 — Metronome mode details

- Adjustable tempo: 60–200 BPM, default 120.
- Select a color from the existing palette.
- Start and Stop controls, visual beat indicator and sent/missed beat counters.
- Schedule transmissions against a monotonic clock independently of IR API duration; skip missed deadlines rather than queueing late flashes.
- Log scheduled and actual transmission times.
- Acceptance test: 60 evenly spaced flashes over 30 seconds at 120 BPM, on both wristbands.

**Acceptance criteria:** Both wristbands visibly flash in time with a metronome and a track with a clear kick drum. Stop terminates both microphone capture and infrared transmission.
