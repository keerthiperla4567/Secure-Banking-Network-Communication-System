@echo off
cd /d "%~dp0"
echo Compiling Java source files...
javac -encoding UTF-8 -d src src\*.java
if errorlevel 1 (
  echo.
  echo Compilation failed.
  pause
  exit /b 1
)
echo.
echo Starting BankShield AI - Secure Banking Network & IDS at http://localhost:8081
java -cp src WebServer
pause
