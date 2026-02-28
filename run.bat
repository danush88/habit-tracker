@echo off
setlocal enabledelayedexpansion

echo ╔══════════════════════════════════════════╗
echo ║   HabitFlow - Starting on Windows        ║
echo ╚══════════════════════════════════════════╝

echo Step 1: Cleaning previous compilation...
if exist "target\classes" rmdir /s /q "target\classes"
mkdir "target\classes" 2>nul
mkdir "target\classes\static" 2>nul

echo Step 2: Compiling Java files...
echo.

REM Get the current directory with proper quoting
set "CURRENT_DIR=%CD%"
echo Current directory: %CURRENT_DIR%

REM Create sources.txt with quoted paths
cd /d "src\main\java"
dir /s /B *.java > "%CURRENT_DIR%\sources.txt"
cd /d "%CURRENT_DIR%"

REM Compile using the sources file
javac -d "target\classes" -cp "target\classes" @"sources.txt"

if %errorlevel% neq 0 (
    echo.
    echo ❌ Compilation failed!
    del sources.txt 2>nul
    pause
    exit /b %errorlevel%
)

del sources.txt 2>nul
echo ✅ Compilation successful!

echo Step 3: Copying resources...
if exist "src\main\resources\static" (
    xcopy /E /I /Y "src\main\resources\static\*" "target\classes\static\" > nul
) else (
    echo Warning: static folder not found!
)

echo Step 4: Starting server...
echo.
echo 🌐 Server will start at http://localhost:8080
echo.
echo Press Ctrl+C to stop the server
echo.
java -cp "target\classes" com.habittracker.Main

if %errorlevel% neq 0 (
    echo.
    echo ❌ Failed to start server!
    echo Make sure all files compiled correctly.
)

pause