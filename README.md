# 🔷 Shape Detector App

## 📱 Overview
The **Shape Detector App** is an Android application built using **OpenCV** that detects geometric shapes (such as circles, squares, rectangles, and triangles) in real-time using your camera.  
It processes each camera frame, applies image processing techniques, and highlights detected shapes with bounding boxes and labels.

---

## ⚙️ Features
✅ Real-time shape detection using device camera  
✅ Detects basic shapes: Circle, Square, Rectangle, Triangle, Polygon  
✅ Highlights detected shapes with green bounding boxes and shape names  
✅ Works with both **front** and **back** cameras  
✅ Simple and lightweight design  
✅ Compatible with Android 7.0 (API 21) and above  

---

## 🧩 Technologies Used
| Component | Description |
|------------|-------------|
| **Language** | Java |
| **IDE** | Android Studio |
| **Computer Vision Library** | OpenCV 4.11.0 |
| **UI Layouts** | XML |
| **Gradle Version** | 8.x |
| **Min SDK** | 21 |
| **Target SDK** | 34 |

---

## 🧠 Implementation Details

### 🔹 1. Camera Integration
- The app uses **OpenCV’s CameraBridgeViewBase** for live camera input.
- Added camera permission handling with Android runtime permission API.

### 🔹 2. Frame Processing
Each frame from the camera is converted to a `Mat` (OpenCV matrix) and processed:
1. Convert the frame to **grayscale**
2. Apply **Gaussian blur** to remove noise  
3. Detect edges using **Canny edge detection**
4. Find **contours** using `Imgproc.findContours()`

### 🔹 3. Shape Detection Logic
- For each contour, the app:
  - Approximates the contour to a polygon (`approxPolyDP`)
  - Counts the vertices to classify shapes:
    - **3 vertices → Triangle**
    - **4 vertices → Square / Rectangle**
    - **>4 vertices → Circle or Polygon (based on circularity)**  
- Calculates **aspect ratio** to differentiate squares and rectangles.
- Computes **circularity** to detect circles.

### 🔹 4. Drawing Shapes
- Draws green bounding boxes (`Imgproc.rectangle`)
- Displays shape name (`Imgproc.putText`) on top of each detected shape
- Updates the overlay view (`OverlayView.java`) to highlight all detected shapes in real-time
  
