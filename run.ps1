
param(
    [string]$JavaFXPath = $env:JAVAFX_HOME
)

$ErrorActionPreference = "Stop"

# Always run from the project directory
Set-Location $PSScriptRoot

# Use the local JavaFX installation if no path is supplied
if (-not $JavaFXPath) {
    $JavaFXPath = "C:\javafx-sdk-17.0.21"
}

$JavaFXLib = Join-Path $JavaFXPath "lib"

Write-Host ""
Write-Host "ASHESI BASKETBALL STATISTICS TRACKER" -ForegroundColor Cyan
Write-Host "------------------------------------"

# Check Java installation
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java is not installed or is not on PATH."
}

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    throw "Java compiler not found. Install JDK 17."
}

# Check JavaFX installation
if (-not (Test-Path "$JavaFXLib\javafx.controls.jar")) {
    throw "JavaFX SDK not found. Supply its installation path using -JavaFXPath."
}

# Check SQLite dependency
if (-not (Test-Path "lib\sqlite-jdbc-3.54.1.0.jar")) {
    throw "SQLite JDBC dependency is missing from lib."
}

# Create output directory
New-Item -ItemType Directory -Force -Path "bin" | Out-Null

# Compile Java source files
Write-Host "Compiling application..." -ForegroundColor Yellow

$sourceFiles = Get-ChildItem "src" -Filter "*.java" |
    ForEach-Object { $_.FullName }

javac --module-path "$JavaFXLib" `
    --add-modules javafx.controls,javafx.fxml `
    -cp "lib/*" `
    -d "bin" `
    $sourceFiles

if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed."
}

# Copy stylesheet
Copy-Item "src/style.css" "bin/style.css" -Force

Write-Host "Compilation successful!" -ForegroundColor Green
Write-Host "Launching application..." -ForegroundColor Yellow

# Launch application
java --module-path "$JavaFXLib" `
    --add-modules javafx.controls,javafx.fxml `
    -cp "bin;lib/*" `
    Main

if ($LASTEXITCODE -ne 0) {
    throw "Application exited with an error."
}
