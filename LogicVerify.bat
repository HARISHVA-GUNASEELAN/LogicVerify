@echo off
title LogicVerify Launcher

cd /d "%~dp0"

where java >nul 2>&1

if errorlevel 1 (
    echo ERROR: Java is not installed or configured in PATH.
    echo Please install Java 25 or newer.
    pause
    exit /b 1
)

if not exist "target\logicverify-1.0.0.jar" (
    echo ERROR: LogicVerify JAR file not found.
    echo Please build the project using mvn clean package.
    pause
    exit /b 1
)

echo Starting LogicVerify...

java -jar "target\logicverify-1.0.0.jar"

if errorlevel 1 (
    echo ERROR: LogicVerify failed to launch.
    echo Make sure Java 25 or newer is installed.
    pause
    exit /b 1
)

exit /b 0
