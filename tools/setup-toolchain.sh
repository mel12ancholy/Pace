#!/usr/bin/env bash
# 下载 JDK 17 / Gradle 8.7 / Android SDK 到项目内 .toolchain，避免污染系统。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TC="$ROOT/.toolchain"
mkdir -p "$TC"

# 所有缓存/临时目录都放 D 盘项目内，避免写入 C 盘用户目录
export GRADLE_USER_HOME="$TC/gradle-home"
export ANDROID_USER_HOME="$TC/android-home"
export TMPDIR="$TC/tmp"
mkdir -p "$GRADLE_USER_HOME" "$ANDROID_USER_HOME" "$TMPDIR"
export TEMP="$(cygpath -w "$TMPDIR")"
export TMP="$TEMP"

log() { printf '\n[%s] %s\n' "$(date +%H:%M:%S)" "$*"; }

download() {
  local url="$1" out="$2"
  if [ -f "$out" ]; then
    log "已存在 $(basename "$out")"
    return 0
  fi
  log "下载 $url"
  curl -fL --retry 3 --retry-delay 2 --connect-timeout 20 -o "$out.part" "$url"
  mv "$out.part" "$out"
}

JDK_ZIP="$TC/jdk17.zip"
JDK_URL="https://mirrors.tuna.tsinghua.edu.cn/Adoptium/17/jdk/x64/windows/OpenJDK17U-jdk_x64_windows_hotspot_17.0.21.1_2.zip"
if [ ! -x "$TC/jdk/bin/java.exe" ]; then
  download "$JDK_URL" "$JDK_ZIP"
  rm -rf "$TC/jdk_extract"
  mkdir -p "$TC/jdk_extract"
  unzip -q "$JDK_ZIP" -d "$TC/jdk_extract"
  JDK_DIR="$(find "$TC/jdk_extract" -maxdepth 1 -mindepth 1 -type d | head -1)"
  if [ -z "$JDK_DIR" ]; then
    echo "JDK 解压失败" >&2
    exit 1
  fi
  rm -rf "$TC/jdk"
  mv "$JDK_DIR" "$TC/jdk"
  rm -rf "$TC/jdk_extract" "$JDK_ZIP"
fi

GRADLE_ZIP="$TC/gradle-8.7-bin.zip"
GRADLE_URL="https://mirrors.cloud.tencent.com/gradle/gradle-8.7-bin.zip"
if [ ! -x "$TC/gradle-8.7/bin/gradle" ]; then
  download "$GRADLE_URL" "$GRADLE_ZIP"
  rm -rf "$TC/gradle-8.7"
  unzip -q "$GRADLE_ZIP" -d "$TC"
  rm -f "$GRADLE_ZIP"
fi

export JAVA_HOME="$TC/jdk"
export PATH="$JAVA_HOME/bin:$PATH"

log "Java 版本"
java -version

SDK="$TC/android-sdk"
CMDLINE="$SDK/cmdline-tools/latest"
if [ ! -f "$CMDLINE/bin/sdkmanager.bat" ]; then
  CMDLINE_ZIP="$TC/cmdline-tools.zip"
  CMDLINE_URL="https://mirrors.cloud.tencent.com/AndroidSDK/commandlinetools-win-11076708_latest.zip"
  download "$CMDLINE_URL" "$CMDLINE_ZIP"
  rm -rf "$TC/cmdline_extract"
  mkdir -p "$TC/cmdline_extract"
  unzip -q "$CMDLINE_ZIP" -d "$TC/cmdline_extract"
  mkdir -p "$SDK/cmdline-tools"
  rm -rf "$CMDLINE"
  mv "$TC/cmdline_extract/cmdline-tools" "$CMDLINE"
  rm -rf "$TC/cmdline_extract" "$CMDLINE_ZIP"
fi

# sdkmanager.bat 需要 Windows 形式的 JAVA_HOME
SDK_JAVA_HOME="$(cygpath -w "$TC/jdk")"
SDK_ROOT_WIN="$(cygpath -w "$SDK")"
SDK_USER_HOME_WIN="$(cygpath -w "$ANDROID_USER_HOME")"
export SDK_TEST_BASE_URL="https://mirrors.cloud.tencent.com/AndroidSDK/"
export JAVA_OPTS="-Duser.home=$SDK_USER_HOME_WIN"

log "使用腾讯 AndroidSDK 镜像接受许可证"
printf 'y\n%.0s' {1..100} | JAVA_HOME="$SDK_JAVA_HOME" "$CMDLINE/bin/sdkmanager.bat" --sdk_root="$SDK_ROOT_WIN" --licenses > "$TC/licenses.log" 2>&1 || true

log "安装 platforms;android-34 / build-tools;34.0.0 / platform-tools"
JAVA_HOME="$SDK_JAVA_HOME" "$CMDLINE/bin/sdkmanager.bat" --sdk_root="$SDK_ROOT_WIN" \
  "platforms;android-34" "build-tools;34.0.0" "platform-tools"

if [ ! -f "$SDK/platforms/android-34/android.jar" ] || [ ! -f "$SDK/build-tools/34.0.0/aapt2.exe" ]; then
  echo "SDK 安装不完整，请检查 $TC/licenses.log 与上方 sdkmanager 输出" >&2
  exit 1
fi

printf 'sdk.dir=%s\n' "$(cygpath -m "$SDK")" > "$ROOT/local.properties"

log "工具链就绪"
log "JAVA_HOME=$JAVA_HOME"
log "ANDROID_HOME=$SDK"
