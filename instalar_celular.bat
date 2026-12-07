@echo off
REM Script para instalar o app no celular via ADB
REM Requer: Android SDK Platform Tools ou ADB instalado

setlocal enabledelayedexpansion

echo.
echo ================================================================
echo   INSTALAR AGENDA ALARM NO CELULAR
echo ================================================================
echo.

REM Obter diretório do script
set PROJECT_DIR=%~dp0
cd /d "%PROJECT_DIR%"

REM Caminho do APK
set APK_PATH=%PROJECT_DIR%app\build\outputs\apk\debug\app-debug.apk

echo [*] Verificando APK...
if not exist "%APK_PATH%" (
    echo [ERRO] APK não encontrado em:
    echo        %APK_PATH%
    echo.
    echo [*] Compile primeiro com: build_local.bat
    pause
    exit /b 1
)
echo [OK] APK encontrado
echo.

echo [*] Verificando se adb está disponível...
where adb > nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [AVISO] ADB não encontrado no PATH
    echo.
    echo [*] Tentando usar: C:\android\platform-tools\adb.exe
    if not exist "C:\android\platform-tools\adb.exe" (
        echo [ERRO] ADB não encontrado!
        echo.
        echo Para instalar ADB:
        echo 1. Baixe em: https://developer.android.com/tools/releases/platform-tools
        echo 2. Descompacte em: C:\android\platform-tools
        echo 3. Ou adicione ao PATH
        echo.
        pause
        exit /b 1
    )
    set ADB_PATH=C:\android\platform-tools\adb.exe
) else (
    set ADB_PATH=adb
)
echo [OK] ADB disponível
echo.

echo [*] Verificando conexão do celular...
%ADB_PATH% devices
echo.

echo [*] Verificando se tem celular conectado...
%ADB_PATH% devices | findstr /v "List" | findstr /v "adb" > nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERRO] Nenhum celular detectado!
    echo.
    echo [*] Verifique:
    echo    1. Cabo USB está conectado?
    echo    2. Depuração USB ativada? (Configurações ^> Opções de desenvolvedor)
    echo    3. Autorizou depuração no celular?
    echo.
    pause
    exit /b 1
)
echo [OK] Celular detectado
echo.

echo [*] Instalando app...
echo     Caminho: %APK_PATH%
echo.

%ADB_PATH% install -r "%APK_PATH%"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================================
    echo   INSTALAÇÃO CONCLUÍDA COM SUCESSO!
    echo ================================================================
    echo.
    echo [*] App instalado no celular
    echo [*] Nome do app: Agenda Alarm
    echo [*] Procure na lista de Aplicativos do seu celular
    echo.
    echo [*] Próximas ações:
    echo    1. Abra o app no celular
    echo    2. Clique nos 3 botões de permissões
    echo    3. Configure o tempo (padrão: 9 minutos)
    echo    4. Clique em "Testar Alarme" para verificar
    echo.
    pause
) else (
    echo.
    echo ================================================================
    echo   ERRO NA INSTALAÇÃO
    echo ================================================================
    echo.
    echo [ERRO] Falha ao instalar o app
    echo.
    echo Possíveis causas:
    echo - App já instalado (tente: adb uninstall com.exemplo.agendaalarm)
    echo - Permissão negada
    echo - Cabo desconectado
    echo.
    pause
    exit /b 1
)
