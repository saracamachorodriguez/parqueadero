@echo off
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot
cd /d "%~dp0"
C:\maven\bin\mvn javafx:run
pause
