@echo off
chcp 437 >nul

set BACKEND_PORT=8000
set FRONTEND_PORT=3100

echo.
echo === Check port occupancy ===

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%BACKEND_PORT% "') do (
  if not "%%a"=="" (
    echo Kill port %BACKEND_PORT% (PID: %%a)
    taskkill /F /PID %%a >nul 2>&1
  )
)
timeout /t 1 /nobreak >nul

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%FRONTEND_PORT% "') do (
  if not "%%a"=="" (
    echo Kill port %FRONTEND_PORT% (PID: %%a)
    taskkill /F /PID %%a >nul 2>&1
  )
)
timeout /t 1 /nobreak >nul

echo.
echo === Start services ===

start "MBTI-Backend" cmd /k "cd /d %~dp0backend && python start.py"
start "MBTI-Frontend" cmd /k "cd /d %~dp0frontend && pnpm dev"
echo.
echo Two windows opened:
echo   Backend  - http://localhost:8000
echo   Frontend - http://localhost:3100
