# Proof Visualization - Mobile App

Android + Rust cross-platform proof visualization application.

## Architecture

- **Frontend**: Android App (Kotlin + Jetpack Compose)
- **Core Engine**: Rust (mathematical proof parsing/validation) via JNI
- **Visualization**: Compose Canvas for tree diagram rendering
- **Data Storage**: Room (local proof drafts) - future implementation

## Project Structure

```
Proof-Visualization/
├── android_app/          # Complete Android project
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/proofofvisualization/app/
│   │   │   │   ├── MainActivity.kt      # UI with Compose
│   │   │   │   └── ProofEngine.kt       # JNI bridge to Rust
│   │   │   ├── res/                      # Android resources
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   └── build.gradle.kts
├── rust_engine/          # Rust crate (cdylib)
│   ├── src/
│   │   └── lib.rs        # Proof parsing logic + JNI exports
│   └── Cargo.toml
├── cpp_render/           # Reserved for C++ rendering (future)
└── build_rust.sh         # Build script for Rust → .so
```

## Features

### Demo Functionality
1. **Input Box**: Enter proof statements (e.g., `a=b; a+c=b+c`)
2. **Verify Button**: Calls Rust engine via JNI
3. **Result Display**: Shows JSON response from Rust
4. **Tree Visualization**: Hardcoded demo tree rendered on Canvas

### Rust Engine
- `parse_proof(input: String) -> String`: Returns JSON with proof nodes
- Demo creates a 3-node tree structure
- Serializable to JSON using serde

## Prerequisites

### System Requirements
- Android Studio Arctic Fox or later
- JDK 17+
- Rust 1.70+
- Android NDK r25+
- cargo-ndk: `cargo install cargo-ndk`

### Environment Setup

```bash
# Install Rust
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh

# Install cargo-ndk
cargo install cargo-ndk

# Install Android NDK (via Android Studio SDK Manager)
# Or manually set ANDROID_NDK_HOME
export ANDROID_NDK_HOME=$HOME/Library/Android/sdk/ndk/25.2.9519653
```

## Building

### Option 1: Using build script (Recommended)

```bash
cd /path/to/Proof-Visualization
./build_rust.sh
```

This compiles the Rust engine for all Android ABIs:
- arm64-v8a (most modern devices)
- armeabi-v7a (older devices)
- x86_64 (emulators)
- x86 (older emulators)

### Option 2: Manual build

```bash
cd rust_engine
cargo ndk -t arm64-v8a -o ../android_app/app/src/main/jniLibs build --release
```

### Option 3: Automatic (via Gradle)

The Android build automatically triggers Rust compilation:

```bash
cd android_app
./gradlew assembleDebug
```

## Running

### On Emulator

1. Open `android_app/` in Android Studio
2. Create/select an emulator (API 24+)
3. Run (Shift+F10)

### On Physical Device

1. Enable Developer Options on your Android device
2. Enable USB Debugging
3. Connect via USB
4. Run from Android Studio or:

```bash
cd android_app
./gradlew installDebug
```

## Usage Demo

1. Launch the app
2. Enter a proof statement in the input box:
   ```
   a=b; a+c=b+c
   ```
3. Tap "Verify" button
4. Observe:
   - JSON result displayed in card
   - Log output in Logcat (filter: "ProofVisualizer")
   - Tree visualization drawn below

### Expected Log Output

```
D/ProofVisualizer: Verifying proof: a=b; a+c=b+c
D/ProofVisualizer: Rust returned: {"valid":true,"message":"Proof parsed successfully (demo)","nodes":[...]}
```

## Testing JNI Integration

### Unit Test (Rust)

```bash
cd rust_engine
cargo test
```

### Manual Verification

Check that `.so` files exist after build:

```bash
ls -la android_app/app/src/main/jniLibs/*/libproof_engine.so
```

Expected output:
```
arm64-v8a/libproof_engine.so
armeabi-v7a/libproof_engine.so
x86_64/libproof_engine.so
x86/libproof_engine.so
```

## Troubleshooting

### "UnsatisfiedLinkError"
- Ensure `build_rust.sh` completed successfully
- Verify `.so` files exist in `jniLibs/` directories
- Check library name matches: `System.loadLibrary("proof_engine")`

### "cargo-ndk not found"
```bash
cargo install cargo-ndk
```

### Build fails with NDK error
- Verify NDK is installed via Android Studio SDK Manager
- Set `ANDROID_NDK_HOME` environment variable
- Check `local.properties` contains `ndk.dir=/path/to/ndk`

### Compose preview not showing
- Sync Gradle files (File → Sync Project with Gradle Files)
- Rebuild project (Build → Rebuild Project)

## Next Steps

1. **Real Proof Parser**: Implement actual mathematical proof validation logic in Rust
2. **Dynamic Tree Layout**: Replace hardcoded demo with algorithm-driven layout
3. **Interactive Nodes**: Add tap/click handlers for node details
4. **Room Integration**: Persist proof drafts locally
5. **Cloud Sync**: Optional backend for cross-device synchronization
6. **C++ Renderer**: Evaluate mpandroidchart or GraphStream integration

## Screenshots

*(Add screenshots after running on device/emulator)*

1. Main screen with input box
2. After clicking "Verify" with JSON result
3. Tree visualization detail

## Recording Demo

To create the required screencast:

```bash
# Start screen recording on connected device
adb shell screenrecord /sdcard/demo.mp4

# Perform demo actions in app

# Stop recording (Ctrl+C)
# Pull video to computer
adb pull /sdcard/demo.mp4
```

Upload to YouTube/Vimeo and include link in PR description.

## License

MIT License - See LICENSE file for details

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

---

**Status**: ✅ Demo ready for testing on emulator/physical device  
**Target**: Complete within 3 days with working APK
