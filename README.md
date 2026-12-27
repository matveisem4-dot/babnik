<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/26fa26aa-553c-4752-95f2-3b67a57e7438

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

## 3D Model Credits

- **Abandoned Factory** (`app/src/main/assets/factory/scene.gltf`) by `ryxng_` — licensed under CC-BY-4.0 (see `license.txt`).
- **PPSh-41** (`models/ppsh`) by `nghiakua06` — CC-BY-4.0.
- **Pistol with Engravings** (`models/pistol`) by `Mateusz Woliński` — CC-BY-4.0.
- **WW2 Soviet Uniform** (`models/soviet_soldier`) by `tnnv` — CC-BY-4.0.
- **WW2 German Wehrmacht Soldier** (`models/german_soldier`) by `Tactical_Gamer` — CC-BY-4.0.
- **T34 Heavy Tank** (`models/t34_tank`) by `Muhamad Mirza Arrafi` — CC-BY-4.0.
- **WW2 Field Bunker** (`models/bunker`) by `Golden` — CC-BY-4.0.
- **soviet village house** (`models/village_house`) by `SnowziN2` — CC-BY-4.0.
- **Gravity Dam** (`models/gravity_dam`) by `USACE Sacramento District` — CC-BY-4.0.
- **Realistic Tree** (`models/tree`) by `Daniel` — CC-BY-4.0.
- **Zhiguli Soviet Cars** (`models/zhiguli`) by `spacelynxcanfly` — CC-BY-4.0.
- **BOAR - Realistic 3D Model (DEMO FREE)** (`models/boar`) by `WildMesh 3D` — CC-BY-NC-4.0.
- **Wolf with Animations** (`models/wolf`) by `3DHaupt` — CC-BY-NC-SA-4.0.
