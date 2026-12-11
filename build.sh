#!/bin/bash
set -euo pipefail
ROOT="$PWD"
mkdir -p /tmp/apex-tools "$ROOT/public"
cd /tmp/apex-tools
curl -fsSL https://corretto.aws/downloads/latest/amazon-corretto-17-x64-linux-jdk.tar.gz -o jdk.tgz
tar -xzf jdk.tgz
export JAVA_HOME="$(find /tmp/apex-tools -maxdepth 1 -type d -name 'amazon-corretto-17*' | head -1)"
export PATH="$JAVA_HOME/bin:$PATH"
curl -fsSL https://downloads.gradle.org/distributions/gradle-8.9-bin.zip -o gradle.zip
unzip -q gradle.zip
curl -fsSL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -o sdk.zip
unzip -q sdk.zip
export ANDROID_HOME=/tmp/apex-tools/android
mkdir -p "$ANDROID_HOME/cmdline-tools"
mv cmdline-tools "$ANDROID_HOME/cmdline-tools/latest"
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null || true
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-35" "build-tools;35.0.0"
cd "$ROOT"
/tmp/apex-tools/gradle-8.9/bin/gradle --no-daemon assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk public/apex-one.apk
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose public/apex-one.apk
sha256sum public/apex-one.apk
