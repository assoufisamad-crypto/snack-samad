set -eu
mkdir -p ../build/classes
aapt package -f -M AndroidManifest.xml -S res -A Samad/Web -I "$ANDROID_JAR" -F ../build/unsigned.apk
javac --release 8 -classpath "$ANDROID_JAR" -d ../build/classes MainActivity.java MenuUpdate.java
d8 --min-api 26 --lib "$ANDROID_JAR" --output ../build ../build/classes/ma/snacksamad/order/*.class
cd ../build
zip -q unsigned.apk classes.dex
zipalign -f 4 unsigned.apk aligned.apk
if [ ! -f test.jks ]; then keytool -genkeypair -keystore test.jks -storepass android -alias test -keypass android -keyalg RSA -validity 3650 -dname "CN=Snack Samad Test"; fi
apksigner sign --ks test.jks --ks-pass pass:android --out SnackSamad.apk aligned.apk
apksigner verify --verbose SnackSamad.apk
