@echo off
cd /d "%~dp0"
echo ====================================================
echo  SkillSync - Console App (runs in terminal)
echo ====================================================
if not exist bin mkdir bin
echo Compiling Java source files...
javac -cp "lib/*" -d bin src/com/util/*.java src/com/model/*.java src/com/dao/*.java src/App.java
if %errorlevel% neq 0 (
    echo Compilation failed! Please ensure JDK is installed.
    pause
    exit /b %errorlevel%
)
echo Starting SkillSync console app...
java -cp "bin;lib/*" App
pause