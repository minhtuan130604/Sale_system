@echo off
setlocal
cd /d "%~dp0"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-21*") do if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if errorlevel 1 goto failed
set "APP=target\Sale_system-0.0.1-SNAPSHOT.jar"
if not exist "%APP%" (
    call mvnw.cmd clean package
    if errorlevel 1 goto failed
)
echo.
echo L and P Storefront V2.3 - http://127.0.0.1:8082/
echo Press Ctrl+C to stop the demo.
echo.
java -jar "%APP%" --spring.profiles.active=demo --server.port=8082
if errorlevel 1 goto failed
exit /b 0
:failed
echo Check Java 21, port 8082 and the message above.
pause
exit /b 1
