#!/bin/bash
# build_rust.sh - Compile Rust code to Android shared libraries

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUST_DIR="$SCRIPT_DIR/rust_engine"
ANDROID_APP_DIR="$SCRIPT_DIR/android_app"
JNI_LIBS_DIR="$ANDROID_APP_DIR/app/src/main/jniLibs"

echo "=== Building Rust Engine for Android ==="
echo "Rust directory: $RUST_DIR"
echo "Output directory: $JNI_LIBS_DIR"

# Check if cargo-ndk is installed
if ! command -v cargo-ndk &> /dev/null; then
    echo "cargo-ndk not found. Installing..."
    cargo install cargo-ndk
fi

# Create output directory
mkdir -p "$JNI_LIBS_DIR"

# Build for all Android ABIs
echo "Building for arm64-v8a..."
cargo ndk -t arm64-v8a -o "$JNI_LIBS_DIR" build --release

echo "Building for armeabi-v7a..."
cargo ndk -t armeabi-v7a -o "$JNI_LIBS_DIR" build --release

echo "Building for x86_64..."
cargo ndk -t x86_64 -o "$JNI_LIBS_DIR" build --release

echo "Building for x86..."
cargo ndk -t x86 -o "$JNI_LIBS_DIR" build --release

echo "=== Build Complete ==="
echo "Shared libraries copied to: $JNI_LIBS_DIR"
ls -la "$JNI_LIBS_DIR"/*/
