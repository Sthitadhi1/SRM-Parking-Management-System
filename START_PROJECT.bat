@echo off
setlocal
title Smart Parking Platform - One Click Startup
cd /d "%~dp0"

echo ========================================================
echo  Smart Parking Reservation and Space Optimization System
echo ========================================================
echo.

echo [1/4] Starting AI engine...
start "Smart Parking AI Engine" cmd /k "%~dp0START_AI_ENGINE.bat"
timeout /t 3 /nobreak >nul

echo [2/4] Starting backend...
start "Smart Parking Backend" cmd /k "%~dp0START_BACKEND.bat"
timeout /t 5 /nobreak >nul

echo [3/4] Starting frontend...
start "Smart Parking Frontend" cmd /k "%~dp0START_FRONTEND.bat"

echo [4/4] Waiting for website and opening browser...
set SITE_READY=0
for /l %%i in (1,1,30) do (
  powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing http://localhost:3000 -TimeoutSec 2; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>nul
  if not errorlevel 1 (
    set SITE_READY=1
    goto OPEN_SITE
  )
  timeout /t 1 /nobreak >nul
)

:OPEN_SITE
start http://localhost:3000
echo.
echo Frontend: http://localhost:3000
echo Backend:  http://localhost:8080/swagger-ui.html
echo AI API:   http://localhost:8000/docs
pause
