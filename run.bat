@echo off
:: ─────────────────────────────────────────────────────────────────
::  Smart Timetable Generator - Build & Run (Windows)
:: ─────────────────────────────────────────────────────────────────

cd /d "%~dp0"

echo ======================================
echo   Smart Timetable Generator - Build
echo ======================================

:: Create output dirs
if not exist out mkdir out
if not exist data mkdir data

:: Collect all Java files
echo [1/2] Compiling...
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed! Check errors above.
    del sources.txt
    pause
    exit /b 1
)

del sources.txt
echo [2/2] Done! Starting application...
echo.

:: Run
java -cp out Main

pause
