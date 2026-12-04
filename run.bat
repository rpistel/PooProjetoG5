@echo off
setlocal
cd /d "%~dp0"

call "%~dp0mvnw.cmd" -q javafx:run
if errorlevel 1 (
    echo.
    echo The game could not start. Review the build output above.
    pause
    exit /b 1
)

pause
