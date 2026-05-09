# NixVision - AI Vision Toolbox

A modern, modular Android application for camera-based AI detection tools.

## 📱 Features

### Main Dashboard
- Modern futuristic UI with Material Design 3
- Search functionality for tools
- Last used tracking
- Bottom navigation

### Detection Tools
1. **IR Detector** - Detect infrared LEDs through camera
2. **LED Color Detector** - Real-time color detection with RGB values
3. **Shape Detector** - Detect circles, squares, rectangles, triangles
4. **Object Detector** - TensorFlow Lite powered object detection
5. **Motion Detector** - Movement detection with sensitivity control
6. **OCR Text Reader** - Extract text from images
7. **QR/Barcode Scanner** - Scan QR codes and barcodes

### Advanced Features
- Real-time FPS indicator
- Camera resolution selector
- Front/back camera switching
- Flashlight toggle
- Image freeze mode
- Screenshot capture
- Video recording
- Detection confidence threshold
- Fullscreen mode
- Dark theme support

## 🏗️ Architecture

- **MVVM Pattern** with Repository pattern
- **Hilt** for Dependency Injection
- **CameraX** for camera operations
- **OpenCV** for image processing
- **TensorFlow Lite** for AI models
- **ML Kit** for barcode/text recognition
- **Room** for local database
- **Modular design** with separate detector modules

## 📁 Project Structure

```
NixVision/
├── app/                          # Main application module
│   ├── src/main/
│   │   ├── java/com/nixvision/app/
│   │   │   ├── activities/       # Activities
│   │   │   ├── adapters/         # RecyclerView adapters
│   │   │   ├── di/               # Hilt dependency injection
│   │   │   ├── models/           # Data models
│   │   │   ├── repositories/     # Data repositories
│   │   │   ├── utils/            # Utility classes
│   │   │   ├── views/            # Custom views
│   │   │   └── viewmodels/       # ViewModels
│   │   └── res/                  # Resources
│   └── build.gradle.kts
├── detectors/                    # Detector modules
│   ├── ir_detector/
│   ├── led_color_detector/
│   ├── shape_detector/
│   ├── object_detector/
│   ├── motion_detector/
│   ├── ocr_reader/
│   └── qr_scanner/
├── core/                         # Core modules
│   ├── camerax/
│   ├── opencv/
│   └── tflite/
└── build.gradle.kts              # Root build file
```

## 🛠️ Setup Instructions

### Prerequisites
1. Android Studio Arctic Fox or later
2. JDK 17
3. Android SDK 34
4. Minimum SDK 24 (Android 7.0)

### Step 1: Clone/Open Project
```bash
cd /workspace/NixVision
```

### Step 2: Add OpenCV SDK
Download OpenCV Android SDK from https://opencv.org/releases/

1. Extract OpenCV SDK
2. Import OpenCV module: File → New → Import Module
3. Select OpenCV-android-sdk/java folder
4. Update `settings.gradle.kts` to include OpenCV module

OR add as dependency in `core/opencv/build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.quickbirdstudios:opencv-contrib:4.8.0.0")
}
```

### Step 3: Add TensorFlow Lite Model
Download SSD MobileNet model:
1. Download `detect.tflite` from TensorFlow Hub
2. Place in `app/src/main/assets/`
3. Or use the provided model loader in `core/tflite`

### Step 4: Sync Gradle
```
File → Sync Project with Gradle Files
```

### Step 5: Build & Run
```
Build → Make Project
Run → Run 'app'
```

## 🔧 Configuration

### gradle.properties
```properties
org.gradle.jvmargs=-Xmx2048m
android.useAndroidX=true
kotlin.code.style=official
```

### AndroidManifest.xml
Permissions are already configured for:
- Camera
- Storage
- Microphone (for video)
- Internet (optional)

## 📝 Code Overview

### Key Files Created

1. **NixVisionApplication.kt** - Application class with Hilt
2. **Models.kt** - All data models
3. **DetectionOverlayView.kt** - Custom overlay view
4. **AppUtils.kt** - Utility functions
5. **activity_main.xml** - Main dashboard layout
6. **activity_camera.xml** - Camera activity layout
7. **item_tool_card.xml** - Tool card layout
8. **colors.xml, themes.xml, strings.xml** - Resources

### Building Additional Detectors

Each detector module follows this pattern:

```kotlin
// Example detector interface
interface Detector {
    fun processFrame(bitmap: Bitmap): DetectionResult
    fun setSensitivity(level: Float)
    fun release()
}
```

## 🎨 UI Customization

Colors and themes can be customized in:
- `res/values/colors.xml` - Color palette
- `res/values/themes.xml` - Theme definitions
- `res/values/strings.xml` - String resources

## 📤 Export Features

The app supports:
- Saving screenshots to Pictures/NixVision
- Exporting detection reports to Documents/NixVision
- CSV export for analysis
- Sharing via Intent

## 🔒 Permissions

Runtime permissions requested:
- CAMERA (required)
- STORAGE (for saving exports)
- RECORD_AUDIO (for video recording)

## 🚀 Performance Tips

1. Use HD resolution for better FPS
2. Enable GPU acceleration for TFLite
3. Adjust confidence thresholds
4. Use background threads for processing

## 📱 Supported Devices

- Phones (minimum 5" screen)
- Tablets (responsive layout)
- Android 7.0+ (API 24+)

## 🐛 Troubleshooting

### Camera not working
- Check permissions
- Ensure device has camera
- Try different camera selector

### Low FPS
- Reduce resolution
- Disable unnecessary features
- Close other apps

### Models not loading
- Check assets folder
- Verify file paths
- Check model compatibility

## 📄 License

This project is for educational purposes.

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📞 Support

For issues and questions, please check:
- Android documentation
- CameraX guides
- TensorFlow Lite docs
- OpenCV documentation

---

**Built with ❤️ using Kotlin, CameraX, OpenCV, and TensorFlow Lite**
