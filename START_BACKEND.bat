@echo off
setlocal
title Smart Parking Backend
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java 17 is not on PATH. Install JDK 17 or use Docker Compose.
  pause
  exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Maven is not on PATH. Install Maven 3.9+ or use Docker Compose.
  pause
  exit /b 1
)

mvn spring-boot:run
if errorlevel 1 pause
