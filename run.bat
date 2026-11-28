@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo   SecureSync - Compiling and Launching...
echo ==========================================

if not exist out mkdir out

javac -encoding UTF-8 -d out src\Main.java src\model\*.java src\crypto\*.java src\util\*.java src\ui\*.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Ensure JDK 17 is installed and javac is on PATH.
    pause
    exit /b 1
)

echo Compilation successful! Starting SecureSync...
start "" javaw -cp out Main
endlocal
