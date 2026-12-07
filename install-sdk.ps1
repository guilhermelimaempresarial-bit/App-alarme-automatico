# Script de instalação do Android SDK e JDK 17
# Execute como Administrador

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "  Instalador - Agenda Alarm SDK" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""

# Verificar se está rodando como administrador
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole] "Administrator")

if (-not $isAdmin) {
    Write-Host "ERRO: Este script precisa ser executado como Administrador" -ForegroundColor Red
    Write-Host "Clique com botao direito em PowerShell e escolha 'Executar como administrador'" -ForegroundColor Yellow
    pause
    exit 1
}

# 1. Verificar Java
Write-Host "[1] Verificando Java..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "    [OK] Java encontrado:" -ForegroundColor Green
    Write-Host "    $($javaVersion[0])" -ForegroundColor Green
} else {
    Write-Host "    [ERRO] Java nao encontrado" -ForegroundColor Red
    Write-Host "    Baixe em: https://www.oracle.com/java/technologies/downloads/#java17" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""

# 2. Criar diretórios
Write-Host "[2] Criando diretórios..." -ForegroundColor Yellow
$sdkDir = "C:\Android\sdk"
$cmdlineDir = "$sdkDir\cmdline-tools\latest"

if (-not (Test-Path $sdkDir)) {
    New-Item -ItemType Directory -Path $sdkDir | Out-Null
    Write-Host "    [OK] Diretório criado: $sdkDir" -ForegroundColor Green
} else {
    Write-Host "    [OK] Diretório já existe: $sdkDir" -ForegroundColor Green
}

Write-Host ""

# 3. Verificar/Instalar sdkmanager
Write-Host "[3] Verificando Android SDK..." -ForegroundColor Yellow

if (Test-Path "$cmdlineDir\bin\sdkmanager.bat") {
    Write-Host "    [OK] SDK Manager encontrado" -ForegroundColor Green
} else {
    Write-Host "    [AVISO] SDK Manager nao encontrado" -ForegroundColor Yellow
    Write-Host "    Baixe em: https://developer.android.com/tools/releases/cmdline-tools" -ForegroundColor Yellow
    Write-Host "    Extraia em: $sdkDir\cmdline-tools\latest" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""

# 4. Configurar variáveis de ambiente
Write-Host "[4] Configurando variáveis de ambiente..." -ForegroundColor Yellow

$javaHome = "C:\Program Files\Java\jdk-17"
if (Test-Path $javaHome) {
    [Environment]::SetEnvironmentVariable("JAVA_HOME", $javaHome, "User")
    Write-Host "    [OK] JAVA_HOME = $javaHome" -ForegroundColor Green
}

[Environment]::SetEnvironmentVariable("ANDROID_HOME", $sdkDir, "User")
Write-Host "    [OK] ANDROID_HOME = $sdkDir" -ForegroundColor Green

Write-Host ""

# 5. Instalar ferramentas necessárias
Write-Host "[5] Instalando ferramentas Android..." -ForegroundColor Yellow
Write-Host "    Isso pode levar 5-10 minutos..." -ForegroundColor Cyan

$env:ANDROID_HOME = $sdkDir

& "$cmdlineDir\bin\sdkmanager.bat" `
    --install `
    "platform-tools" `
    "build-tools;34.0.0" `
    "platforms;android-34" `
    "ndk;26.0.10792818"

if ($LASTEXITCODE -eq 0) {
    Write-Host "    [OK] Ferramentas instaladas com sucesso" -ForegroundColor Green
} else {
    Write-Host "    [AVISO] Houve um problema na instalacao" -ForegroundColor Yellow
}

Write-Host ""

# 6. Adicionar ao PATH (na sessão atual)
Write-Host "[6] Configurando PATH..." -ForegroundColor Yellow
$env:Path += ";$sdkDir\platform-tools;$cmdlineDir\bin"
Write-Host "    [OK] PATH atualizado" -ForegroundColor Green

Write-Host ""

# 7. Verificação final
Write-Host "[7] Verificação final..." -ForegroundColor Yellow

$adbPath = "$sdkDir\platform-tools\adb.exe"
if (Test-Path $adbPath) {
    & $adbPath --version | Select-Object -First 1 | ForEach-Object {
        Write-Host "    [OK] ADB pronto: $_" -ForegroundColor Green
    }
} else {
    Write-Host "    [ERRO] ADB nao encontrado em $adbPath" -ForegroundColor Red
}

Write-Host ""
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "  INSTALACAO CONCLUIDA!" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Proximos passos:" -ForegroundColor Cyan
Write-Host "1. Feche e reabra PowerShell para as variaveis atualizarem" -ForegroundColor Cyan
Write-Host "2. Execute: .\gradlew.bat assembleDebug" -ForegroundColor Cyan
Write-Host "3. Instale o APK: adb install -r app\build\outputs\apk\debug\app-debug.apk" -ForegroundColor Cyan
Write-Host ""

pause
