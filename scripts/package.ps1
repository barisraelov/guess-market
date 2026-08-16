# Builds the submission zip on the desktop.
#
# Runs a fresh build, regenerates the readme, gathers exactly the files that belong in
# the submission and nothing else, and zips the lot.
#
# Usage:  powershell -ExecutionPolicy Bypass -File scripts\package.ps1

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$submissionName = 'GuessMarket_316199579_213763873'
$desktop = [Environment]::GetFolderPath('Desktop')
$staging = Join-Path $env:TEMP $submissionName
$zipPath = Join-Path $desktop ($submissionName + '.zip')

Write-Host '[package] Building the project...'
& cmd /c (Join-Path $project 'build.bat')
if ($LASTEXITCODE -ne 0) { throw 'The build failed, so nothing was packaged.' }

Write-Host '[package] Regenerating the readme...'
& powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $project 'scripts\build-readme.ps1')
if ($LASTEXITCODE -ne 0) { throw 'The readme could not be generated.' }

Write-Host '[package] Collecting the submission files...'
Remove-Item $staging -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $staging | Out-Null

$required = @(
    'guess-market-ui.jar',
    'guess-market-engine.jar',
    'guess-market-dto.jar',
    'jakarta.xml.bind-api.jar',
    'jaxb-core.jar',
    'jaxb-impl.jar',
    'jakarta.activation-api.jar',
    'angus-activation.jar',
    'run.bat'
)

foreach ($file in $required) {
    $source = Join-Path $project "dist\$file"
    if (-not (Test-Path $source)) { throw "Missing from dist: $file" }
    Copy-Item $source $staging -Force
}
# readme.pdf is added after the GitHub link is filled in docs\readme-content.txt.
# Uncomment the line below and re-run this script once the link is ready.
# Copy-Item (Join-Path $project 'docs\readme.pdf') $staging -Force

# A last look before sealing it: nothing that is not meant to ship may be in there.
$strays = Get-ChildItem $staging -Recurse |
Where-Object { $_.Extension -in '.java', '.class', '.xml', '.log' }
if ($strays) { throw "Files that do not belong in the submission: $($strays.Name -join ', ')" }

Write-Host '[package] Zipping...'
Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
Compress-Archive -Path $staging -DestinationPath $zipPath -CompressionLevel Optimal

Remove-Item $staging -Recurse -Force -ErrorAction SilentlyContinue

$sizeKb = [math]::Round((Get-Item $zipPath).Length / 1KB, 1)
Write-Host ''
Write-Host "[package] Done: $zipPath  ($sizeKb KB)"
Write-Host '[package] Next: run scripts\grader-simulation.ps1 to check it the way a marker would.'
