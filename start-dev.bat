@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo   Starting CodeJudge (Dev Mode)
echo ==========================================
echo.

if not exist "frontend\node_modules" (
    echo [1/3] Installing frontend dependencies...
    pushd frontend
    call npm install
    popd
) else (
    echo [1/3] Frontend dependencies already installed.
)

echo [2/3] Starting Backend (Spring Boot on port 8080)...
set "MVN_CMD=mvn"
where mvn >nul 2>&1
if errorlevel 1 (
    for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
        if exist "%%~D\plugins\maven\lib\maven3\bin\mvn.cmd" (
            set "MVN_CMD=%%~D\plugins\maven\lib\maven3\bin\mvn.cmd"
        )
    )
)

if not defined JAVA_HOME (
    for /d %%D in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
        if exist "%%~D\jbr\bin\java.exe" (
            set "JAVA_HOME=%%~D\jbr"
        )
    )
)

start "CodeJudge Backend" cmd /k "cd /d "%~dp0backend" && "%MVN_CMD%" spring-boot:run"

echo [3/3] Starting Frontend (Vite on port 5173)...
start "CodeJudge Frontend" cmd /k "cd /d "%~dp0frontend" && npm run dev"

echo.
echo ==========================================
echo   Frontend:   http://localhost:5173
echo   Backend:    http://localhost:8080
echo   H2 Console: http://localhost:8080/h2-console
echo ==========================================
echo.
echo Waiting 5 seconds before opening browser...
timeout /t 5 /nobreak >nul
start "" "http://localhost:5173"
