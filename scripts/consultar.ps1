param([ValidatePattern('^[a-zA-Z0-9_-]{1,16}$')][string]$Idioma = 'T')
$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
$originalEncoding = [Console]::OutputEncoding
try {
    [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
    & .\gradlew.bat --console=plain -q :modules:daily-text:consultar "-Pidioma=$Idioma" | Out-String -Stream
    if ($LASTEXITCODE) { throw "Consulta sem sucesso." }
} finally {
    [Console]::OutputEncoding = $originalEncoding
    Pop-Location
}
