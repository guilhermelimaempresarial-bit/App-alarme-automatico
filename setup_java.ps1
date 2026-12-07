# Script para instalar JDK 17 automaticamente

Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "  INSTALANDO JDK 17" -ForegroundColor Cyan
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host ""

# Configuracao
$jdkURL = "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.9%2B9/OpenJDK17U-jdk_x64_windows_hotspot_17.0.9_9.zip"
$localJavaDir = "$env:USERPROFILE\java-tools"
$jdkDir = "$localJavaDir\jdk-17"
$jdkZip = "$localJavaDir\jdk17.zip"

Write-Host "[*] Criando diretorio: $localJavaDir" -ForegroundColor Yellow

if (-not (Test-Path $localJavaDir)) {
    New-Item -ItemType Directory -Path $localJavaDir -Force | Out-Null
}

Write-Host "[*] Baixando JDK 17 (pode levar 5-10 minutos)..." -ForegroundColor Yellow
Write-Host "    URL: $jdkURL" -ForegroundColor Gray
Write-Host ""

try {
    $ProgressPreference = 'Continue'
    Invoke-WebRequest -Uri $jdkURL -OutFile $jdkZip -UseBasicParsing -TimeoutSec 600
    
    $fileSizeMB = [math]::Round((Get-Item $jdkZip).Length / 1MB, 2)
    Write-Host "[OK] Download concluido" -ForegroundColor Green
    Write-Host "    Tamanho: $fileSizeMB MB" -ForegroundColor Green
    
} catch {
    Write-Host "[ERRO] Falha ao baixar: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "Baixe manualmente de:" -ForegroundColor Yellow
    Write-Host "https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    pause
    exit 1
}

Write-Host ""
Write-Host "[*] Extraindo JDK..." -ForegroundColor Yellow

try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    [System.IO.Compression.ZipFile]::ExtractToDirectory($jdkZip, $localJavaDir)
    
    $extractedFolder = Get-ChildItem $localJavaDir -Directory | Where-Object { $_.Name -match "jdk-" } | Select-Object -First 1
    
    if ($extractedFolder -and $extractedFolder.Name -ne "jdk-17") {
        Write-Host "[*] Renomeando $($extractedFolder.Name) para jdk-17..." -ForegroundColor Yellow
        Rename-Item -Path $extractedFolder.FullName -NewName "jdk-17" -Force
    }
    
    Write-Host "[OK] Extracao concluida" -ForegroundColor Green
    
    Remove-Item $jdkZip -Force -ErrorAction SilentlyContinue
    
} catch {
    Write-Host "[ERRO] Falha ao extrair: $_" -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""
Write-Host "[*] Configurando variavel JAVA_HOME..." -ForegroundColor Yellow

$profilePath = $PROFILE
if (-not (Test-Path $profilePath)) {
    New-Item -ItemType File -Path $profilePath -Force | Out-Null
}

$javaHomeCommand = "`$env:JAVA_HOME = '$jdkDir'"

if (-not (Select-String -Path $profilePath -Pattern "JAVA_HOME" -ErrorAction SilentlyContinue)) {
    Add-Content -Path $profilePath -Value $javaHomeCommand
    Write-Host "[OK] Adicionado ao perfil PowerShell" -ForegroundColor Green
}

$env:JAVA_HOME = $jdkDir
$env:Path += ";$jdkDir\bin"

Write-Host "[OK] JAVA_HOME configurado: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

Write-Host "[*] Testando Java..." -ForegroundColor Yellow
& "$jdkDir\bin\java.exe" -version

Write-Host ""
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "[OK] JDK 17 INSTALADO COM SUCESSO!" -ForegroundColor Green
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Proximo passo:" -ForegroundColor Yellow
Write-Host "Execute: .\build_local.bat" -ForegroundColor Cyan
Write-Host ""

pause
