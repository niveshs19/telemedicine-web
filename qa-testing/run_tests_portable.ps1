# Portable Maven Test Runner for PowerShell
Write-Host "===================================================" -ForegroundColor Cyan
Write-Host "Setting up Portable Maven environment..." -ForegroundColor Cyan
Write-Host "===================================================" -ForegroundColor Cyan

$dir = Split-Path -Parent $MyInvocation.MyCommand.Path
if (-not $dir) { $dir = Get-Location }
Set-Location $dir

$mavenBin = Join-Path $dir "maven_temp\apache-maven-3.9.6\bin\mvn.cmd"
if (-not (Test-Path $mavenBin)) {
    Write-Host "Downloading Apache Maven 3.9.6 (approx 9 MB)..." -ForegroundColor Yellow
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile "maven.zip"
    
    Write-Host "Extracting Maven binaries..." -ForegroundColor Yellow
    Expand-Archive -Path "maven.zip" -DestinationPath "maven_temp" -Force
    
    Write-Host "Cleaning up download file..." -ForegroundColor Yellow
    Remove-Item "maven.zip" -Force
}

# Update PATH dynamically for current session
$env:PATH = "$(Join-Path $dir 'maven_temp\apache-maven-3.9.6\bin');$env:PATH"

Write-Host "===================================================" -ForegroundColor Cyan
Write-Host "Executing E2E Selenium Test Suite..." -ForegroundColor Cyan
Write-Host "===================================================" -ForegroundColor Cyan

mvn clean test

Write-Host "===================================================" -ForegroundColor Green
Write-Host "Automation Suite execution finished." -ForegroundColor Green
Write-Host "===================================================" -ForegroundColor Green
