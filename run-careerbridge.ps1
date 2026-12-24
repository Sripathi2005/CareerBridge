# CareerBridge Local Launcher (uses IntelliJ bundled Java 21 + Maven 3 + isolated MariaDB 10.4 on port 3307)
$ErrorActionPreference = "Stop"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectDir

$dataDir = "C:\Users\91934\.gemini\antigravity\brain\28087238-2083-4323-ac5e-8dbff2a6efe6\scratch\cb-mariadb-data"
$mysqld = "C:\xampp\mysql\bin\mysqld.exe"
$javaHome = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\jbr"
$mvnCmd = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd"

# Start isolated MariaDB on port 3307 if not already listening
$port3307 = Get-NetTCPConnection -State Listen -LocalPort 3307 -ErrorAction SilentlyContinue
if (-not $port3307) {
    if ((Test-Path $mysqld) -and (Test-Path $dataDir)) {
        Write-Host "Starting isolated MariaDB 10.4 on 127.0.0.1:3307..." -ForegroundColor Cyan
        Start-Process -FilePath $mysqld -ArgumentList @(
            "--datadir=$dataDir",
            "--port=3307",
            "--bind-address=127.0.0.1",
            "--character-set-server=utf8mb4",
            "--collation-server=utf8mb4_unicode_ci"
        ) -WindowStyle Minimized
        Start-Sleep -Seconds 3
    } else {
        Write-Host "Warning: MariaDB on port 3307 not found; using configured DB_URL." -ForegroundColor Yellow
    }
}

$env:JAVA_HOME = $javaHome
if (-not $env:DB_URL) {
    $env:DB_URL = "jdbc:mysql://127.0.0.1:3307/careerbridge_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata&characterEncoding=UTF-8"
}
if (-not $env:DB_USERNAME) { $env:DB_USERNAME = "root" }
if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = "" }

Write-Host "Launching CareerBridge at http://localhost:8080 ..." -ForegroundColor Green
& $mvnCmd spring-boot:run
