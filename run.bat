@echo off
setlocal

:: Automatically add your Java installation to the terminal's PATH temporarily
set "PATH=%PATH%;C:\Program Files\Java\jdk-26.0.1\bin"

echo Compiling SecureChat Project...
mkdir bin 2>nul
javac -d bin src/com/securechat/*.java
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)
echo Compilation successful.
echo Starting Application...
java -cp bin com.securechat.MainDashboard
pause
