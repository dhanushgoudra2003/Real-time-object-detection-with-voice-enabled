# 📱 Real-Time Object Detection with Voice Assistance (Android)

## 🚀 Overview

This project is an **Android application** that performs **real-time object detection** using **TensorFlow Lite**, with an added **voice-enabled feature** to announce detected objects.

The app supports:

* 📷 Live camera detection
* 🖼️ Image detection from gallery
* 🔊 Voice feedback for detected objects

---

## 🧠 Key Features

* 🎯 Real-time object detection using **TensorFlow Lite**
* 📷 Camera-based detection (live inference)
* 🖼️ Gallery image detection support
* 🔊 Voice output using Text-to-Speech (TTS)
* 📦 Lightweight and optimized for mobile devices
* 🎨 Bounding boxes with labels on detected objects

---

## 🏗️ Project Architecture

```id="4c9hwb"
Input (Camera / Image)
        ↓
ObjectDetectorHelper (TFLite Model)
        ↓
Detection Results
        ↓
OverlayView (Bounding Boxes + Labels)
        ↓
Text-to-Speech (Voice Output)
        ↓
Display on Screen
```

---

## 📂 Project Structure

```id="9n1qzq"
app/
 ├── java/com/example/objectdetection/
 │    ├── MainActivity.kt
 │    ├── CameraActivity.kt
 │    ├── GalleryActivity.kt
 │    ├── ObjectDetectorHelper.kt
 │    ├── OverlayView.kt
 │    ├── CameraPreview.kt
 │
 ├── assets/
 │    ├── 2.tflite              # TFLite object detection model
 │    ├── coco_labels.txt       # Class labels
 │
 ├── res/
 │    ├── layout/
 │    ├── values/
 │
 ├── AndroidManifest.xml
```

---

## ⚙️ Tech Stack

* **Kotlin (Android Development)**
* **TensorFlow Lite**
* **Android Camera API**
* **Text-to-Speech (TTS)**
* **Canvas API (for bounding boxes)**

---

## 🤖 Model Details

* Model Format: **TensorFlow Lite (.tflite)**
* Labels: **COCO Dataset**
* Supports detection of common objects such as:

  * Person
  * Car
  * Bottle
  * Chair
  * etc.

---

## 📷 Features Breakdown

### 🔹 Camera Detection

* Real-time object detection using camera feed
* Continuous frame processing
* Instant bounding box rendering

---

### 🔹 Gallery Detection

* Select image from device
* Run object detection on static image

---

### 🔹 Voice Assistance

* Uses Android **Text-to-Speech**
* Announces detected objects
* Improves accessibility

---

### 🔹 Bounding Box Visualization

* Custom `OverlayView`
* Displays:

  * Object label
  * Confidence score
  * Bounding box

---

## ▶️ How to Run

### 1. Clone Repository

```bash id="y25w66"
git clone https://github.com/dhanushgoudra2003/Real-time-object-detection-with-voice-enabled.git
```

---

### 2. Open in Android Studio

* Open project folder
* Sync Gradle

---

### 3. Run the App

* Connect Android device or emulator
* Click **Run ▶️**

---

## ⚠️ Requirements

* Android Studio (latest recommended)
* Android device (Camera required for full functionality)
* Minimum SDK: (based on your project config)

---

## 📈 Future Improvements

* Add FPS (Frames Per Second) tracking
* Improve UI/UX design
* Use custom-trained model (domain-specific)
* Add object tracking
* Deploy with edge optimization (quantization)

---

## 🎯 Use Cases

* Assistive technology (for visually impaired users)
* Smart surveillance systems
* Retail / inventory monitoring
* Educational applications

---

## 💡 Highlights

* Real-time mobile AI application
* Combines **Computer Vision + Android + Voice AI**
* Practical and industry-relevant project
* Demonstrates end-to-end deployment

