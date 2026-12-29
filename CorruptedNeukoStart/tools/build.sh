#!/bin/sh
# Builds jars/corruptedneuko.jar. Usage: tools/build.sh <starsector-core folder> <crew_replacer.jar> <ExerelinCore.jar>
set -eu
[ $# -eq 3 ] || { sed -n 2p "$0"; exit 1; }
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/stubs" "$out/classes"
cp="$1/starfarer.api.jar:$1/json.jar:$1/log4j-1.2.9.jar:$1/lwjgl.jar:$1/lwjgl_util.jar:$2:$3"
find tools/stubs -name '*.java' -exec javac --release 17 -d "$out/stubs" {} +
find jars/src -name '*.java' -exec javac --release 17 -Xlint:all,-classfile,-options -cp "$cp:$out/stubs" -d "$out/classes" {} +
jar cf jars/corruptedneuko.jar -C "$out/classes" .
