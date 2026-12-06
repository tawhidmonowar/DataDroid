<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/DataDroid%20Dark.png">
    <source media="(prefers-color-scheme: light)" srcset="docs/assets/DataDroid%20Light.png">
    <img alt="DataDroid: build image datasets on your phone, with AI on-device" src="docs/assets/DataDroid%20Light.png" width="640">
  </picture>
</p>

<div align="center">

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.1-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Platforms](https://img.shields.io/badge/platforms-Android_%7C_iOS-34A853)](#requirements)
[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](#run-on-android)
[![iOS](https://img.shields.io/badge/iOS-18.2%2B-000000?logo=apple&logoColor=white)](#run-on-ios)
[![On-device AI](https://img.shields.io/badge/AI-on--device-FF6F00?logo=tensorflow&logoColor=white)](#features)

</div>

DataDroid is a cross-platform, on-device image dataset studio built with Kotlin Multiplatform and Compose
Multiplatform. Create image classification datasets on Android and iOS, capture or import images per class,
check class balance, and export a ready-to-train zip.

Everything runs on the device, including the auto-sort model, so no image ever leaves the phone.

**Platforms:** Android (phone and tablet, Android 7.0+) and iOS (iPhone and iPad, iOS 18.2+).

## Contents

- [Demo](#demo)
- [Features](#features)
- [Screenshots](#screenshots)
- [Requirements](#requirements)
- [Run on Android](#run-on-android)
- [Run on iOS](#run-on-ios)
- [Try the key features](#try-the-key-features)
- [Architecture](#architecture)
- [Tests](#tests)
- [License and attribution](#license-and-attribution)
- [Contest essay](#contest-essay)


## Demo

▶️ **[Watch the demo video](https://drive.google.com/file/d/1b_TivJtaGTHIT2_ssrDqxO-FXgBVm2u5/view)** (Google Drive)

## Features

### Datasets and classes

- Create, rename and delete datasets. Each new dataset starts with one class.
- Add, rename, clear and delete classes. Class names are unique within a dataset.
- Each class shows its image count, a progress bar towards 20 images and its newest thumbnails.

### Capture

- One full-screen camera for the whole dataset, with a square viewfinder.
- Chips under the viewfinder choose where images go: **Auto**, or one class. A new class can be added from the chip row.
- Tap the shutter for one image, or hold it to record about 5 frames a second.
- Switch between the front and back cameras.
- A counter shows how many images were taken in this session.
- Pick photos from the library; they go to the chosen class, or are auto-sorted.

### Auto-sort (on-device AI)

- Captured images go to the class they look most like, with a live label and similarity score over the viewfinder.
- Images unlike every class wait under **Unknown**. From there they can start a new class, join an existing one, or be discarded. They are kept on disk, so closing the app loses none.
- **Unknown detection** sets how alike an image must be to a class (0 turns it off).
- Three models to choose from in Settings:
  - MobileNetV3-Small (default): about 4 MB, fastest.
  - MobileNetV3-Large: about 11 MB, richer features.
  - DINOv2 ViT-S/14: about 23 MB, slowest, most accurate.
- Each image is analysed once per model. Results are cached, so switching back to a model is instant.

### Image size, format and compression

- **Image size:** Original, **Fit** (longest side at most the chosen size, keeping the aspect ratio) or
  **Square** (center-cropped). Size presets from 128 to 1024 px (default 224 px), or any size from 32 to 4096 px.
- **Format:** Original, JPEG, PNG or WebP.
- **Compression quality:** 10 to 100 for JPEG and WebP, with **High** (95), **Balanced** (85) and **Small** (70)
  presets. The default is 90.
- Set it as the app default in Settings, or per dataset from the dataset menu.
- When the settings change, images already in the dataset can be converted too.
- The default keeps every image exactly as captured.

### Import

- Add images to a class from the photo library or a folder.
- Import a folder or zip of class folders, into an existing dataset (merged by class name) or as a new dataset.
- For nested folders, choose how classes are named: top folder, last folder or full path.
- `train` / `validation` / `test` split folders can be merged into one set of classes.
- Files that aren't images are skipped.

### Review

- Gallery per class with multi-select to move or delete images.
- Full-screen viewer: swipe between images, pinch to zoom, move or delete.
- Deletes can be undone for a few seconds.

### Class balance

- Shows how many classes are ready, total images and images per class, with a bar for each class.
- Warns about too few classes, empty classes, classes under 20 images, and imbalance (largest class 1.5× the smallest or more).

### Export

- Export the dataset as a zip and share it through the system share sheet:

  ```
  Animal_Dataset/
  ├── metadata.json      {"name": "Animal Dataset", "classes": ["cat", "dog", "bird"], "imageCount": 2438}
  ├── cat/cat_0001.jpg
  ├── dog/dog_0001.png
  └── bird/bird_0001.jpg
  unknown/unknown_0001.jpg
  ```

- Works with folder-based loaders such as PyTorch `ImageFolder` and Keras `image_dataset_from_directory`.
- Empty classes are left out. Unknown images go in an `unknown` folder beside the dataset folder, so training
  tools don't take them for a class.
- An exported zip can be imported again as a new dataset; its unknown images go back under **Unknown**.

### Privacy and platform

- Everything runs on the device, including the AI models. No account, and no image leaves the phone.
- Android 7.0+ and iOS 18.2+, on phones and tablets, from one shared Kotlin Multiplatform codebase.
- Light and dark themes follow the system.

## Screenshots

Datasets, classes and class balance; auto-sort matching objects live in the camera, and marking an unfamiliar one
as Unknown; and image settings. Screenshots are from Android; the iOS app shares the same interface.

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

## Requirements

| Tool | Version | Needed for |
|---|---|---|
| JDK | 17 or newer to start Gradle. Gradle downloads the JDK 21 it runs on (see `gradle/gradle-daemon-jvm.properties`). | Both |
| Android Studio | A recent stable release that supports Android Gradle Plugin 9.4, with Android SDK 37 | Android |
| Android device or emulator | Android 7.0 (API 24) or newer. A camera is optional. | Android |
| macOS with Xcode | Xcode 26 (the version the project is developed with), with an iOS 18.2+ simulator or device | iOS |
| Internet access | On the first build, to download Gradle dependencies and the TensorFlow Lite C framework | Both |

Clone the repository first:

```bash
git clone https://github.com/tawhidmonowar/DataDroid.git
```

```bash
cd DataDroid
```

## Run on Android

**From Android Studio**

1. Open the `DataDroid` folder in Android Studio and wait for the Gradle sync to finish.
2. Pick the `androidApp` run configuration and an emulator or a connected device.
3. Press **Run**.

**From the command line**

1. Connect a device with USB debugging on, or start an emulator.
2. Build and install the debug app:

   ```bash
   ./gradlew :androidApp:installDebug
   ```

3. Open **DataDroid** from the launcher.

To build an APK without installing it, run `./gradlew :androidApp:assembleDebug`. The APK is written to
`androidApp/build/outputs/apk/debug/`.

The emulator camera works with its virtual scene or a webcam. On a real device, allow camera access when
the app asks.

## Run on iOS

1. Open `iosApp/iosApp.xcodeproj` in Xcode.
2. Choose the `iosApp` scheme and an iPhone or iPad simulator.
3. Press **Run**.

The first build takes several minutes. Xcode's build phase calls Gradle
(`:shared:embedAndSignAppleFrameworkForXcode`), which compiles the shared Kotlin code and downloads the
TensorFlow Lite C framework (`:shared:downloadTfliteC`) into `third_party/`. Later builds are
incremental.

**On a physical iPhone or iPad** (needed for the camera, since the simulator has none):

1. Open `iosApp/Configuration/Config.xcconfig` and set `TEAM_ID` to your Apple Developer team ID. A free
   personal team works. The bundle ID becomes `org.onedroid.dataset.DataDroid<TEAM_ID>`, so it is unique to you.
2. Select your device in Xcode and press **Run**.
3. If iOS blocks the app, trust your developer certificate in
   **Settings › General › VPN & Device Management**.

On the simulator, use the photo library, **Import class folders** or **Import dataset (.zip)** to add images
instead of the camera. Drag images onto the simulator window to add them to its Photos library.

## Try the key features

A two-minute tour, on either platform:

1. **Create a dataset.** On the home screen, tap **New dataset** and give it a name, such as "Desk objects".
2. **Fill two classes.** Rename `Class 1` to `mug` and tap **Capture**. The camera starts on `mug`: tap
   the shutter for one image, or hold it to record about 5 frames a second. Tap **New class** in the chip row,
   name it `pen`, and capture some pens. Aim for 20 or more images per class; each class's progress bar fills
   as you go. The gallery button beside the shutter adds photos from the library instead.
3. **Auto-sort.** Tap the **Auto** chip and point the camera at a mug or a pen. The label over the viewfinder
   shows the closest class and how similar it is, and captures go straight to that class. Capture something
   new, like a phone: it waits under **Unknown** (the badge beside the shutter), where **New class** turns it
   into a third class. Photos from the library are sorted the same way while **Auto** is on.
4. **Watch the class balance.** Back on the dataset, the line under the title says how many classes are
   ready. Tap it for per-class counts and warnings about empty, small or imbalanced classes.
5. **Review.** Tap a thumbnail to view images full screen: swipe between them, pinch to zoom, and **Move to…**
   or **Delete** (with **Undo**). **See all** opens the gallery; long-press to select several images.
6. **Change image settings.** In **Settings**, choose a size (Original, Fit or Square) and a format (JPEG,
   PNG or WebP) for new datasets. Use **Image settings** in a dataset's menu to change it for one dataset.
7. **Export.** Tap **Export**, then **Export ZIP**, and share the zip through the system share sheet. It holds one folder per
   class plus `metadata.json`.
8. **Import.** Back on the home screen, use **Import dataset (.zip)** on the zip you just exported to get it
   back as a new dataset.

## Architecture

Most of the code is shared. About 87% of the app's Kotlin lives in `commonMain` (roughly 9,600 lines),
against about 570 lines in `androidMain` and 800 in `iosMain`. The Android and iOS app shells are a few
dozen lines each.

<p align="center">
  <img alt="DataDroid system overview: Android and iOS app shells run the shared Kotlin Multiplatform module (presentation, domain, data, core.platform, core.di), which calls on-device camera, model runtime, system services and app files" src="docs/assets/system-diagram.png" width="100%">
</p>

A single `shared` module holds everything, layered by package under `org.onedroid.dataset`:

| Package | Contents |
|---|---|
| `domain` | `Result`/`DataError` typed errors, models, repository interfaces (`DatasetRepository`, `ImageSorter`, `SettingsRepository`), use cases (class balance, class matching, name validation, folder grouping, export naming) |
| `data` | `FileDatasetRepository` (JSON record + image files per dataset), streaming `ZipWriter`/`ZipReader` with a shared CRC-32, exporter/importer, image processing, settings storage, `EmbeddingImageSorter` |
| `presentation` | MVI screens (`State`/`Action`/`Event`/`ViewModel`, `Root` + `Screen` composables), theme, components (`UiText`, `ObserveAsEvents`, dialogs), type-safe navigation |
| `core.platform` | `expect`/`actual` camera (CameraX / AVFoundation), pickers, share sheet, image codecs, and the image model backbone (LiteRT on Android, the TensorFlow Lite C API through cinterop on iOS) |
| `core.di` | Koin modules; `initKoin` is called from `DataDroidApplication` (Android) and `iOSApp.init` (iOS) |

Only the platform boundaries are written per platform: camera, image decoding and encoding, file and photo
pickers, the share sheet, zip inflation, and the model runtime. Image preprocessing for the model
(`toInputTensor`), the embedding cache, and class matching are shared, so both platforms sort images the
same way.

Storage: `<app files>/datasets/<id>/dataset.json`, `images/<imageId>.<ext>`, `thumbs/<imageId>.jpg`,
`embeddings.bin`.

## Tests

The shared tests in `shared/src/commonTest` run on both platforms:

- JVM: `./gradlew :shared:testAndroidHostTest`
- iOS simulator (macOS only): `./gradlew :shared:iosSimulatorArm64Test`

## License and attribution

DataDroid is licensed under the [Apache License 2.0](LICENSE).

It bundles a DINOv2 ViT-S/14 image encoder converted from [Meta's DINOv2](https://github.com/facebookresearch/dinov2)
(Apache 2.0; conversion script in `docs/scripts/export_dinov2.py`), and the MobileNetV3-Small and MobileNetV3-Large
image embedders from
[Google MediaPipe](https://ai.google.dev/edge/mediapipe/solutions/vision/image_embedder) (Apache 2.0),
uses LiteRT on Android and the TensorFlow Lite C runtime on iOS (Apache 2.0), and includes Material Design
icon paths (Apache 2.0). See [NOTICE](NOTICE) for details and sources.

## Contest essay

The essay for the Kotlin Multiplatform Contest is in [docs/ESSAY.md](docs/ESSAY.md).

## Author

**Tawhid Monowar** - *Computer Science & Engineering Student* <br>
[LinkedIn](https://www.linkedin.com/in/tawhidmonowar) | [Portfolio](https://tawhidmonowar.github.io)  | [Email](mailto:tawhidmonowar@duck.com)
