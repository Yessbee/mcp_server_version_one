@echo off
REM This batch file opens a command prompt and runs Maven with verbose logging

REM Change to the project directory
cd /d %~dp0..

REM Create logs directory if it doesn't exist
if not exist logs mkdir logs

REM Run Maven with detailed logging and output to file
echo Running Maven build with detailed logging...
echo ==============================================
echo Logging to logs\maven-build.log

REM Using Maven wrapper if available, otherwise using mvn command
if exist mvnw.cmd (
    call mvnw.cmd clean install -e -X > logs\maven-build.log 2>&1
) else (
    call mvn clean install -e -X > logs\maven-build.log 2>&1
)

echo ==============================================
echo Maven build completed.
echo Logs saved to logs\maven-build.log
echo ==============================================

REM Display last 20 lines of the log file
echo Last 20 lines of the log:
echo =============================
powershell Get-Content logs\maven-build.log -Tail 20

pause