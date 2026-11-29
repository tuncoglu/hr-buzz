#!/usr/bin/env bash
# The HR Buzz watch app with the Data Layer (the phone can send it the coach setup). This is
# the watch build Play gets; ../build-wear.sh still makes quick builds without it.
#   ./build.sh release   ../hr-buzz-wear-release.aab (+ .apk): never debuggable, signed with
#                        the upload key. Version numbers are ../build-wear.sh's, or
#                        VERSION_CODE=103 VERSION_NAME=1.2
#   ./build.sh           ../hr-buzz-wear.apk: debug, signed with the local debug key, so it
#                        installs over `DEBUG_BUILD=1 ../build-wear.sh` and keeps its data
#   DEV_ID=1 ./build.sh  debug as com.enftc.hrbuzz.dev ("HR Buzz dev"), to pair with the phone's
#                        DEV_ID=1 ../ondevice/build.sh for testing "Send setup to watch"
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-$HOME/.cache/polar-hr-toolchain/jdk}"
export ANDROID_HOME="${ANDROID_HOME:-/opt/android-sdk}"
GRADLE="${GRADLE:-$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.*-bin/*/gradle-9.*/bin/gradle 2>/dev/null | sort -V | tail -1)}"
[ -x "$GRADLE" ] || { echo "Gradle 9 not found (set GRADLE)"; exit 1; }
[ -z "${DEV_ID:-}" ] || [ "${1:-}" != release ] || { echo "DEV_ID is for debug builds only"; exit 1; }

# AGP takes the package from `namespace`, so the watch manifest is copied without it, with the
# receiver for the phone's coach setup added (it needs Play services, which only this build has).
DEV_ID="${DEV_ID:-}" python3 -I - <<'PY'
import os
x = open("../wear/AndroidManifest.xml").read()
y = x.replace('\n    package="com.enftc.hrbuzz">', '>', 1)
assert y != x, "manifest layout changed: fix the package line handling in wear-gradle/build.sh"
svc = ('        <!-- The coach setup from the phone app ("Send setup to watch"). -->\n'
       '        <service\n'
       '            android:name=".CoachSetupReceiver"\n'
       '            android:exported="true">\n'
       '            <intent-filter>\n'
       '                <action android:name="com.google.android.gms.wearable.REQUEST_RECEIVED" />\n'
       '                <data android:scheme="wear" android:host="*"\n'
       '                    android:path="/hrbuzz/coach-setup" />\n'
       '            </intent-filter>\n'
       '        </service>\n')
z = y.replace("    </application>", svc + "    </application>", 1)
assert z != y, "no </application> in the watch manifest"
if os.environ.get("DEV_ID"):
    w = z.replace('android:label="@string/app_name"', 'android:label="HR Buzz dev"', 1)
    assert w != z, "no app label in the watch manifest"
    z = w
os.makedirs("app/src/main", exist_ok=True)
open("app/src/main/AndroidManifest.xml", "w").write(z)
PY

# One place for the version: whatever ../build-wear.sh defaults to, unless set here.
export VERSION_CODE="${VERSION_CODE:-$(sed -n 's/^VERSION_CODE="${VERSION_CODE:-\(.*\)}"/\1/p' ../build-wear.sh)}"
export VERSION_NAME="${VERSION_NAME:-$(sed -n 's/^VERSION_NAME="${VERSION_NAME:-\(.*\)}"/\1/p' ../build-wear.sh)}"
[ -n "$VERSION_CODE" ] && [ -n "$VERSION_NAME" ] || { echo "could not read the version from ../build-wear.sh"; exit 1; }
export PATH="$JAVA_HOME/bin:$PATH"
BT="$(ls -d "${ANDROID_HOME}"/build-tools/*/ | sort -V | tail -1)"

if [ "${1:-}" = release ]; then
    # shellcheck source=/dev/null
    source ../signing.sh
    "$GRADLE" --no-daemon -q :app:assembleRelease :app:bundleRelease
    APK=app/build/outputs/apk/release/app-release.apk
    AAB=app/build/outputs/bundle/release/app-release.aab
    [ -f "$APK" ] && [ -f "$AAB" ] || { echo "Gradle did not make the release files"; exit 1; }
    # Read the badging in full: grep -q would close the pipe early and, with pipefail, fail.
    BADGING="$("$BT/aapt2" dump badging "$APK")"
    if grep -q 'application-debuggable' <<<"$BADGING"; then
        echo "release build is debuggable; refusing"; exit 1
    fi
    grep -q "uses-feature: name='android.hardware.type.watch'" <<<"$BADGING" \
        || { echo "release build is not a watch app; refusing"; exit 1; }
    "$BT/apksigner" verify --print-certs "$APK" | grep -q "CN=HR Buzz Upload" \
        || { echo "release APK is not signed by the upload key; refusing"; exit 1; }
    jarsigner -verify "$AAB" | grep -q '^jar verified' \
        && keytool -printcert -jarfile "$AAB" | grep -q "Owner: CN=HR Buzz Upload" \
        || { echo "release bundle is not signed by the upload key; refusing"; exit 1; }
    cp "$APK" ../hr-buzz-wear-release.apk
    cp "$AAB" ../hr-buzz-wear-release.aab
    echo "==> built watch version $VERSION_NAME (code $VERSION_CODE), signed by the upload key"
    ls -lh ../hr-buzz-wear-release.apk ../hr-buzz-wear-release.aab
    exit 0
fi

"$GRADLE" --no-daemon -q :app:assembleDebug
OUTAPK=../hr-buzz-wear.apk
[ -n "${DEV_ID:-}" ] && OUTAPK=../hr-buzz-wear-dev.apk
cp app/build/outputs/apk/debug/app-debug.apk "$OUTAPK"
ls -lh "$OUTAPK"
