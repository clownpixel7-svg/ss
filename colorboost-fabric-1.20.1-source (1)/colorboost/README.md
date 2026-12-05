# Color Boost (Fabric 1.20.1, client-side)

Color grading shader with sliders for saturation, contrast, brightness and hue.

Keys (Controls > Color Boost):
K = open settings (sliders update the world live) | L = toggle on/off

Build with GitHub Actions (see workflow) or locally:
    gradle wrapper --gradle-version 8.6
    ./gradlew build
Jar: build/libs/colorboost-1.0.0.jar. Needs Fabric Loader 0.15+ and Fabric API 0.92.2+1.20.1.
Settings are saved in config/colorboost.json.
