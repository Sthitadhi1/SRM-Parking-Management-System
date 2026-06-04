@echo off
setlocal
title Smart Parking Frontend
cd /d "%~dp0frontend"

where node >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Node.js 18+ is required.
  pause
  exit /b 1
)

if not exist node_modules (
  echo Installing frontend dependencies...
  call npm install
  if errorlevel 1 pause & exit /b 1
)

npm run dev
if errorlevel 1 pause
