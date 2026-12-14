@echo off
chcp 65001 >nul
title Encroach update
cd /d "%~dp0"
set "ENC_BAT=%~f0"
powershell -NoProfile -STA -ExecutionPolicy Bypass -Command "$f=$env:ENC_BAT; $t=[IO.File]::ReadAllText($f,[Text.Encoding]::UTF8); $a=$t.IndexOf('::'+'PS1'); $b=$t.IndexOf('::'+'TXT'); $s=$t.Substring($a+5,$b-$a-5); $t=$null; Invoke-Expression $s"
if %errorlevel%==10 exit /b
echo.
pause
exit /b
