# Run from any directory: .\generate-textures.ps1 [-AsepritePath ...] [-SkipRefresh]
[CmdletBinding()]
param(
    [string]$AsepritePath = $env:ASEPRITE_PATH,
    [switch]$SkipRefresh
)

$ErrorActionPreference = 'Stop'
if (-not $AsepritePath) {
    $candidates = @(
        (Get-Command aseprite.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty Source)
        (Get-Process -Name Aseprite -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Path)
        "$env:ProgramFiles\Aseprite\Aseprite.exe"
        "$env:LOCALAPPDATA\Programs\Aseprite\Aseprite.exe"
    )
    foreach ($drive in Get-PSDrive -PSProvider FileSystem) {
        $candidates += Join-Path $drive.Root 'SteamLibrary\steamapps\common\Aseprite\Aseprite.exe'
        $candidates += Join-Path $drive.Root 'Program Files (x86)\Steam\steamapps\common\Aseprite\Aseprite.exe'
    }
    $AsepritePath = $candidates | Where-Object {
        $_ -and (Test-Path -LiteralPath $_ -PathType Leaf)
    } | Select-Object -First 1
}
if (-not $AsepritePath -or -not (Test-Path -LiteralPath $AsepritePath -PathType Leaf)) {
    throw 'Aseprite not found. Supply -AsepritePath or set ASEPRITE_PATH.'
}
$AsepritePath = (Resolve-Path -LiteralPath $AsepritePath).Path

Push-Location -LiteralPath $PSScriptRoot
try {
    & $AsepritePath -b art/parts.aseprite --script art/export.lua | Out-Host
    if ($LASTEXITCODE -ne 0) { throw "Aseprite export failed ($LASTEXITCODE)." }

    if (Get-Command node.exe -ErrorAction SilentlyContinue) {
        & node.exe art/models.cjs --check
        if ($LASTEXITCODE -ne 0) { throw 'Item model validation failed.' }
    } else {
        Write-Warning 'Node.js not found. Skipping item model validation.'
    }
    if (-not $SkipRefresh) {
        & .\gradlew.bat processResources
        if ($LASTEXITCODE -ne 0) { throw 'Gradle resource refresh failed.' }
    }
} finally {
    Pop-Location
}
