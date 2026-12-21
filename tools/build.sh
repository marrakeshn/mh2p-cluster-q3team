#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
j=ClusterIntegration_Navigation.jar
p=de/audi/app/terminalmode/smartphone/carplay
a=$p/CarPlayClusterIntegration.class
b=$p/MapSession.class
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
exportflag=java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED
java -m jdk.compiler/com.sun.tools.javac.Main --add-exports "$exportflag" -d "$w" src/Make.java
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -d "$w" tools/CarPlayClusterIntegration.java src/MapSession.java
unzip -p "rollback/$j" "$a" > "$w/$a"
java --add-exports "$exportflag" -cp "$w" Make "$w/$a" "$w/$b"
for f in "$a" "$b"; do
  unzip -p "install/$j" "$f" > "$w/ref"
  cmp "$w/ref" "$w/$f"
done
cp "rollback/$j" "$w/$j"
(cd "$w" && zip -q "$j" "$a" "$b")
mkdir -p build
cp "$w/$j" "build/$j"
