#!/bin/bash
set -e
export JAVA_HOME=~/jdk17
export PATH=$JAVA_HOME/bin:$PATH
export ANDROID_HOME=~/Android/Sdk
BT=$ANDROID_HOME/build-tools/34.0.0
AJ=$ANDROID_HOME/platforms/android-34/android.jar
PROJ=~/workspace/code-editor-native
OUT=$PROJ/out
rm -rf $OUT && mkdir -p $OUT/compiled-res $OUT/classes $OUT/gen
cd $PROJ
echo "== aapt2 compile =="
$BT/aapt2 compile --dir res -o $OUT/compiled-res.zip
echo "== aapt2 link =="
$BT/aapt2 link -o $OUT/app-unsigned.apk \
  -I $AJ \
  --manifest AndroidManifest.xml \
  --java $OUT/gen \
  -A assets \
  --auto-add-overlay \
  $OUT/compiled-res.zip
echo "== javac =="
find src -name '*.java' > $OUT/sources.txt
javac --release 11 -cp $AJ -d $OUT/classes @$OUT/sources.txt $OUT/gen/ro/florin/codeeditor/R.java
echo "== d8 =="
mkdir -p $OUT/dex
$BT/d8 --release --lib $AJ --output $OUT/dex $(find $OUT/classes -name '*.class')
ls -lh $OUT/dex/classes.dex
echo "== add dex to apk =="
cp $OUT/app-unsigned.apk $OUT/app-unsigned2.apk
cd $OUT && zip -j app-unsigned2.apk dex/classes.dex > /dev/null && mv app-unsigned2.apk app-unsigned.apk
echo "== zipalign =="
$BT/zipalign -f -p 4 $OUT/app-unsigned.apk $OUT/app-aligned.apk
echo "== apksigner sign =="
STOREPASS=$(grep 'Store password:' ~/workspace/code-editor-app/KEYSTORE_INFO.md | awk '{print $4}')
$BT/apksigner sign --ks ~/workspace/code-editor-app/release.keystore --ks-key-alias codeeditor --ks-pass pass:"$STOREPASS" --key-pass pass:"$STOREPASS" --out $OUT/app-release.apk $OUT/app-aligned.apk
echo "== verify =="
$BT/apksigner verify --verbose $OUT/app-release.apk
$BT/aapt dump badging $OUT/app-release.apk | head -8
cp $OUT/app-release.apk ~/workspace/downloads/code-editor-release.apk
ls -lh ~/workspace/downloads/code-editor-release.apk
echo BUILD_OK
