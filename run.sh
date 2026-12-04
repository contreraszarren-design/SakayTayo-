#!/bin/sh
# Compiles the Java backend and starts the server. Run it from anywhere: sh run.sh
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp backend/lib/gson.jar -d out $(find backend/src -name "*.java") || exit 1
java -cp "out:backend/lib/gson.jar" sakaytayo.Main
