# PixMob-Android — Infrared LED wristband controller

Native Android infrared controller for the PixMob LED wristband, developed using AI under human technical guidance and verification.

## How it all started

I went to a Muse concert where everyone in the audience was given an LED wristband. During the concert, these wristbands lit up in different colors, turning the audience into part of the light show.

I took mine home and discovered that it was a PixMob wristband. Being curious about the technology behind it, I opened it up to see how it worked.

Could I control the wristband myself using an Android smartphone equipped with an infrared transmitter?

That question was the starting point for this project.

<img src="https://upload.wikimedia.org/wikipedia/commons/8/8b/Imagine_Dragons_at_LoveLoud_2018_%2843364933195%29.jpg" alt="Illuminated concert audience at Imagine Dragons, LoveLoud 2018" width="500">

*Imagine Dragons performing at LoveLoud 2018. Photograph by [Ben P L](https://commons.wikimedia.org/wiki/File:Imagine_Dragons_at_LoveLoud_2018_(43364933195).jpg), [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/). Unmodified image, displayed at reduced size.*

## Table of contents

- [How it all started](#how-it-all-started)
- [About the project](#about-the-project)
- [Hardware](#hardware)
- [Architecture and features](#architecture-and-features)
- [Build and installation](#build-and-installation)
- [AI-assisted development](#ai-assisted-development)
- [References](#references)
- [Version history](#version-history)
  - [0.1 — Initial infrared proof of concept](#01--initial-infrared-proof-of-concept)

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

Requirements: JDK 17, Android SDK 35, Android Gradle Plugin 8.7.3 and Gradle 8.9. The prototype targets Android SDK 28. A Gradle wrapper is not yet included.

Open the repository in VS Code or Android Studio. With Java, Gradle and the Android SDK configured, build from the repository root:

```powershell
gradle assembleDebug
```

Enable USB debugging on the Redmi and connect it to the computer. Install and monitor the application using ADB:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb logcat -s PixMob
```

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

**Status:** Initial source code committed; not yet compiled or tested on physical hardware. The preset timings and compatibility with this wristband revision remain experimental.

An explicit OFF command, arbitrary RGB selection, brightness control, fading and programmable sequences are deferred to later versions. No APK or formal GitHub release is currently provided.
