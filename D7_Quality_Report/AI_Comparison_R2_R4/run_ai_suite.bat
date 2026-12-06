@echo off
rem Runs the AI-generated R2/R4 suite (kept apart from D4) against the application.
rem Run from the build folder: ai-comparison\run_ai_suite.bat
setlocal
cd /d "%~dp0..\..\system"
set JUNIT=junit-platform-console-standalone.jar
if exist build\ai rmdir /s /q build\ai
mkdir build\ai\app build\ai\tests
javac -encoding UTF-8 -d build\ai\app src\registration\*.java
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -cp "build\ai\app;%JUNIT%" -d build\ai\tests ..\D7_Quality_Report\AI_Comparison_R2_R4\generated\*.java
if errorlevel 1 exit /b 1
java -jar "%JUNIT%" execute --disable-banner --disable-ansi-colors --details-theme=ascii --class-path "build\ai\app;build\ai\tests" --select-package aigen --reports-dir build\ai\reports
exit /b %ERRORLEVEL%
