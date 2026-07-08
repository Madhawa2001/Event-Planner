@echo off
setlocal EnableDelayedExpansion

set "BASE_DIR=%~dp0"
set "MAVEN_VERSION=3.9.9"
set "MAVEN_HOME=%BASE_DIR%.mvn\apache-maven-%MAVEN_VERSION%"
set "MAVEN_BIN=%MAVEN_HOME%\bin\mvn.cmd"

if not exist "%MAVEN_BIN%" (
  set "ARCHIVE=%BASE_DIR%.mvn\apache-maven-%MAVEN_VERSION%-bin.zip"
  set "URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip"
  if not exist "%BASE_DIR%.mvn" mkdir "%BASE_DIR%.mvn"
  echo Downloading Apache Maven %MAVEN_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri '!URL!' -OutFile '!ARCHIVE!' -ErrorAction Stop"
  if errorlevel 1 exit /b 1
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '!ARCHIVE!' -DestinationPath '%BASE_DIR%.mvn' -Force -ErrorAction Stop"
  if errorlevel 1 exit /b 1
)

call "%MAVEN_BIN%" %*
