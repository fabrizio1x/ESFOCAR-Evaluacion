# Inicia ms-rubricas y ms-evaluaciones conectados a la base PostgreSQL en Neon.
# Lee las variables DB_URL, DB_USER y DB_PASSWORD desde backend\neon.env
# Uso:  powershell -ExecutionPolicy Bypass -File .\iniciar-neon.ps1

$backend = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $backend "neon.env"

if (-not (Test-Path $envFile)) {
    Write-Host "No se encontro el archivo neon.env en $backend" -ForegroundColor Red
    Write-Host "Copia neon.env.example como neon.env y completa DB_URL, DB_USER y DB_PASSWORD con los datos de Neon." -ForegroundColor Yellow
    exit 1
}

foreach ($line in Get-Content $envFile) {
    $trimmed = $line.Trim()
    if ($trimmed -eq "" -or $trimmed.StartsWith("#")) { continue }
    $idx = $trimmed.IndexOf("=")
    if ($idx -lt 1) { continue }
    $key = $trimmed.Substring(0, $idx).Trim()
    $value = $trimmed.Substring($idx + 1).Trim()
    Set-Item -Path "Env:$key" -Value $value
    Write-Host "Variable $key cargada"
}

if (-not $env:DB_URL) {
    Write-Host "neon.env no define DB_URL; los servicios usarian H2 local." -ForegroundColor Yellow
}

$gradlew = Join-Path $backend "gradlew.bat"

Write-Host "Iniciando ms-rubricas (puerto 8081)..." -ForegroundColor Green
Start-Process powershell -WorkingDirectory $backend -ArgumentList "-NoExit", "-Command", "& '$gradlew' :ms-rubricas:bootRun"

Write-Host "Iniciando ms-evaluaciones (puerto 8082)..." -ForegroundColor Green
Start-Process powershell -WorkingDirectory $backend -ArgumentList "-NoExit", "-Command", "& '$gradlew' :ms-evaluaciones:bootRun"

Write-Host "Listo. Cada microservicio se abrio en su propia ventana."
