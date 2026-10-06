param(
  [switch]$SkipTests
)

$ErrorActionPreference = 'Stop'
# Builds the EX3 production artifacts. Local development tests are also run
# when tests\src exists, unless -SkipTests is supplied.
# Only this script's TEMP tree and dist\ex3 are replaced.

$work = Split-Path -Parent $PSScriptRoot
$javaHome = Join-Path $work 'tools\jdk\jdk-25.0.4+7'
$tomcatHome = Join-Path $work 'tools\apache-tomcat-10.1.26'
$javac = Join-Path $javaHome 'bin\javac.exe'
$java = Join-Path $javaHome 'bin\java.exe'
$jar = Join-Path $javaHome 'bin\jar.exe'
$servletApi = Join-Path $tomcatHome 'lib\servlet-api.jar'

function Get-ShortPath([string]$Path) {
  $fso = New-Object -ComObject Scripting.FileSystemObject
  if (Test-Path -LiteralPath $Path -PathType Container) {
    return $fso.GetFolder($Path).ShortPath
  }
  return $fso.GetFile($Path).ShortPath
}

if (-not (Test-Path -LiteralPath $javac)) { throw "JDK not found: $javaHome" }
if (-not (Test-Path -LiteralPath $servletApi)) { throw "servlet-api.jar not found: $servletApi" }

$base = Join-Path $env:TEMP 'gm-ex3-build'
$outDto = Join-Path $base 'out-dto'
$outEng = Join-Path $base 'out-engine'
$outSrv = Join-Path $base 'out-server'
$outClient = Join-Path $base 'out-client'
$outTests = Join-Path $base 'out-tests'
$srcDto = Join-Path $base 'src-dto'
$srcEng = Join-Path $base 'src-engine'
$srcSrv = Join-Path $base 'src-server'
$srcClient = Join-Path $base 'src-client'
$srcTests = Join-Path $base 'src-tests'
$jars = Join-Path $base 'jars'
$warRoot = Join-Path $base 'war-root'
$distEx3 = Join-Path $work 'dist\ex3'

Remove-Item -LiteralPath $base -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $outDto, $outEng, $outSrv, $outClient, $outTests, $srcDto, $srcEng, $srcSrv, $srcClient, $srcTests, $jars, $warRoot | Out-Null
if (Test-Path -LiteralPath $distEx3) {
  Remove-Item -LiteralPath $distEx3 -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $distEx3 | Out-Null

function Copy-Tree($from, $to) {
  New-Item -ItemType Directory -Force -Path $to | Out-Null
  Copy-Item -LiteralPath $from -Destination $to -Recurse -Force
}

Copy-Tree (Join-Path $work 'dto\src') (Join-Path $srcDto 'src')
Copy-Tree (Join-Path $work 'engine\src') (Join-Path $srcEng 'src')
Copy-Tree (Join-Path $work 'server\src') (Join-Path $srcSrv 'src')
Copy-Tree (Join-Path $work 'client\src') (Join-Path $srcClient 'src')
$testsAvailable = Test-Path -LiteralPath (Join-Path $work 'tests\src')
$runTests = $testsAvailable -and -not $SkipTests
if ($runTests) {
  Copy-Tree (Join-Path $work 'tests\src') (Join-Path $srcTests 'src')
}

foreach ($j in @('jakarta.xml.bind-api.jar','jaxb-core.jar','jaxb-impl.jar','jakarta.activation-api.jar','angus-activation.jar')) {
  Copy-Item -LiteralPath (Join-Path $work "lib\$j") -Destination (Join-Path $jars $j) -Force
}
Copy-Item -LiteralPath (Join-Path $work 'lib\gson\gson-2.11.0.jar') -Destination (Join-Path $jars 'gson-2.11.0.jar') -Force
Copy-Item -LiteralPath $servletApi -Destination (Join-Path $jars 'servlet-api.jar') -Force
foreach ($j in @('okhttp-4.9.1.jar','okio-2.8.0.jar','kotlin-stdlib-1.4.10.jar','kotlin-stdlib-common-1.4.10.jar')) {
  Copy-Item -LiteralPath (Join-Path $work "lib\okhttp\$j") -Destination (Join-Path $jars $j) -Force
}

$jaxbApi = Join-Path $jars 'jakarta.xml.bind-api.jar'
$jaxbCore = Join-Path $jars 'jaxb-core.jar'
$jaxbImpl = Join-Path $jars 'jaxb-impl.jar'
$activationApi = Join-Path $jars 'jakarta.activation-api.jar'
$angus = Join-Path $jars 'angus-activation.jar'
$gsonJar = Join-Path $jars 'gson-2.11.0.jar'
$servletJar = Join-Path $jars 'servlet-api.jar'
$okhttpJar = Join-Path $jars 'okhttp-4.9.1.jar'
$okioJar = Join-Path $jars 'okio-2.8.0.jar'
$kotlinJar = Join-Path $jars 'kotlin-stdlib-1.4.10.jar'
$kotlinCommonJar = Join-Path $jars 'kotlin-stdlib-common-1.4.10.jar'
$jaxbCp = $jaxbApi + ';' + $jaxbCore + ';' + $jaxbImpl + ';' + $activationApi + ';' + $angus

$dtoSources = @(Get-ChildItem -LiteralPath (Join-Path $srcDto 'src') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
Write-Host ('DTO_SOURCES=' + $dtoSources.Count)
Write-Host 'CP_DTO=(none)'
& $javac -encoding UTF-8 -d $outDto @dtoSources
if ($LASTEXITCODE -ne 0) { throw 'dto compile failed' }

$engSources = @(Get-ChildItem -LiteralPath (Join-Path $srcEng 'src') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$engineCp = $outDto + ';' + $jaxbCp
Write-Host ('ENGINE_SOURCES=' + $engSources.Count)
Write-Host ('CP_ENGINE=' + $engineCp)
& $javac -encoding UTF-8 -cp $engineCp -d $outEng @engSources
if ($LASTEXITCODE -ne 0) { throw 'engine compile failed' }

$xsdSrc = Get-ChildItem -LiteralPath (Join-Path $srcEng 'src') -Recurse -Filter 'GM-EX3-Schema.xsd' | Select-Object -First 1
$xsdDest = Join-Path $outEng 'guessmarket\engine\importing'
New-Item -ItemType Directory -Force -Path $xsdDest | Out-Null
Copy-Item -LiteralPath $xsdSrc.FullName -Destination (Join-Path $xsdDest 'GM-EX3-Schema.xsd') -Force

$srvSources = @(Get-ChildItem -LiteralPath (Join-Path $srcSrv 'src') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$serverCp = $outDto + ';' + $outEng + ';' + $gsonJar + ';' + $servletJar + ';' + $jaxbCp
Write-Host ('SERVER_SOURCES=' + $srvSources.Count)
Write-Host ('CP_SERVER=' + $serverCp)
& $javac -encoding UTF-8 -cp $serverCp -d $outSrv @srvSources
if ($LASTEXITCODE -ne 0) { throw 'server compile failed' }

$jfxHome = Join-Path $work 'lib\javafx'
$jfxLibSrc = Join-Path $jfxHome 'lib'
$jfxBinSrc = Join-Path $jfxHome 'bin'
if (-not (Test-Path -LiteralPath (Join-Path $jfxLibSrc 'javafx.controls.jar'))) {
  throw "JavaFX not found: $jfxLibSrc"
}
$jfxLib = Join-Path $base 'javafx-lib'
$jfxBin = Join-Path $base 'javafx-bin'
New-Item -ItemType Directory -Force -Path $jfxLib, $jfxBin | Out-Null
Get-ChildItem -LiteralPath $jfxLibSrc -Force | ForEach-Object {
  Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $jfxLib $_.Name) -Force
}
if (Test-Path -LiteralPath $jfxBinSrc) {
  Get-ChildItem -LiteralPath $jfxBinSrc -Force | ForEach-Object {
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $jfxBin $_.Name) -Force
  }
}
$jfxModules = 'javafx.controls,javafx.fxml,javafx.graphics,javafx.swing'

$cliSources = @(Get-ChildItem -LiteralPath (Join-Path $srcClient 'src') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$clientCp = $outDto + ';' + $gsonJar + ';' + $okhttpJar + ';' + $okioJar + ';' + $kotlinJar + ';' + $kotlinCommonJar
Write-Host ('CLIENT_SOURCES=' + $cliSources.Count)
Write-Host ('CP_CLIENT=' + $clientCp)
Write-Host ('JAVAFX_MODULE_PATH=' + $jfxLib)
Write-Host ('JAVAFX_MODULES=' + $jfxModules)
& $javac -encoding UTF-8 --module-path $jfxLib --add-modules $jfxModules -cp $clientCp -d $outClient @cliSources
if ($LASTEXITCODE -ne 0) { throw 'client compile failed' }

$fxFrom = Join-Path $work 'client\src\guessmarket\client'
$fxTo = Join-Path $outClient 'guessmarket\client'
Get-ChildItem -LiteralPath $fxFrom -Recurse -File | Where-Object {
  $_.Extension -eq '.fxml' -or $_.Extension -eq '.css'
} | ForEach-Object {
  $rel = $_.FullName.Substring($fxFrom.Length).TrimStart('\')
  $dest = Join-Path $fxTo $rel
  New-Item -ItemType Directory -Force -Path (Split-Path $dest) | Out-Null
  Copy-Item -LiteralPath $_.FullName -Destination $dest -Force
}

Write-Host 'Packing jars...'
& $jar --create --file (Join-Path $distEx3 'guess-market-dto.jar') -C $outDto .
if ($LASTEXITCODE -ne 0) { throw 'dto jar failed' }
& $jar --create --file (Join-Path $distEx3 'guess-market-engine.jar') -C $outEng .
if ($LASTEXITCODE -ne 0) { throw 'engine jar failed' }
& $jar --create --file (Join-Path $distEx3 'guess-market-client.jar') -C $outClient .
if ($LASTEXITCODE -ne 0) { throw 'client jar failed' }

$webInf = Join-Path $warRoot 'WEB-INF'
New-Item -ItemType Directory -Force -Path (Join-Path $webInf 'classes'), (Join-Path $webInf 'lib') | Out-Null
Copy-Item -Path (Join-Path $outSrv '*') -Destination (Join-Path $webInf 'classes') -Recurse -Force
Copy-Item -LiteralPath (Join-Path $work 'server\web\WEB-INF\web.xml') -Destination (Join-Path $webInf 'web.xml') -Force
Copy-Item -LiteralPath (Join-Path $distEx3 'guess-market-dto.jar') -Destination (Join-Path $webInf 'lib\guess-market-dto.jar') -Force
Copy-Item -LiteralPath (Join-Path $distEx3 'guess-market-engine.jar') -Destination (Join-Path $webInf 'lib\guess-market-engine.jar') -Force
Copy-Item -LiteralPath $gsonJar -Destination (Join-Path $webInf 'lib\gson-2.11.0.jar') -Force
foreach ($j in @('jakarta.xml.bind-api.jar','jaxb-core.jar','jaxb-impl.jar','jakarta.activation-api.jar','angus-activation.jar')) {
  Copy-Item -LiteralPath (Join-Path $jars $j) -Destination (Join-Path $webInf "lib\$j") -Force
}

$warFile = Join-Path $distEx3 'guess-market.war'
& $jar --create --file $warFile -C $warRoot .
if ($LASTEXITCODE -ne 0) { throw 'war pack failed' }
Write-Host ("WAR=" + $warFile)

if (-not $runTests) {
  if ($SkipTests) {
    Write-Host 'TESTS_SKIPPED=explicit'
  } else {
    Write-Host 'TESTS_SKIPPED=tests/src is not present in this checkout'
  }
  exit 0
}

$testSources = @(Get-ChildItem -LiteralPath (Join-Path $srcTests 'src') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$testCp = $outDto + ';' + $outEng + ';' + $outSrv + ';' + $outClient + ';' + $gsonJar + ';' + $servletJar + ';' + $jaxbCp + ';' + $okhttpJar + ';' + $okioJar + ';' + $kotlinJar + ';' + $kotlinCommonJar
Write-Host ('TEST_SOURCES=' + $testSources.Count)
Write-Host ('CP_TESTS=' + $testCp)
& $javac -encoding UTF-8 --module-path $jfxLib --add-modules $jfxModules -cp $testCp -d $outTests @testSources
if ($LASTEXITCODE -ne 0) { throw 'tests compile failed' }

$runEngineCp = $outTests + ';' + $testCp
$env:PATH = $jfxBin + ';' + $env:PATH
$fxArgs = @(
  '--module-path', $jfxLib,
  '--add-modules', $jfxModules,
  '-Dprism.order=sw'
)
Write-Host '--- engine tests ---'
& $java @fxArgs -cp $runEngineCp guessmarket.tests.TestMain $work
if ($LASTEXITCODE -ne 0) { throw 'engine tests failed' }

$env:JAVA_HOME = Get-ShortPath $javaHome
$env:JRE_HOME = $env:JAVA_HOME
$env:CATALINA_HOME = Get-ShortPath $tomcatHome
Write-Host ("JAVA_HOME=" + $env:JAVA_HOME)
Write-Host ("CATALINA_HOME=" + $env:CATALINA_HOME)

Write-Host '--- HTTP tests ---'
& $java @fxArgs -cp $runEngineCp guessmarket.tests.http.HttpTestMain $work $warFile
$httpExit = $LASTEXITCODE
Write-Host ('HTTP_EXIT=' + $httpExit)
exit $httpExit
