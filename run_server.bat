@echo off
cd /d "%~dp0"
echo ====================================================
echo  SkillSync - Java Backend API Server (Port 8080)
echo ====================================================
if not exist bin mkdir bin
echo Compiling Java source files...
javac -cp "lib/*" -d bin src/com/config/*.java src/com/util/*.java src/com/model/*.java src/com/dao/*.java src/com/service/*.java src/com/server/*.java src/com/test/*.java
if %errorlevel% neq 0 (
    echo Compilation failed! Please ensure JDK is installed.
    pause
    exit /b %errorlevel%
)
echo Starting SkillSync API Server on http://localhost:8080/api ...
java -cp "bin;lib/*" com.server.ApiServer
pause
