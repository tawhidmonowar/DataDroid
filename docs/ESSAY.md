# DataDroid: Contest Essay

## Background

I'm Tawhid Monowar. I recently graduated in Computer Science and Engineering, and I now work as a Software Engineer at MAC Technology in Bangladesh. I build mobile apps in Kotlin, and two things excite me most: Kotlin Multiplatform, and AI that runs on the device instead of in the cloud.

## The idea

DataDroid began with a problem from my university Machine Learning course. We built an OCR dataset of Bangla characters from photos taken on our phones. Taking the photos was easy. Sorting thousands of them into the right class folders by hand was slow and frustrating. I wanted a tool that would do the sorting for us.

DataDroid turns a phone into an image dataset studio. You create classes and fill them with the camera: tap for one photo, or hold the shutter to record about five frames a second. The part I'm proudest of is auto-sort. Point the camera without choosing a class, and an on-device model saves each image to the class it looks most like. Images that match nothing wait under "Unknown", where one tap starts a new class. DataDroid also warns about empty or imbalanced classes, and exports a zip that PyTorch and Keras load directly. No photo ever leaves the phone.

## Technologies

DataDroid is built with Kotlin Multiplatform and Compose Multiplatform for Android and iOS. About 87% of its Kotlin code is shared in `commonMain`: the UI, MVI view models, navigation, storage, zip import and export, and the auto-sort matcher. Only the camera, image codecs, pickers, the share sheet and the model runtime are platform code, behind `expect`/`actual`: CameraX and LiteRT on Android, AVFoundation and the TensorFlow Lite C API through cinterop on iOS. The shared logic is tested on both the JVM and the iOS simulator.

DataDroid is the tool I wish we'd had for that Bangla dataset.
