@echo off
setlocal
title Smart Parking AI Engine
cd /d "%~dp0ai-engine"

where python >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Python 3.11+ is required.
  pause
  exit /b 1
)

if not exist .venv (
  python -m venv .venv
)

call .venv\Scripts\activate.bat
python -m pip install --upgrade pip
pip install -r requirements.txt
python generate_dataset.py
python train.py
uvicorn app.main:app --host 0.0.0.0 --port 8000
if errorlevel 1 pause
