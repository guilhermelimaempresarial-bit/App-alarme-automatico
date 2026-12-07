@echo off
REM Script simples para compilar sem verificar Java

cd /d "%~dp0"

REM Configurar JAVA_HOME manualmente
set JAVA_HOME=%USERPROFILE%\java-tools\jdk-17
set GRADLE_OPTS=-Xmx2048m
set GRADLE_USER_HOME=%USERPROFILE%\.gradle

echo.
echo ================================================================
echo   COMPILANDO AGENDA ALARM
echo ================================================================
echo.
echo [*] Iniciando Gradle...
echo.

call gradlew.bat clean assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================================
    echo   SUCESSO!
    echo ================================================================
    echo.
    echo APK gerado: app\build\outputs\apk\debug\app-debug.apk
    echo.
) else (
    echo.
    echo ================================================================
    echo   ERRO NA COMPILACAO
    echo ================================================================
    echo.
    if not exist "%JAVA_HOME%" (
        echo [ERRO] Java nao encontrado em: %JAVA_HOME%
        echo.
        echo Instale Java primeiro:
        echo 1. Execute: setup_java.ps1
        echo 2. Depois execute este arquivo novamente
    )
)

pause
