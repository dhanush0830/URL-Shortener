<#
.SYNOPSIS
    Starts the NanoUrl URL Shortener backend (Spring Boot) and frontend (React + Vite)
    in dedicated PowerShell windows using Java 21 without modifying global Java 25 settings.
#>

$ErrorActionPreference = "Stop"

$RepoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $RepoRoot "UrlShortner"
$FrontendDir = Join-Path $RepoRoot "frontend"
$EnvFile = Join-Path $BackendDir ".env"
$EnvExampleFile = Join-Path $BackendDir ".env.example"

Write-Host "=== URL Shortener Launcher ===" -ForegroundColor Cyan

# 1. Locate JDK 21 without overriding global Java 25
$Jdk21Candidates = @(
    Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "jdk-21*" }
    Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "jdk-21*" }
    Get-ChildItem "C:\Program Files\Microsoft" -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -like "jdk-21*" }
) | Where-Object { $_ -ne $null } | Sort-Object Name -Descending

$Jdk21Path = $null
if ($Jdk21Candidates.Count -gt 0) {
    $Jdk21Path = $Jdk21Candidates[0].FullName
} elseif ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    $verOutput = & (Join-Path $env:JAVA_HOME "bin\java.exe") -version 2>&1 | Out-String
    if ($verOutput -match '"21\.') {
        $Jdk21Path = $env:JAVA_HOME
    }
}

if (-not $Jdk21Path) {
    Write-Error "JDK 21 was not found. Install Eclipse Temurin 21 via: winget install --id EclipseAdoptium.Temurin.21.JDK --exact"
    exit 1
}

Write-Host "[OK] Using JDK 21: $Jdk21Path" -ForegroundColor Green

# 2. Check MySQL service status
$mysqlService = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($mysqlService) {
    if ($mysqlService.Status -ne "Running") {
        Write-Warning "MySQL service '$($mysqlService.Name)' is $($mysqlService.Status). Start it before using the backend."
    } else {
        Write-Host "[OK] MySQL service '$($mysqlService.Name)' is Running" -ForegroundColor Green
    }
} else {
    Write-Warning "No MySQL Windows service detected. Ensure MySQL Server is running on localhost:3306."
}

# 3. Verify .env exists in UrlShortner/
if (-not (Test-Path $EnvFile)) {
    Write-Warning "Missing $EnvFile"
    if (Test-Path $EnvExampleFile) {
        Write-Host "Copy $EnvExampleFile to $EnvFile and set DB_PASSWORD and JWT_SECRET before starting the backend." -ForegroundColor Yellow
    }
    exit 1
}
Write-Host "[OK] Found backend environment config: $EnvFile" -ForegroundColor Green

# 4. Install frontend dependencies if missing
if (-not (Test-Path (Join-Path $FrontendDir "node_modules"))) {
    Write-Host "Installing frontend dependencies (npm install)..." -ForegroundColor Yellow
    Push-Location $FrontendDir
    try {
        npm install
    } finally {
        Pop-Location
    }
}

# 5. Launch Backend in a dedicated PowerShell window
$BackendCommand = @"
`$env:JAVA_HOME = '$Jdk21Path'
`$env:PATH = "`$env:JAVA_HOME\bin;`$env:PATH"
Get-Content '$EnvFile' | ForEach-Object {
    `$line = `$_.Trim()
    if (`$line -and -not `$line.StartsWith('#') -and `$line -match '^([^=]+)=(.*)$') {
        [Environment]::SetEnvironmentVariable(`$matches[1].Trim(), `$matches[2].Trim(), 'Process')
    }
}
Set-Location '$BackendDir'
Write-Host 'Starting Spring Boot backend with Java 21...' -ForegroundColor Cyan
java -version
.\mvnw.cmd spring-boot:run
"@

$BackendBytes = [System.Text.Encoding]::Unicode.GetBytes($BackendCommand)
$BackendEncoded = [Convert]::ToBase64String($BackendBytes)

Start-Process powershell -ArgumentList "-NoExit", "-EncodedCommand", $BackendEncoded -WorkingDirectory $BackendDir
Write-Host "[OK] Launched Backend terminal (http://localhost:8080)" -ForegroundColor Green

# 6. Launch Frontend in a dedicated PowerShell window
$FrontendCommand = @"
Set-Location '$FrontendDir'
Write-Host 'Starting React + Vite frontend...' -ForegroundColor Cyan
npm run dev
"@

$FrontendBytes = [System.Text.Encoding]::Unicode.GetBytes($FrontendCommand)
$FrontendEncoded = [Convert]::ToBase64String($FrontendBytes)

Start-Process powershell -ArgumentList "-NoExit", "-EncodedCommand", $FrontendEncoded -WorkingDirectory $FrontendDir
Write-Host "[OK] Launched Frontend terminal (http://localhost:3000)" -ForegroundColor Green

Write-Host ""
Write-Host "Application URLs:" -ForegroundColor Cyan
Write-Host "  Frontend:   http://localhost:3000"
Write-Host "  Backend:    http://localhost:8080"
Write-Host "  Swagger UI: http://localhost:8080/swagger-ui.html"
