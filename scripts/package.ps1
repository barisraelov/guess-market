# Builds the EX2 submission zip on the desktop.
#
# Runs a fresh build, regenerates the readme, gathers exactly the files that belong in
# the submission and nothing else, and zips the lot.
#
# Usage:  powershell -ExecutionPolicy Bypass -File scripts\package.ps1

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$submissionName = 'GuessMarket_EX2_316199579_213763873'
$desktop = [Environment]::GetFolderPath('Desktop')
$staging = Join-Path $env:TEMP $submissionName
$zipPath = Join-Path $desktop ($submissionName + '.zip')

Write-Host '[package] Regenerating the readme...'
& powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $project 'scripts\build-readme.ps1')
if ($LASTEXITCODE -ne 0) { throw 'The readme could not be generated.' }

Write-Host '[package] Building the project...'
& cmd /c (Join-Path $project 'build.bat')
if ($LASTEXITCODE -ne 0) { throw 'The build failed, so nothing was packaged.' }

Write-Host '[package] Collecting the submission files...'
Remove-Item $staging -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $staging | Out-Null

$rootFiles = @(
    'guess-market-ui.jar',
    'guess-market-engine.jar',
    'guess-market-dto.jar',
    'run.bat',
    'readme.pdf'
)

foreach ($file in $rootFiles) {
    $source = Join-Path $project "dist\$file"
    if (-not (Test-Path $source)) { throw "Missing from dist: $file" }
    Copy-Item $source $staging -Force
}

$jaxbDir = Join-Path $staging 'lib\jaxb'
New-Item -ItemType Directory -Force -Path $jaxbDir | Out-Null
$jaxbJars = @(
    'jakarta.xml.bind-api.jar',
    'jaxb-core.jar',
    'jaxb-impl.jar',
    'jakarta.activation-api.jar',
    'angus-activation.jar'
)
foreach ($file in $jaxbJars) {
    $source = Join-Path $project "dist\lib\jaxb\$file"
    if (-not (Test-Path $source)) { throw "Missing JAXB jar from dist: $file" }
    Copy-Item $source $jaxbDir -Force
}

$fxLib = Join-Path $project 'dist\lib\javafx\lib'
$fxBin = Join-Path $project 'dist\lib\javafx\bin'
if (-not (Test-Path (Join-Path $fxLib 'javafx.controls.jar'))) {
    throw 'JavaFX jars are missing from dist\lib\javafx\lib'
}
Copy-Item $fxLib (Join-Path $staging 'lib\javafx\lib') -Recurse -Force
Copy-Item $fxBin (Join-Path $staging 'lib\javafx\bin') -Recurse -Force

$strays = Get-ChildItem $staging -Recurse -File |
    Where-Object { $_.Extension -in '.java', '.class', '.xml', '.log', '.fxml' }
if ($strays) { throw "Files that do not belong in the submission: $($strays.Name -join ', ')" }

Write-Host '[package] Zipping...'
Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
Compress-Archive -Path (Join-Path $staging '*') -DestinationPath $zipPath -CompressionLevel Optimal

Remove-Item $staging -Recurse -Force -ErrorAction SilentlyContinue

$sizeMb = [math]::Round((Get-Item $zipPath).Length / 1MB, 1)
Write-Host ''
Write-Host "[package] Done: $zipPath  ($sizeMb MB)"
Write-Host '[package] Next: run scripts\grader-simulation.ps1 to check it the way a marker would.'
