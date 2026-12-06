# DataDroid: Contest Essay

## Background

I am Tawhid Monowar, a recent Computer Science and Engineering graduate from Metropolitan University, Bangladesh, and I currently work as a Software Engineer at MAC Technology. I am passionate about mobile development, Kotlin Multiplatform, and on-device AI, with a particular interest in building practical solutions to real-world problems.

## The Idea Behind DataDroid

DataDroid was inspired by a challenge I experienced during my university Machine Learning course. My team was building an OCR dataset for Bangla characters using images captured with mobile phones. Taking photos was easy, but manually sorting thousands of images into their respective classes was repetitive, frustrating, and time-consuming. We had to organize everything before we could even begin training our model.

I wanted to solve this problem by making dataset creation easier and more accessible directly from mobile devices. That idea became DataDroid.

DataDroid is a Kotlin Multiplatform mobile application that turns a phone into an image dataset creation studio. Users can create custom classes, capture images, organize existing photos, and automatically sort new images using on-device AI. Tapping the shutter takes one photo, and holding it records about five frames a second.

Its most exciting feature is live auto-sorting. Users can point their camera without selecting a class, and the app analyzes images in real time, displays predicted labels and similarity scores, and automatically saves images into the appropriate categories. Unmatched images are placed in an "Unknown" category for review, where one tap starts a new class. There is no training step: a pretrained model (MobileNetV3 or DINOv2) turns each image into an embedding, and DataDroid compares it with the images already in each class, so auto-sort works as soon as each class has a few examples.

Before export, DataDroid warns about empty, small, or imbalanced classes. It then exports a ZIP that PyTorch `ImageFolder` and Keras `image_dataset_from_directory` load directly. No account is needed, and no photo ever leaves the phone.

## Technologies and Kotlin Multiplatform Architecture

I chose Kotlin Multiplatform to build a genuinely cross-platform application while sharing core functionality without sacrificing native capabilities.

Approximately 87% of DataDroid's Kotlin code is shared through `commonMain`, including the UI, MVI-based ViewModels, navigation, dataset management, storage, ZIP import/export, and AI matching logic. I use Compose Multiplatform for the interface and `expect`/`actual` implementations for platform-specific functionality.

On Android, I use CameraX and LiteRT, while on iOS I use AVFoundation and TensorFlow Lite through its C API with Kotlin/Native interoperability. A shared `Backbone` interface abstracts feature extraction, keeping the core AI logic independent of platform-specific inference engines. Shared tests also run on both the JVM and the iOS simulator in CI.

## What This Project Means to Me

DataDroid is more than a technical project; it is a solution inspired by a real problem I experienced as a student and built using technologies I am passionate about as an engineer.

Through this project, I wanted to demonstrate that Kotlin Multiplatform can power more than conventional mobile applications. It can provide a strong foundation for sophisticated, AI-powered applications that combine shared business logic with native platform capabilities.

DataDroid is the tool I wish my team had had when we were building that Bangla OCR dataset.
