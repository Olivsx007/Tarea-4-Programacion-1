# Ejecuta el proyecto Java contra MySQL local.
# La contraseña se solicita al ejecutar y no se guarda en este archivo.
$ErrorActionPreference = "Stop"

$env:DB_URL = "jdbc:mysql://localhost:3306/almacenitlafinal?serverTimezone=UTC"
$env:DB_USER = "root"

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Host "Maven no se encuentra en PATH. Abre una nueva terminal de VS Code y comprueba mvn -version." -ForegroundColor Red
    exit 1
}

$securePassword = Read-Host "Introduce la contraseña de MySQL local para el usuario root" -AsSecureString
$pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
try {
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    mvn clean compile exec:java
    if ($LASTEXITCODE -ne 0) {
        Write-Host "El proyecto no pudo ejecutarse. Lee el error que aparece arriba." -ForegroundColor Red
    }
}
finally {
    if ($pointer -ne [IntPtr]::Zero) { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:DB_URL -ErrorAction SilentlyContinue
    Remove-Item Env:DB_USER -ErrorAction SilentlyContinue
}
