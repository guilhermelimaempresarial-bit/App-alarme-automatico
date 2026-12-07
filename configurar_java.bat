@echo off
REM Script para configurar JAVA_HOME manualmente

setlocal enabledelayedexpansion

echo.
echo ================================================================
echo   CONFIGURAR JAVA_HOME
echo ================================================================
echo.

REM Procurar por instalacoes conhecidas do Temurin/Java
set "FOUND_JAVA="

REM Verificar locais comuns
if exist "C:\Program Files\Eclipse Adoptium" (
    echo [*] Encontrado: C:\Program Files\Eclipse Adoptium
    for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-*") do (
        set "FOUND_JAVA=%%D"
        echo     Versao: %%~nxD
    )
)

if exist "C:\Program Files\Temurin" (
    echo [*] Encontrado: C:\Program Files\Temurin
    for /d %%D in ("C:\Program Files\Temurin\jdk-*") do (
        set "FOUND_JAVA=%%D"
        echo     Versao: %%~nxD
    )
)

if exist "C:\Program Files\Java" (
    echo [*] Encontrado: C:\Program Files\Java
    for /d %%D in ("C:\Program Files\Java\jdk-*") do (
        set "FOUND_JAVA=%%D"
        echo     Versao: %%~nxD
    )
)

if not defined FOUND_JAVA (
    echo [ERRO] Nenhuma instalacao de Java encontrada!
    echo.
    echo Procure em:
    echo   • C:\Program Files\Eclipse Adoptium
    echo   • C:\Program Files\Temurin
    echo   • C:\Program Files\Java
    echo.
    echo Se nao encontrou, reinstale o Temurin!
    pause
    exit /b 1
)

echo.
echo [*] Configurando JAVA_HOME...
set JAVA_HOME=%FOUND_JAVA%
echo [OK] JAVA_HOME = %JAVA_HOME%
echo.

REM Adicionar ao PATH
set PATH=%JAVA_HOME%\bin;%PATH%

REM Testar
echo [*] Testando Java...
%JAVA_HOME%\bin\java.exe -version

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================================
    echo   SUCESSO!
    echo ================================================================
    echo.
    echo Java esta configurado e funcionando!
    echo.
    echo Proximo passo: Duplo-clique em build_simples.bat
    echo.
    pause
) else (
    echo.
    echo [ERRO] Java nao funciona!
    pause
    exit /b 1
)
