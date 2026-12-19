$ErrorActionPreference = 'Stop'
Push-Location "$PSScriptRoot/.."
try {
    & .\gradlew.bat :modules:daily-text:test :app:testDebugUnitTest :app:assembleDebug
    if ($LASTEXITCODE) { throw "Falha nos testes ou na compilação." }
} finally { Pop-Location }
