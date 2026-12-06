# DataDroid: Contest Essay

## Background

I'm a Computer Science and Engineering graduate from Metropolitan University, Bangladesh, and I now work as a Software Engineer at MAC Technology. I build mobile apps in Kotlin, and two things excite me most: Kotlin Multiplatform, and AI that runs on the device instead of in the cloud.

## The idea

DataDroid began in my university Machine Learning course. My team built an OCR dataset of Bangla characters from photos taken on our phones. Taking the photos was easy. Sorting thousands of them into class folders, one by one, was slow and frustrating, and it had to be done before we could even start training. I wanted a tool that would do the sorting for us.

DataDroid turns a phone into an image dataset studio. You create classes and fill them with the camera: tap for one photo, or hold the shutter to record about five frames a second. The feature I'm proudest of is auto-sort. Point the camera without choosing a class, and the app shows a live label and similarity score, then saves each image to the class it looks most like. Images that match nothing wait under "Unknown", where one tap starts a new class. There is no training step: a pretrained model (MobileNetV3 or DINOv2) turns each image into an embedding, and DataDroid compares it with the images already in each class. Auto-sort works as soon as each class has a few examples.

Before export, DataDroid warns about empty, small or imbalanced classes. It then exports a zip that PyTorch `ImageFolder` and Keras `image_dataset_from_directory` load directly. No account is needed, and no photo ever leaves the phone.

## Technologies

DataDroid is built with Kotlin Multiplatform and Compose Multiplatform for Android and iOS. About 87% of its Kotlin code is shared in `commonMain`: the UI, MVI view models, navigation, storage, zip import and export, and the auto-sort matcher. Only the camera, image codecs, pickers, the share sheet and the model runtime are platform code, behind `expect`/`actual`: CameraX and LiteRT on Android, and AVFoundation and the TensorFlow Lite C API through cinterop on iOS. A shared `Backbone` interface keeps the matcher independent of the inference engine. The shared tests run on both the JVM and the iOS simulator in CI.

DataDroid is the tool I wish my team had had for that Bangla dataset.
