# Script para instalar JDK 17 automaticamente (Versao 2 - Link corrigido)

Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "  INSTALANDO JDK 17" -ForegroundColor Cyan
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host ""

# Configuracao
$localJavaDir = "$env:USERPROFILE\java-tools"
$jdkDir = "$localJavaDir\jdk-17"
$jdkZip = "$localJavaDir\jdk17.zip"

# Tentar multiplos links
$downloadLinks = @(
    "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.11%2B9/OpenJDK17U-jdk_x64_windows_hotspot_17.0.11_9.zip",
    "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.10%2B7/OpenJDK17U-jdk_x64_windows_hotspot_17.0.10_7.zip",
    "https://api.adoptopenjdk.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/adoptopenjdk"
)

Write-Host "[*] Criando diretorio: $localJavaDir" -ForegroundColor Yellow

if (-not (Test-Path $localJavaDir)) {
    New-Item -ItemType Directory -Path $localJavaDir -Force | Out-Null
}

Write-Host "[*] Tentando baixar JDK 17..." -ForegroundColor Yellow
Write-Host ""

$downloadSuccess = $false

foreach ($url in $downloadLinks) {
    Write-Host "[*] Tentando: $url" -ForegroundColor Gray
    
    try {
        $ProgressPreference = 'Continue'
        Invoke-WebRequest -Uri $url -OutFile $jdkZip -UseBasicParsing -TimeoutSec 600
        
        if (Test-Path $jdkZip) {
            $fileSizeMB = [math]::Round((Get-Item $jdkZip).Length / 1MB, 2)
            Write-Host "[OK] Download concluido" -ForegroundColor Green
            Write-Host "    Tamanho: $fileSizeMB MB" -ForegroundColor Green
            $downloadSuccess = $true
            break
        }
    } catch {
        Write-Host "[X] Link falhou" -ForegroundColor Gray
        Remove-Item $jdkZip -Force -ErrorAction SilentlyContinue
        continue
    }
}

if (-not $downloadSuccess) {
    Write-Host ""
    Write-Host "[ERRO] Nao consegui baixar JDK 17" -ForegroundColor Red
    Write-Host ""
    Write-Host "SOLUCAO: Baixe manualmente" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "1. Vá em: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    Write-Host "2. Baixe: Windows x64 (JDK) - .zip" -ForegroundColor Cyan
    Write-Host "3. Descompacte em: $localJavaDir\jdk-17" -ForegroundColor Cyan
    Write-Host "4. Execute: build_simples.bat" -ForegroundColor Cyan
    Write-Host ""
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
Write-Host "Execute: .\build_simples.bat" -ForegroundColor Cyan
Write-Host ""

pause
