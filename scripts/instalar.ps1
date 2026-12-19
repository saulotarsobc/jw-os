$ErrorActionPreference = 'Stop'
& "$PSScriptRoot/testar.ps1"
$serial = adb get-serialno
if ($LASTEXITCODE -or !$serial -or $serial -eq 'unknown') { throw "Conecte um único aparelho autorizado." }
Write-Host "Instalando ou atualizando JW OS Teste em $serial sem limpar os dados..."
adb -s $serial install --no-streaming -r "$PSScriptRoot/../app/build/outputs/apk/debug/app-debug.apk"
if ($LASTEXITCODE) { throw "O Android recusou a instalação. Confira a mensagem do ADB acima." }
adb -s $serial shell am start -W -n org.jwos.preview/.MainActivity
if ($LASTEXITCODE) { throw "Não foi possível abrir o app." }
