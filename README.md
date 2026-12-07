<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/DataDroid%20Dark.png">
    <source media="(prefers-color-scheme: light)" srcset="docs/assets/DataDroid%20Light.png">
    <img alt="DataDroid: build image datasets on your phone, with AI on-device" src="docs/assets/DataDroid%20Light.png" width="640">
  </picture>
</p>

<div align="center">

[![CI](https://github.com/tawhidmonowar/DataDroid/actions/workflows/ci.yml/badge.svg)](https://github.com/tawhidmonowar/DataDroid/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![CMP](https://img.shields.io/badge/CMP-1.12.1-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Platforms](https://img.shields.io/badge/platforms-Android_%7C_iOS-34A853)](#requirements)
[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](#run-on-android)
[![iOS](https://img.shields.io/badge/iOS-18.2%2B-000000?logo=apple&logoColor=white)](#run-on-ios)
[![On-device AI](https://img.shields.io/badge/AI-on--device-FF6F00?logo=tensorflow&logoColor=white)](#how-it-works)

**[Website](https://tawhidmonowar.github.io/DataDroid)** · **[Demo video](https://drive.google.com/file/d/1b_TivJtaGTHIT2_ssrDqxO-FXgBVm2u5/view)** · **[Essay](docs/ESSAY.md)**

<p>DataDroid is a cross-platform Android and iOS application that simplifies image dataset creation using on-device AI, providing tools to capture, organize, and manage image datasets with AI-powered auto-sorting. Built with Kotlin Multiplatform and Compose Multiplatform.</p>

</div>

## Why DataDroid

In my university Machine Learning course, my team built a dataset of handwritten Bangla characters using photos
from our phones. Taking the photos was easy. Sorting thousands of them into the right folders by hand was not,
and we had to finish that before we could train anything.

DataDroid is the tool I wish we had. It turns your phone into an image dataset studio: create classes, capture or
import photos, and let on-device AI sort new images into the right class as you shoot. Images are resized and
compressed to the size, format and quality you choose, so the dataset stays small. When you're done, export a
zip that PyTorch `ImageFolder` and Keras `image_dataset_from_directory` load as is. There's no account, and no photo
ever leaves your phone.

It runs on Android (7.0+) and iOS (18.2+), on phones and tablets, from one Kotlin Multiplatform codebase.

## How it works

Point the camera without picking a class and DataDroid labels what it sees live, with a similarity score, and
saves each image to the class it matches best. Tap the shutter for one photo, or hold it to capture about five
frames a second. Anything that doesn't match goes under **Unknown**, where one tap turns it into a new class.

There's no training step. A pretrained model (MobileNetV3-Small, MobileNetV3-Large or DINOv2, your choice in
Settings) turns each image into an embedding, and DataDroid compares it with the images already in each class. So
auto-sort works as soon as each class has a few examples.

Before you export, DataDroid checks class balance and warns you about empty, small or uneven classes. You can also
review images in a gallery, import existing folders or zips, and choose the size, format and compression your
images are saved in.

## Features

- **Datasets and classes**: create datasets, add classes and capture or import photos into each one.
- **AI auto-sort**: point the camera without picking a class and each image is saved to the class it matches
  best.
- **No training step**: Pretrained Embedded AI models enable auto-sorting from just a few class examples.
- **Choice of model**: MobileNetV3-Small, MobileNetV3-Large or DINOv2, selectable in Settings.
- **Unknown detection**: images that match no class go under **Unknown**.
- **Burst capture**: tap the shutter for one photo, or hold it to capture about five frames a second.
- **Class balance checks**: warnings for empty, small or uneven classes before you export.
- **Gallery review**: browse and review the images in each class.
- **Import**: bring in existing class folders or dataset zips.
- **Export ZIP**: a zip that PyTorch `ImageFolder` and Keras `image_dataset_from_directory` load as is.
- **Image settings**: choose the size, format and compression images are saved in.
- **Private by design**: everything runs on-device, with no account and no uploads.
- **Cross-platform**: Android 7.0+ and iOS 18.2+, on phones and tablets, from one Kotlin Multiplatform codebase.

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="docs/assets/screenshots/2.jpg" alt="Dataset with classes, image counts and samples" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/4.jpg" alt="Class balance with per-class bars" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/5.jpg" alt="Auto-sort camera matching a bottle" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/6.jpg" alt="Auto-sort camera matching a toy" width="200"></td>
  </tr>
  <tr>
    <td align="center"><sub>Classes and samples</sub></td>
    <td align="center"><sub>Class balance</sub></td>
    <td align="center"><sub>Auto-sort: bottle</sub></td>
    <td align="center"><sub>Auto-sort: toy</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/assets/screenshots/8.jpg" alt="Auto-sort camera matching a book" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/9.jpg" alt="Auto-sort camera matching a notebook" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/10.jpg" alt="Auto-sort camera marking an unfamiliar mug as Unknown" width="200"></td>
    <td align="center"><img src="docs/assets/screenshots/11.jpg" alt="Settings for image size, format and auto-sort model" width="200"></td>
  </tr>
  <tr>
    <td align="center"><sub>Auto-sort: book</sub></td>
    <td align="center"><sub>Auto-sort: notebook</sub></td>
    <td align="center"><sub>Unknown detection</sub></td>
    <td align="center"><sub>Settings</sub></td>
  </tr>
</table>

## Built with Kotlin & Compose Multiplatform

Most of the Kotlin code lives in `commonMain`: the Compose Multiplatform UI, MVI ViewModels, navigation,
storage, zip import and export, and the matching logic. Only the platform edges are written twice, through
`expect`/`actual`. Android uses CameraX and LiteRT; iOS uses AVFoundation and the TensorFlow Lite C API through
Kotlin/Native cinterop. A shared `Backbone` interface hides the inference engine, so both platforms sort images
exactly the same way.

| Shared in `commonMain` | Written per platform (`androidMain` / `iosMain`) |
|---|---|
| Compose UI, MVI ViewModels, type-safe navigation | Camera: CameraX / AVFoundation |
| Dataset storage, zip import and export | Model runtime: LiteRT / TensorFlow Lite C via cinterop |
| Image preprocessing, embedding cache, class matching | Image decoding and encoding |
| Class balance checks, settings, Koin DI | File and photo pickers, share sheet |

<p align="center">
  <img alt="DataDroid system overview: Android and iOS app shells run the shared Kotlin Multiplatform module, which calls on-device camera, model runtime, system services and app files" src="docs/assets/system-diagram.png" width="100%">
</p>

## Requirements

You'll need JDK 17+ to start Gradle, Android Studio with Android SDK 37 for Android, and Xcode 26 on macOS for iOS.
The first build also needs internet access to download dependencies and the TensorFlow Lite C framework.

```bash
git clone https://github.com/tawhidmonowar/DataDroid.git
```

## Run on Android

Open the project in Android Studio, pick the `androidApp` configuration and press **Run**. Or from the command line,
with a device or emulator connected:

```bash
./gradlew :androidApp:installDebug
```

To build an APK without installing it, run `./gradlew :androidApp:assembleDebug`. The APK is written to
`androidApp/build/outputs/apk/debug/`. On a real device, allow camera access when the app asks.

## Run on iOS

Open `iosApp/iosApp.xcodeproj` in Xcode, choose the `iosApp` scheme and press **Run**. The first build takes a few
minutes while Gradle compiles the shared code and downloads TensorFlow Lite.

The simulator has no camera, so use the photo library or import a folder or zip there. You can drag images onto
the simulator window to add them to its Photos library.

To run on a real iPhone or iPad:

1. Set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` to your Apple Developer team ID. A free personal team
   works.
2. Select your device in Xcode and press **Run**.
3. If iOS blocks the app, trust your developer certificate in **Settings › General › VPN & Device Management**.

## Tests

Shared tests in `shared/src/commonTest` run on both platforms:

```bash
./gradlew :shared:testAndroidHostTest
```

```bash
./gradlew :shared:iosSimulatorArm64Test
```

## Python scripts

You don't need Python to build or run the app. These scripts in [`docs/scripts`](docs/scripts) are how I prepared
the DINOv2 model and measured how well auto-sort works. Each one lists its dependencies at the top of the file.

| Script | What it does |
|---|---|
| [`export_dinov2.py`](docs/scripts/export_dinov2.py) | Converts Meta's DINOv2 ViT-S/14 into the `.tflite` model the app ships, with normalisation built into the graph. Supports fp32, fp16 and int8-weight output (the app uses int8w, about 23 MB). |
| [`embed_dataset.py`](docs/scripts/embed_dataset.py) | Embeds a folder-of-class-folders dataset the same way the app does, including simulated burst frames, and writes a binary file for the matcher benchmark. |
| [`paper_figures.py`](docs/scripts/paper_figures.py) | Draws the evaluation figures from the CSVs in `docs/paper/data`. |

For example, to export the model and benchmark the matcher on your own dataset:

```bash
python docs/scripts/export_dinov2.py dinov2.tflite int8w
```

```bash
python docs/scripts/embed_dataset.py model.tflite path/to/dataset embeddings.bin 20 5
```

```bash
DATADROID_EMBEDDINGS="$PWD/embeddings.bin" ./gradlew :shared:testAndroidHostTest --tests "*MatcherBenchmark*"
```

## License

DataDroid is licensed under the [Apache License 2.0](LICENSE). It bundles DINOv2 ViT-S/14 converted from
[Meta's DINOv2](https://github.com/facebookresearch/dinov2) and the MobileNetV3 image embedders from
[Google MediaPipe](https://ai.google.dev/edge/mediapipe/solutions/vision/image_embedder), all Apache 2.0. See
[NOTICE](NOTICE) for details.

## Author

**Tawhid Monowar** · *Computer Science & Engineering Student* <br>
[LinkedIn](https://www.linkedin.com/in/tawhidmonowar) | [Portfolio](https://tawhidmonowar.github.io) | [Email](mailto:tawhidmonowar@duck.com)
