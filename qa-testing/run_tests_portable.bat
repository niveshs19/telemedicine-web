@echo off
title Portable Maven Test Runner
echo ===================================================
echo Setting up Portable Maven environment...
echo ===================================================

cd /d "%~dp0"

:: Check if Maven is already downloaded
if not exist "maven_temp\apache-maven-3.9.6\bin\mvn.cmd" (
    echo Downloading Apache Maven 3.9.6 (approx 9 MB)...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'maven.zip'"
    
    echo Extracting Maven binaries...
    powershell -Command "Expand-Archive -Path 'maven.zip' -DestinationPath 'maven_temp' -Force"
    
    echo Cleaning up download file...
    del /q maven.zip
)

:: Set PATH environment variable for local CMD window
set PATH=%CD%\maven_temp\apache-maven-3.9.6\bin;%PATH%

echo ===================================================
echo Executing E2E Selenium Test Suite...
echo ===================================================
call mvn clean test

echo ===================================================
echo Automation Suite execution finished.
echo ===================================================
pause
