@echo off
REM Script para compilar o Agenda Alarm localmente

setlocal enabledelayedexpansion

echo.
echo ================================================================
echo   AGENDA ALARM - BUILD LOCAL
echo ================================================================
echo.

REM Obter diretório do script
set PROJECT_DIR=%~dp0
cd /d "%PROJECT_DIR%"

echo [*] Diretorio do projeto: %PROJECT_DIR%
echo.

REM Verificar se gradlew existe
if not exist "gradlew.bat" (
    echo [ERRO] gradlew.bat nao encontrado!
    echo Este script deve estar na raiz do projeto.
    pause
    exit /b 1
)

REM Verificar se Java está disponível
echo [*] Verificando Java...
java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [AVISO] Java nao encontrado. Instalando...
    echo.
    echo Abrindo PowerShell para instalar JDK 17...
    echo Por favor, aguarde...
    echo.
    
    REM Executar script de setup do Java
    powershell -NoProfile -ExecutionPolicy Bypass -File "%PROJECT_DIR%setup_java.ps1"
    
    if %ERRORLEVEL% NEQ 0 (
        echo [ERRO] Falha ao instalar Java
        pause
        exit /b 1
    )
    
    REM Recarregar PATH
    call :refreshPath
)

echo [OK] Java esta pronto
echo.

echo [*] Usando Gradle Wrapper (versao local)
echo.

REM Configurar variáveis de ambiente
set GRADLE_OPTS=-Xmx2048m -XX:+UseG1GC
set GRADLE_USER_HOME=%USERPROFILE%\.gradle

REM Se JAVA_HOME não está definido, definir
if not defined JAVA_HOME (
    if exist "%USERPROFILE%\java-tools\jdk-17" (
        set JAVA_HOME=%USERPROFILE%\java-tools\jdk-17
        echo [*] JAVA_HOME configurado: %JAVA_HOME%
    )
)

echo [*] Compilando APK...
echo     Isso pode levar 10-15 minutos na primeira vez
echo.

REM Executar build
call gradlew.bat clean assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================================
    echo   BUILD CONCLUIDO COM SUCESSO!
    echo ================================================================
    echo.
    echo [*] APK gerado em:
    echo     app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo [*] Para instalar no celular:
    echo     adb install -r app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo     OU duplo-clique: instalar_celular.bat
    echo.
    pause
) else (
    echo.
    echo ================================================================
    echo   ERRO NA COMPILACAO
    echo ================================================================
    echo.
    echo Verifique os erros acima
    echo.
    pause
    exit /b 1
)
exit /b 0

:refreshPath
REM Recarregar PATH do registro
for /f "tokens=2*" %%A in ('reg query HKCU\Environment /v PATH') do set "USERPATH=%%B"
for /f "tokens=2*" %%A in ('reg query HKLM\SYSTEM\CurrentControlSet\Control\Session Manager\Environment /v PATH') do set "SYSPATH=%%B"
set "PATH=%USERPATH%;%SYSPATH%"
goto :eof
