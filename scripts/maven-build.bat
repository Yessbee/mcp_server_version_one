@echo off
REM This batch file opens a command prompt and runs Maven with logging

REM Change to the project directory
cd /d %~dp0..

REM Run Maven with logging
echo Running Maven build with logging...
echo ====================================

REM Using Maven wrapper if available, otherwise using mvn command
if exist mvnw.cmd (
    call mvnw.cmd clean install -X
) else (
    call mvn clean install -X
)

echo ====================================
echo Maven build completed.
echo Check the logs above for details.
pause