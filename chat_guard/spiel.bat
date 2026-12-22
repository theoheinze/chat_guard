@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"

set "JAR=target\DeinProjektName-1.0-SNAPSHOT.jar"
set "JAVA_CMD=java"
for /d %%D in ("%USERPROFILE%\.jdks\*21*") do (
    if exist "%%~fD\bin\java.exe" (
        set "JAVA_HOME=%%~fD"
        set "JAVA_CMD=%%~fD\bin\java.exe"
    )
)

if not exist "%JAR%" (
    where mvn >nul 2>&1
    if errorlevel 1 (
        echo Das Spiel wurde noch nicht gebaut - "%JAR%" fehlt.
        echo Bitte zuerst mit Maven bauen: mvn clean package
        pause
        exit /b 1
    )
    echo Baue Chat-Guard...
    call mvn clean package
    if errorlevel 1 (
        echo Build fehlgeschlagen.
        pause
        exit /b 1
    )
)

"%JAVA_CMD%" -jar "%JAR%"
if errorlevel 1 (
    echo.
    echo Start fehlgeschlagen. Bitte sicherstellen, dass Java 21 installiert ist.
    pause
    exit /b 1
)
