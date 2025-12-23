@echo off
echo ============================================
echo  OPENING PROJECT IN ANDROID STUDIO
echo ============================================
echo.
echo This will open your project in Android Studio.
echo After it opens:
echo   1. Wait for Gradle sync to complete (2-5 minutes)
echo   2. Build -^> Rebuild Project
echo   3. Run tests
echo.
echo Press any key to open Android Studio...
pause > nul

REM Try to find Android Studio installation
set "STUDIO_PATH=C:\Program Files\Android\Android Studio\bin\studio64.exe"

if exist "%STUDIO_PATH%" (
    echo Opening Android Studio...
    start "" "%STUDIO_PATH%" "%~dp0"
) else (
    echo ERROR: Android Studio not found at default location
    echo Please open Android Studio manually and:
    echo   File -^> Open -^> Select this folder
    echo.
    echo Looking for Android Studio at: %STUDIO_PATH%
    echo.
    pause
)

echo.
echo If Android Studio opened, wait for Gradle sync to complete.
echo Then follow SETUP_CHECKLIST.md
echo.
pause

