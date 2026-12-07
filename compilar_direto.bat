@echo off
REM Tenta compilar sem verificar Java
REM Se Java nao funcionar, vai dar erro aqui

setlocal enabledelayedexpansion

echo.
echo ================================================================
echo   TENTANDO COMPILAR
echo ================================================================
echo.

cd /d "%~dp0"

REM Tentar encontrar Java em locais comuns
set "JAVA_PATH="

REM Procurar em Program Files
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-*") do set "JAVA_PATH=%%D\bin\java.exe"
for /d %%D in ("C:\Program Files\Temurin\jdk-*") do set "JAVA_PATH=%%D\bin\java.exe"
for /d %%D in ("C:\Program Files\Java\jdk-*") do set "JAVA_PATH=%%D\bin\java.exe"
for /d %%D in ("%USERPROFILE%\java-tools\jdk-*") do set "JAVA_PATH=%%D\bin\java.exe"
for /d %%D in ("%USERPROFILE%\Downloads\jdk-*") do set "JAVA_PATH=%%D\bin\java.exe"

if defined JAVA_PATH (
    echo [*] Java encontrado em: %JAVA_PATH%
    echo.
) else (
    echo [AVISO] Java nao foi encontrado automaticamente
    echo.
    echo Leia: REINSTALAR_JAVA.txt
    pause
    exit /b 1
)

REM Configurar
set GRADLE_OPTS=-Xmx2048m
set GRADLE_USER_HOME=%USERPROFILE%\.gradle

echo [*] Compilando...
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
    echo   ERRO
    echo ================================================================
    echo.
    echo Leia: REINSTALAR_JAVA.txt
)

pause
