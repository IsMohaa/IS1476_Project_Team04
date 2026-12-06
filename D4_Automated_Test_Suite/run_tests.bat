@echo off
rem IS 1476 - automated test suite (D4). Run from anywhere: run_tests.bat
rem Compiles the application and the suite, runs every test, and writes the XML report.
setlocal
cd /d "%~dp0..\system"

set JUNIT=junit-platform-console-standalone.jar
if not exist "%JUNIT%" (
    echo Missing %JUNIT% - put it in this folder, beside src and data.
    exit /b 2
)

if exist build rmdir /s /q build
mkdir build\app build\tests

echo [1/3] Compiling the application...
javac -encoding UTF-8 -d build\app src\registration\*.java
if errorlevel 1 exit /b 1

echo [2/3] Compiling the test suite...
javac -encoding UTF-8 -cp "build\app;%JUNIT%" -d build\tests ..\D4_Automated_Test_Suite\tests\qa\*.java
if errorlevel 1 exit /b 1

echo [3/3] Running the tests...
java -jar "%JUNIT%" execute --disable-banner --disable-ansi-colors --details-theme=ascii --class-path "build\app;build\tests" --select-package qa --reports-dir test-reports
set RESULT=%ERRORLEVEL%

echo.
echo Full results: test-reports\TEST-junit-jupiter.xml
exit /b %RESULT%
