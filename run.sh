#!/bin/bash
# ─────────────────────────────────────────────────────────────────
#  Smart Timetable Generator - Build & Run Script
# ─────────────────────────────────────────────────────────────────

cd "$(dirname "$0")"

echo "======================================"
echo "  Smart Timetable Generator - Build"
echo "======================================"

# Create output dirs
mkdir -p out data

# Compile all Java files
echo "[1/2] Compiling..."
find src -name "*.java" > sources.txt
javac -d out @sources.txt

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Compilation failed! Check errors above."
    rm -f sources.txt
    exit 1
fi

rm -f sources.txt
echo "[2/2] Done! Starting application..."
echo ""

# Run
java -cp out Main
