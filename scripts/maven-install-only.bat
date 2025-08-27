@echo off
REM This batch file opens a command prompt and runs Maven install (without clean)

REM Change to the project directory
cd /d D:\IdeaProjects\McpServerVersionOne

REM Run Maven install
echo Running Maven install (without clean)...
echo ====================================

REM Using Maven wrapper if available, otherwise using mvn command
if exist mvnw.cmd (
    call mvnw.cmd install -X
) else (
    call mvn install -X
)

echo ====================================
echo Maven install completed.
echo Check the logs above for details.

REM Keep the command prompt open
cmd /k