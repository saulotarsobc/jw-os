$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$serial = adb get-serialno
if ($LASTEXITCODE -or !$serial -or $serial -eq 'unknown') { throw 'Conecte um único aparelho autorizado.' }
$dir = New-Item -ItemType Directory -Force -Path "$root/build/home-captures"
$package = 'org.jwos.preview'

function Get-HomeMode {
    $mode = adb -s $serial shell settings get global zen_mode
    if ($LASTEXITCODE -or $mode -notmatch '^[0-3]$') { throw 'Não foi possível verificar o Não Perturbe.' }
    return [int]$mode
}

function Wait-HomeMode([int]$Expected, [int]$Seconds) {
    $limit = [DateTime]::UtcNow.AddSeconds($Seconds)
    $refreshed = $false
    do {
        if ((Get-HomeMode) -eq $Expected) {
            $windows = (adb -s $serial shell dumpsys window) -join "`n"
            $visible = ($Expected -eq 0).ToString().ToLowerInvariant()
            if ($windows -match 'mCurrentFocus=Window\{[^\n]*org\.jwos\.preview/org\.jwos\.preview\.MainActivity\}') {
                if ($windows -match "type=statusBars frame=[^\n]*visible=$visible") { return }
                if (!$refreshed -and $Seconds -gt 0) {
                    adb -s $serial shell am start -W -n "$package/.MainActivity" | Out-Null
                    $refreshed = $true
                }
            }
        }
        Start-Sleep -Milliseconds 200
    } while ([DateTime]::UtcNow -lt $limit)
    throw "Não foi possível confirmar a tela inicial e o estado $Expected. Confira o desbloqueio, o acesso ao Não Perturbe e os modos ativos."
}

function Save-HomeFrame([int]$Mode) {
    Wait-HomeMode $Mode 4
    Start-Sleep -Milliseconds 550
    $name = if ($Mode -eq 0) { 'home.png' } else { 'home-nao-perturbe.png' }
    $path = Join-Path $dir.FullName $name
    # Copiar o fluxo binário diretamente evita a conversão de PNG para texto no PowerShell.
    $proc = [System.Diagnostics.Process]::new()
    $proc.StartInfo.FileName = (Get-Command adb.exe).Source
    $proc.StartInfo.Arguments = "-s $serial exec-out screencap -p"
    $proc.StartInfo.UseShellExecute = $false
    $proc.StartInfo.CreateNoWindow = $true
    $proc.StartInfo.RedirectStandardOutput = $true
    $file = [IO.File]::Create($path)
    try {
        [void]$proc.Start()
        $proc.StandardOutput.BaseStream.CopyTo($file)
        $proc.WaitForExit()
        if ($proc.ExitCode -or $file.Length -lt 1024) { throw "Captura incompleta de $name." }
    } finally {
        $file.Dispose()
        $proc.Dispose()
    }
    Wait-HomeMode $Mode 0
    $bytes = [IO.File]::ReadAllBytes($path)
    if ([BitConverter]::ToString($bytes, 0, 8) -ne '89-50-4E-47-0D-0A-1A-0A' -or
        [BitConverter]::ToString($bytes, $bytes.Length-8) -ne '49-45-4E-44-AE-42-60-82') {
        throw "O arquivo $name não é um PNG completo."
    }
    Write-Host "Capturado $name."
}

adb -s $serial shell am start -W -n "$package/.MainActivity" | Out-Null
if ($LASTEXITCODE) { throw 'Falha ao abrir o JW OS.' }
$original = Get-HomeMode
if ($original -notin 0,1) { throw 'Outro modo do Android está ativo. Captura cancelada.' }
Save-HomeFrame $original
try {
    adb -s $serial shell am broadcast --async -n "$package/.HomeCaptureReceiver" -a "$package.CAPTURE" | Out-Null
    if ($LASTEXITCODE) { throw 'Falha ao alternar o modo de captura.' }
    Save-HomeFrame (1 - $original)
} finally {
    Wait-HomeMode $original 12
}
if ((Get-FileHash "$dir/home.png").Hash -eq (Get-FileHash "$dir/home-nao-perturbe.png").Hash) {
    throw 'As duas capturas são idênticas. As imagens anteriores foram preservadas.'
}
foreach ($name in 'home.png','home-nao-perturbe.png') {
    Copy-Item -LiteralPath "$dir/$name" -Destination "$root/images/$name" -Force
}
Write-Host 'Capturas atualizadas e estado original confirmado.'
