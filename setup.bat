@echo off
REM Script de setup para preparar ambiente de desenvolvimento

setlocal enabledelayedexpansion

echo.
echo ==========================================
echo   Agenda Alarm - Setup do Ambiente
echo ==========================================
echo.

REM Verificar Java
echo [*] Verificando JDK 17...
java -version >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [OK] JDK encontrado
) else (
    echo [ERRO] JDK nao encontrado
    echo       Baixe em: https://www.oracle.com/java/technologies/downloads/#java17
    echo       Depois defina JAVA_HOME nas variaveis de ambiente
    pause
    exit /b 1
)

REM Configurar ANDROID_HOME se nao estiver definido
if "%ANDROID_HOME%"=="" (
    echo.
    echo [AVISO] ANDROID_HOME nao esta definida
    echo       Criando com valor padrao: C:\Android\sdk
    set ANDROID_HOME=C:\Android\sdk
    setx ANDROID_HOME "C:\Android\sdk"
)

echo       ANDROID_HOME = %ANDROID_HOME%

REM Verificar se SDK exists
if not exist "%ANDROID_HOME%\platforms" (
    echo.
    echo [AVISO] Android SDK nao encontrado em %ANDROID_HOME%
    echo       Baixe em: https://developer.android.com/tools/releases/cmdline-tools
    echo       E extraia em: %ANDROID_HOME%
    echo.
    pause
)

REM Adicionar ao PATH
set "PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\cmdline-tools\latest\bin;!PATH!"

echo.
echo [*] Testando Gradle...
call .\gradlew.bat --version >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo [OK] Gradle esta pronto
) else (
    echo [AVISO] Gradle pode ter problemas
)

echo.
echo [*] Compilando projeto...
call .\gradlew.bat clean assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   SUCESSO!
    echo ==========================================
    echo.
    echo   APK gerado em:
    echo   app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo   Proximos passos:
    echo   1. Conecte o celular via USB
    echo   2. Execute: adb install -r app\build\outputs\apk\debug\app-debug.apk
    echo   3. Abra o app e ative as permissoes
    echo.
) else (
    echo.
    echo [ERRO] Falha na compilacao
    echo Verifique se JAVA_HOME e ANDROID_HOME estao configurados corretamente
    echo.
)

pause
