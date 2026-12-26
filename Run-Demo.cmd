@echo off
setlocal
cd /d "%~dp0"
set "JAVA_EXE=java"
if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
"%JAVA_EXE%" -version
if errorlevel 1 goto failed
set "APP=target\Sale_system-0.0.1-SNAPSHOT.jar"
if not exist "%APP%" (
    call mvnw.cmd clean package
    if errorlevel 1 goto failed
)
echo.
echo Open http://127.0.0.1:8080/auth/login when the server is ready.
echo Choose buyer or admin. Press Ctrl+C to stop the demo.
echo.
"%JAVA_EXE%" -jar "%APP%" --spring.profiles.active=demo --server.port=8080
if errorlevel 1 goto failed
exit /b 0
:failed
echo Check Java 21, port 8080 and the message above.
pause
exit /b 1
