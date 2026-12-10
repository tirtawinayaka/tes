@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out ^
  src\travelbudget\model\*.java ^
  src\travelbudget\ui\*.java ^
  src\travelbudget\Main.java
if errorlevel 1 (
  echo Kompilasi gagal.
  pause
  exit /b 1
)
start "" javaw -cp out travelbudget.Main
