@echo off
cd /d "%~dp0"
echo Starting Banking Frontend from: %CD%
if not exist node_modules (
  echo Installing project dependencies...
  call npm install
  if errorlevel 1 (
    echo npm install failed. Check Node.js and internet connection.
    pause
    exit /b 1
  )
)
echo.
echo Banking Frontend will open at http://localhost:5174
call npm run dev
