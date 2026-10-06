# Builds the EX3 submission zip on the desktop.
#
# Regenerates the readme, rebuilds dto/engine/server/client/WAR, runs the local
# engine and HTTP/JavaFX gates when available, then stages only the approved
# files under TEMP and writes GuessMarket_EX3_316199579_213763873.zip.
#
# Usage:  powershell -ExecutionPolicy Bypass -File scripts\package.ps1
#         powershell -ExecutionPolicy Bypass -File scripts\package.ps1 -SkipTests

param(
    [switch]$SkipTests
)

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$submissionName = 'GuessMarket_EX3_316199579_213763873'
$desktop = [Environment]::GetFolderPath('Desktop')
$stagingName = 'gm-ex3-6a-staging'
$staging = Join-Path $env:TEMP $stagingName
$zipPath = Join-Path $desktop ($submissionName + '.zip')
$tempRoot = [IO.Path]::GetFullPath($env:TEMP)

function Assert-TempChild([string]$Path, [string]$MustContain) {
    $full = [IO.Path]::GetFullPath($Path)
    $root = $tempRoot.TrimEnd('\') + '\'
    if (-not $full.StartsWith($root, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to delete outside TEMP: $full"
    }
    if ($full.TrimEnd('\') -eq $tempRoot.TrimEnd('\')) {
        throw 'Refusing to delete the TEMP root.'
    }
    if ($full -notlike "*$MustContain*") {
        throw "Unexpected path for recursive delete: $full"
    }
}

function Remove-TempChild([string]$Path, [string]$MustContain) {
    Assert-TempChild $Path $MustContain
    if (Test-Path -LiteralPath $Path) {
        Remove-Item -LiteralPath $Path -Recurse -Force
    }
}

Write-Host '[package] Regenerating the readme...'
& powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $project 'scripts\build-readme.ps1')
if ($LASTEXITCODE -ne 0) { throw 'The readme could not be generated.' }

$buildScript = Join-Path $project 'scripts\build-ex3.ps1'
if ($SkipTests) {
    Write-Host '[package] Rebuilding production artifacts without running tests...'
    & powershell -NoProfile -ExecutionPolicy Bypass -File $buildScript -SkipTests
} else {
    Write-Host '[package] Rebuilding production artifacts and running local tests when available...'
    & powershell -NoProfile -ExecutionPolicy Bypass -File $buildScript
}
if ($LASTEXITCODE -ne 0) { throw 'The EX3 build or tests failed, so nothing was packaged.' }

$distEx3 = Join-Path $project 'dist\ex3'
$war = Join-Path $distEx3 'guess-market.war'
$clientJar = Join-Path $distEx3 'guess-market-client.jar'
$dtoJar = Join-Path $distEx3 'guess-market-dto.jar'
$readmePdf = Join-Path $project 'docs\readme.pdf'
$runBat = Join-Path $project 'client\run.bat'
foreach ($required in @($war, $clientJar, $dtoJar, $readmePdf, $runBat)) {
    if (-not (Test-Path -LiteralPath $required)) {
        throw "Missing build artifact: $required"
    }
}

Write-Host '[package] Staging approved files under TEMP...'
Remove-TempChild $staging $stagingName
New-Item -ItemType Directory -Force -Path $staging | Out-Null

Copy-Item -LiteralPath $war -Destination (Join-Path $staging 'guess-market.war') -Force
Copy-Item -LiteralPath $readmePdf -Destination (Join-Path $staging 'readme.pdf') -Force

$clientRoot = Join-Path $staging 'client'
New-Item -ItemType Directory -Force -Path $clientRoot | Out-Null
Copy-Item -LiteralPath $runBat -Destination (Join-Path $clientRoot 'run.bat') -Force
Copy-Item -LiteralPath $clientJar -Destination (Join-Path $clientRoot 'guess-market-client.jar') -Force
Copy-Item -LiteralPath $dtoJar -Destination (Join-Path $clientRoot 'guess-market-dto.jar') -Force

$gsonDir = Join-Path $clientRoot 'lib\gson'
$okDir = Join-Path $clientRoot 'lib\okhttp'
$fxLibDest = Join-Path $clientRoot 'lib\javafx\lib'
$fxBinDest = Join-Path $clientRoot 'lib\javafx\bin'
New-Item -ItemType Directory -Force -Path $gsonDir, $okDir, $fxLibDest, $fxBinDest | Out-Null

Copy-Item -LiteralPath (Join-Path $project 'lib\gson\gson-2.11.0.jar') -Destination (Join-Path $gsonDir 'gson-2.11.0.jar') -Force
foreach ($ok in @('okhttp-4.9.1.jar', 'okio-2.8.0.jar', 'kotlin-stdlib-1.4.10.jar', 'kotlin-stdlib-common-1.4.10.jar')) {
    Copy-Item -LiteralPath (Join-Path $project "lib\okhttp\$ok") -Destination (Join-Path $okDir $ok) -Force
}

$fxLibSrc = Join-Path $project 'lib\javafx\lib'
$fxBinSrc = Join-Path $project 'lib\javafx\bin'
Get-ChildItem -LiteralPath $fxLibSrc -Filter *.jar | ForEach-Object {
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $fxLibDest $_.Name) -Force
}
Get-ChildItem -LiteralPath $fxBinSrc -File | ForEach-Object {
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $fxBinDest $_.Name) -Force
}

$fxJarCount = @(Get-ChildItem -LiteralPath $fxLibDest -Filter *.jar).Count
$fxBinCount = @(Get-ChildItem -LiteralPath $fxBinDest -File).Count
if ($fxJarCount -ne 11) { throw "Expected 11 JavaFX jars, found $fxJarCount" }
if ($fxBinCount -ne 59) { throw "Expected 59 JavaFX native files, found $fxBinCount" }

$strays = Get-ChildItem -LiteralPath $staging -Recurse -File | Where-Object {
    $_.Extension -in '.java', '.class', '.xml', '.log', '.fxml', '.css', '.git'
}
if ($strays) { throw "Files that do not belong in the submission: $($strays.FullName -join ', ')" }
if (Test-Path -LiteralPath (Join-Path $staging 'guess-market-engine.jar')) {
    throw 'engine JAR must not appear outside the WAR'
}

Write-Host '[package] Zipping...'
if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}
Compress-Archive -Path (Join-Path $staging '*') -DestinationPath $zipPath -CompressionLevel Optimal

Write-Host '[package] Verifying the ZIP...'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead($zipPath)
try {
    $names = @($zip.Entries | ForEach-Object { $_.FullName.Replace('\', '/') })
    if ($names.Count -lt 20) { throw "ZIP has too few entries: $($names.Count)" }
    foreach ($name in $names) {
        if ($name.StartsWith('/') -or $name -match '^[A-Za-z]:') {
            throw "ZIP contains an absolute path: $name"
        }
        if ($name.Contains('..')) { throw "ZIP contains .. : $name" }
        $lower = $name.ToLowerInvariant()
        if ($lower -like 'tests/*' -or $lower -like '*/tests/*') { throw "ZIP contains tests: $name" }
        if ($lower -like 'out/*' -or $lower -like 'dist/*') { throw "ZIP contains out/dist: $name" }
        if ($lower.EndsWith('.java')) { throw "ZIP contains source: $name" }
        if ($lower -like '*.git*' -or $lower -like '.cursor/*') { throw "ZIP contains metadata: $name" }
        if ($lower -eq 'guess-market-engine.jar' -or $lower -like '*/guess-market-engine.jar') {
            throw "engine JAR is outside the WAR: $name"
        }
        if ($lower -like '*servlet-api*') { throw "ZIP contains servlet-api: $name" }
        if ($lower -like '*src.zip') { throw "ZIP contains JavaFX src.zip: $name" }
    }
    if ($names -contains 'GuessMarket_EX3_316199579_213763873/guess-market.war') {
        throw 'ZIP has an extra wrapper folder'
    }
    if ($names -notcontains 'guess-market.war') { throw 'ZIP is missing guess-market.war at the root' }
    if ($names -notcontains 'readme.pdf') { throw 'ZIP is missing readme.pdf at the root' }
    if ($names -notcontains 'client/run.bat') { throw 'ZIP is missing client/run.bat' }
    if ($names -notcontains 'client/guess-market-client.jar') { throw 'ZIP is missing client JAR' }
    if ($names -notcontains 'client/guess-market-dto.jar') { throw 'ZIP is missing dto JAR' }

    function Find-ZipEntry([System.IO.Compression.ZipArchive]$archive, [string]$wanted) {
        foreach ($entry in $archive.Entries) {
            if ($entry.FullName.Replace('\', '/') -eq $wanted) {
                return $entry
            }
        }
        return $null
    }

    $runEntry = Find-ZipEntry $zip 'client/run.bat'
    if ($null -eq $runEntry) { throw 'ZIP is missing client/run.bat entry' }
    $reader = New-Object IO.StreamReader ($runEntry.Open())
    try { $runText = $reader.ReadToEnd() } finally { $reader.Dispose() }
    if ($runText -notlike '*%~dp0*') { throw 'run.bat does not use %~dp0' }
    if ($runText -match 'GuessMarket_EX3|מטלות|Desktop\\מטלות') {
        throw 'run.bat points at the work copy'
    }
    if ($runText -notlike '*GuessMarketFxMain*') { throw 'run.bat does not launch GuessMarketFxMain' }
    if ($runText -like '*guess-market-engine.jar*') { throw 'run.bat includes the engine JAR' }
    if ($runText -notlike '*--enable-native-access=javafx.graphics*') {
        throw 'run.bat is missing --enable-native-access=javafx.graphics'
    }

    $warEntry = Find-ZipEntry $zip 'guess-market.war'
    if ($null -eq $warEntry) { throw 'ZIP is missing guess-market.war entry' }
    $warTmp = Join-Path $env:TEMP 'gm-ex3-6a-war-check.war'
    Assert-TempChild $warTmp 'gm-ex3-6a-war-check'
    $out = [IO.File]::Create($warTmp)
    try { $warEntry.Open().CopyTo($out) } finally { $out.Dispose() }
    $inner = [System.IO.Compression.ZipFile]::OpenRead($warTmp)
    try {
        $innerNames = @($inner.Entries | ForEach-Object { $_.FullName.Replace('\', '/').ToLowerInvariant() })
        if (-not ($innerNames -contains 'web-inf/lib/guess-market-engine.jar')) { throw 'WAR missing engine JAR' }
        if (-not ($innerNames -contains 'web-inf/lib/guess-market-dto.jar')) { throw 'WAR missing dto JAR' }
        if (-not ($innerNames | Where-Object { $_ -like '*gson-2.11.0.jar' })) { throw 'WAR missing Gson' }
        if (-not ($innerNames | Where-Object { $_ -like '*jakarta.xml.bind-api.jar' })) { throw 'WAR missing JAXB API' }
        foreach ($innerName in $innerNames) {
            if ($innerName -like '*javafx*') { throw "WAR contains JavaFX: $innerName" }
            if ($innerName -like '*okhttp*') { throw "WAR contains OkHttp: $innerName" }
            if ($innerName -like '*servlet-api*') { throw "WAR contains servlet-api: $innerName" }
        }
    } finally {
        $inner.Dispose()
        Remove-Item -LiteralPath $warTmp -Force
    }

    $clientEntry = Find-ZipEntry $zip 'client/guess-market-client.jar'
    if ($null -eq $clientEntry) { throw 'ZIP is missing client/guess-market-client.jar entry' }
    $clientTmp = Join-Path $env:TEMP 'gm-ex3-6a-client-check.jar'
    Assert-TempChild $clientTmp 'gm-ex3-6a-client-check'
    $cout = [IO.File]::Create($clientTmp)
    try { $clientEntry.Open().CopyTo($cout) } finally { $cout.Dispose() }
    $clientZip = [System.IO.Compression.ZipFile]::OpenRead($clientTmp)
    try {
        foreach ($entry in $clientZip.Entries) {
            $n = $entry.FullName.Replace('\', '/').ToLowerInvariant()
            if ($n.StartsWith('guessmarket/engine/')) { throw "client JAR contains engine: $n" }
            if ($n -like '*servlet*') { throw "client JAR contains servlet: $n" }
        }
    } finally {
        $clientZip.Dispose()
        Remove-Item -LiteralPath $clientTmp -Force
    }

    Write-Host ("ZIP_ENTRIES=" + $names.Count)
} finally {
    $zip.Dispose()
}

Remove-TempChild $staging $stagingName

$hash = (Get-FileHash -LiteralPath $zipPath -Algorithm SHA256).Hash.ToLowerInvariant()
$sizeMb = [math]::Round((Get-Item -LiteralPath $zipPath).Length / 1MB, 2)
Write-Host ''
Write-Host "[package] Done: $zipPath"
Write-Host ("[package] Size: $sizeMb MB")
Write-Host ("[package] SHA-256: $hash")
Write-Host "[package] Structural checks passed."
