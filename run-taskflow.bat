
@echo off
cd /d "%~dp0"

echo Starting TaskFlow...

"C:\Program Files\Java\jdk1.8.0_202\bin\java.exe" -cp "target\classes" vn.seminar.gui.TaskManagementApp

pause
