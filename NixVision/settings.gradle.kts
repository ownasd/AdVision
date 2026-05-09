pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "NixVision"
include(":app")
include(":detectors:ir_detector")
include(":detectors:led_color_detector")
include(":detectors:shape_detector")
include(":detectors:object_detector")
include(":detectors:motion_detector")
include(":detectors:ocr_reader")
include(":detectors:qr_scanner")
include(":core:camerax")
include(":core:opencv")
include(":core:tflite")
