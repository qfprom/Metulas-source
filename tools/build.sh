#!/bin/bash
# Builds the port from source: bash tools/build.sh [java|native|pak|res|dex|games32|apk|all]
# Needs these variables:
#   APK     the original Metulas.apk (v14)
#   ASSETS  the folder with its extracted asset pack (optional, default: assets/ in this repo)
#   UNITY   a Unity editor folder with Android support (only its SDK and NDK are used)
#   SMALI   a folder with smali.jar and baksmali.jar
# Everything is written to build/ and app/build1to1/.
set -e
ROOT="$(cd "$(dirname "$0")/.." && { pwd -W 2>/dev/null || pwd; })"; W="$ROOT/build"; STEP="${1:-all}"; mkdir -p "$W"; cd "$W"
ASSETS="${ASSETS:-$ROOT/assets}"; : "${APK:?}" "${UNITY:?}" "${SMALI:?}"
SDK="$UNITY/Data/PlaybackEngines/AndroidPlayer/SDK"; NDK="$UNITY/Data/PlaybackEngines/AndroidPlayer/NDK"
B="$(ls -d "$NDK"/toolchains/llvm/prebuilt/*/bin | head -1)"; T="--target=aarch64-linux-android29"
want() { [ "$STEP" = all ] || [ "$STEP" = "$1" ]; }

if [ ! -e original/.done ]; then          # unpack the original once
  rm -rf original smali smali32; mkdir original
  python -I -c "import zipfile,sys; z=zipfile.ZipFile(sys.argv[1]); [z.extract(n,'original') for n in z.namelist() if not n.endswith('.pak')]" "$APK"
  java -jar "$SMALI/baksmali.jar" d -o smali original/classes.dex
  java -jar "$SMALI/baksmali.jar" d -o smali32/smali original/assets/games32.apk
  touch original/.done
fi
if want java; then
  rm -rf tool src cls stubs; mkdir -p tool cls stubs
  javac -d tool "$ROOT/tools/Assemble.java"
  java -cp tool Assemble "$ROOT/java" src J4 "$ROOT/tools/class_names.txt"
  ANDROID="$SDK/platforms/android-36/android.jar"
  find "$ROOT/tools/stubs" -name '*.java' > stubs.txt; javac -proc:none -nowarn --release 17 -cp "$ANDROID" -d stubs @stubs.txt
  find src -name '*.java' > list.txt; javac -J-Xmx1g -proc:none -nowarn --release 17 -cp "$ANDROID$(java -XshowSettings:properties -version 2>&1 | sed -n 's/.*path.separator = //p' | tr -d '\r')stubs" -d cls @list.txt
fi
if want native; then
  mkdir -p obj; H="$(ls -t "$ROOT"/native/*/*.h | head -1)"
  for c in "$ROOT"/native/{shared,part1,part2,part3}/*.{cpp,S}; do
    [ -e "$c" ] || continue; o="obj/$(basename "$(dirname "$c")")_$(basename "${c%.*}").o"
    [ "$o" -nt "$c" ] && [ "$o" -nt "$H" ] && continue
    "$B/clang++" $T -std=c++17 -O1 -fPIC -w -I"$ROOT/native/include" -I"$NDK/sources/android/native_app_glue" -c "$c" -o "$o"
  done
  "$B/clang" $T -O2 -fPIC -w -c "$NDK/sources/android/native_app_glue/android_native_app_glue.c" -o glue.o
  "$B/clang++" $T -shared -static-libstdc++ -s -Wl,--no-undefined -Wl,-z,max-page-size=16384 -Wl,--build-id -Wl,-soname,libv40shell.so \
    -u ANativeActivity_onCreate obj/*.o glue.o -Loriginal/lib/arm64-v8a -lopenxr_loader -landroid -llog -lEGL -lGLESv3 -ljnigraphics -lm -o libv40shell.so
fi
for s in pak res dex games32 apk; do
  want $s && python -I "$ROOT/tools/build_apk.py" --apk "$APK" --original original --smali smali --smali32 smali32 --assets "$ASSETS" --unity "$UNITY" --java cls --native libv40shell.so --step $s
done
true
