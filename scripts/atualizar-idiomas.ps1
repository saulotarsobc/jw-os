param(
    [ValidateRange(2000, 2099)][int]$Ano = (Get-Date).Year,
    [switch]$SomenteVerificar
)
$ErrorActionPreference = 'Stop'

# O catálogo da publicação anual é menor que a lista geral de idiomas do site.
$pub = 'es' + ($Ano % 100).ToString('00')
$url = "https://b.jw-cdn.org/apis/pub-media/GETPUBMEDIALINKS?output=json&pub=$pub&fileformat=JWPUB&alllangs=1&langwritten=T&txtCMSLang=T"
$response = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 30
$catalog = [Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray()) | ConvertFrom-Json
if ($catalog.pub -ne $pub -or !$catalog.languages.T -or !$catalog.languages.LSB) {
    throw "Catálogo de $Ano indisponível ou incompleto."
}
$dir = Join-Path $PSScriptRoot '../app/src/main/res/raw'
$file = Join-Path $dir 'idiomas.tsv'
$previous = @{}
if (Test-Path -LiteralPath $file) {
    foreach ($line in Get-Content -LiteralPath $file -Encoding utf8) {
        $code, $name = $line -split "`t", 2
        if (!$code -or !$name -or $previous.ContainsKey($code)) {
            throw "Linha inválida ou duplicada no catálogo local: $line"
        }
        $previous[$code] = $name
    }
}

$rows = foreach ($entry in $catalog.languages.PSObject.Properties | Sort-Object Name) {
    $name = $entry.Value.name
    if ($entry.Name -cnotmatch '^[A-Z0-9_-]{1,16}$' -or [string]::IsNullOrWhiteSpace($name) -or $name -match "[\t\r\n]") {
        throw "Idioma inválido no catálogo de $Ano."
    }
    "$($entry.Name)`t$name"
}
$changes = foreach ($row in $rows) {
    $code, $name = $row -split "`t", 2
    if (!$previous.ContainsKey($code)) {
        "+ $code  $name"
    } elseif ($previous[$code] -cne $name) {
        "~ $code  $($previous[$code]) -> $name"
    }
    $previous.Remove($code)
}
$changes = @($changes) + @(foreach ($code in $previous.Keys | Sort-Object) {
    "- $code  $($previous[$code])"
})
if (!$changes.Count) {
    Write-Host "Catálogo de $Ano sem alterações ($($rows.Count) idiomas)."
    return
}
$changes | ForEach-Object { Write-Host $_ }
if ($SomenteVerificar) {
    Write-Host "Catálogo de $Ano com $($rows.Count) idiomas. Nenhum arquivo alterado."
    return
}
[void](New-Item -ItemType Directory -Force -Path $dir)
[IO.File]::WriteAllText($file, ($rows -join "`n") + "`n", [Text.UTF8Encoding]::new($false))
Write-Host "Catálogo de $Ano atualizado com $($rows.Count) idiomas."
