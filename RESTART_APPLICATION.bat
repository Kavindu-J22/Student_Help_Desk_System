@echo off
echo ========================================
echo Student Help Desk System - Restart
echo ========================================
echo.

echo Step 1: Stopping all Java processes...
taskkill /F /IM java.exe >nul 2>&1
timeout /t 2 /nobreak >nul
echo Done!
echo.

echo Step 2: Cleaning and rebuilding...
call mvn clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Please check the errors above.
    pause
    exit /b 1
)
echo Done!
echo.

echo Step 3: Starting application...
echo Application will start on http://localhost:8080
echo.
echo Press Ctrl+C to stop the application
echo ========================================
echo.

java -jar target\student-help-desk-0.0.1-SNAPSHOT.jar

pause

