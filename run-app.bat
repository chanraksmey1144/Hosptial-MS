@echo off
setlocal
cd /d "%~dp0"
set CLASSPATH=app\bin;app\hospitalms\lib\mysql-connector-j-9.6.0.jar
java -cp "%CLASSPATH%" hospitalms.Main
endlocal
