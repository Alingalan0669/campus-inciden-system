#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p out
find src/main/java -name '*.java' > sources.txt

javac -encoding UTF-8 -d out @sources.txt
java -cp out com.campus.incident.app.Main
