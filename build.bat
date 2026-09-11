@echo off
setlocal enabledelayedexpansion

rem ---------------------------------------------------------------------------
rem  Guess Market - build script (exercise 2, JavaFX)
rem
rem  Compiles the three modules with Java 25 and packs each one into its own jar,
rem  then assembles a ready-to-run folder in dist\ with JavaFX and JAXB.
rem
rem  Run it from anywhere: every path below is resolved from the script location.
rem ---------------------------------------------------------------------------

cd /d "%~dp0"

set "PROJECT=%~dp0"
set "JDK=%PROJECT%tools\jdk\jdk-25.0.4+7"
set "JAVAC=%JDK%\bin\javac.exe"
set "JAR=%JDK%\bin\jar.exe"
set "JFXLIB=%PROJECT%lib\javafx\lib"
set "JFXBIN=%PROJECT%lib\javafx\bin"

if not exist "%JAVAC%" (
    echo [build] The bundled JDK 25 was not found at "%JDK%".
    echo [build] Falling back to javac from PATH - make sure it is version 25.
    set "JAVAC=javac"
    set "JAR=jar"
)

if not exist "%JFXLIB%\javafx.controls.jar" (
    echo [build] JavaFX was not found at "%JFXLIB%".
    exit /b 1
)

echo [build] Cleaning previous output...
if exist "%PROJECT%out" rmdir /s /q "%PROJECT%out"
if exist "%PROJECT%dist" rmdir /s /q "%PROJECT%dist"
mkdir "%PROJECT%out\dto"
mkdir "%PROJECT%out\engine"
mkdir "%PROJECT%out\ui"
mkdir "%PROJECT%dist\lib\javafx\lib"
mkdir "%PROJECT%dist\lib\javafx\bin"
mkdir "%PROJECT%dist\lib\jaxb"

set "LIBS=%PROJECT%lib\jakarta.xml.bind-api.jar;%PROJECT%lib\jaxb-core.jar;%PROJECT%lib\jaxb-impl.jar;%PROJECT%lib\jakarta.activation-api.jar;%PROJECT%lib\angus-activation.jar"

echo [build] Compiling the dto module...
dir /s /b "%PROJECT%dto\src\*.java" > "%TEMP%\gm-dto-sources.txt"
"%JAVAC%" -encoding UTF-8 -d "%PROJECT%out\dto" "@%TEMP%\gm-dto-sources.txt"
if errorlevel 1 goto :failed

echo [build] Compiling the engine module...
dir /s /b "%PROJECT%engine\src\*.java" > "%TEMP%\gm-engine-sources.txt"
"%JAVAC%" -encoding UTF-8 -cp "%LIBS%;%PROJECT%out\dto" -d "%PROJECT%out\engine" "@%TEMP%\gm-engine-sources.txt"
if errorlevel 1 goto :failed

echo [build] Compiling the ui module...
dir /s /b "%PROJECT%ui\src\guessmarket\ui\fx\*.java" > "%TEMP%\gm-ui-sources.txt"
"%JAVAC%" -encoding UTF-8 --module-path "%JFXLIB%" --add-modules javafx.controls,javafx.fxml -cp "%LIBS%;%PROJECT%out\dto;%PROJECT%out\engine" -d "%PROJECT%out\ui" "@%TEMP%\gm-ui-sources.txt"
if errorlevel 1 goto :failed
if not exist "%PROJECT%out\ui\guessmarket\ui\fx\css" mkdir "%PROJECT%out\ui\guessmarket\ui\fx\css"
if not exist "%PROJECT%out\ui\guessmarket\ui\fx\view" mkdir "%PROJECT%out\ui\guessmarket\ui\fx\view"
copy /y "%PROJECT%ui\src\guessmarket\ui\fx\*.fxml" "%PROJECT%out\ui\guessmarket\ui\fx\" >nul
copy /y "%PROJECT%ui\src\guessmarket\ui\fx\css\*.css" "%PROJECT%out\ui\guessmarket\ui\fx\css\" >nul
copy /y "%PROJECT%ui\src\guessmarket\ui\fx\view\*.fxml" "%PROJECT%out\ui\guessmarket\ui\fx\view\" >nul

echo [build] Packing the jars...
"%JAR%" --create --file "%PROJECT%dist\guess-market-dto.jar" --manifest "%PROJECT%scripts\manifest-dto.txt" -C "%PROJECT%out\dto" .
if errorlevel 1 goto :failed
"%JAR%" --create --file "%PROJECT%dist\guess-market-engine.jar" --manifest "%PROJECT%scripts\manifest-engine.txt" -C "%PROJECT%out\engine" .
if errorlevel 1 goto :failed
"%JAR%" --create --file "%PROJECT%dist\guess-market-ui.jar" --manifest "%PROJECT%scripts\manifest-ui.txt" -C "%PROJECT%out\ui" .
if errorlevel 1 goto :failed

echo [build] Assembling dist...
copy /y "%PROJECT%lib\jakarta.xml.bind-api.jar" "%PROJECT%dist\lib\jaxb\" >nul
copy /y "%PROJECT%lib\jaxb-core.jar" "%PROJECT%dist\lib\jaxb\" >nul
copy /y "%PROJECT%lib\jaxb-impl.jar" "%PROJECT%dist\lib\jaxb\" >nul
copy /y "%PROJECT%lib\jakarta.activation-api.jar" "%PROJECT%dist\lib\jaxb\" >nul
copy /y "%PROJECT%lib\angus-activation.jar" "%PROJECT%dist\lib\jaxb\" >nul
xcopy /E /I /Y /Q "%JFXLIB%\*" "%PROJECT%dist\lib\javafx\lib\" >nul
xcopy /E /I /Y /Q "%JFXBIN%\*" "%PROJECT%dist\lib\javafx\bin\" >nul
copy /y "%PROJECT%scripts\run.bat" "%PROJECT%dist\run.bat" >nul
if exist "%PROJECT%docs\readme.pdf" copy /y "%PROJECT%docs\readme.pdf" "%PROJECT%dist\readme.pdf" >nul

echo.
echo [build] Done. The runnable application is in "%PROJECT%dist".
echo [build] Start it with: dist\run.bat
exit /b 0

:failed
echo.
echo [build] BUILD FAILED - see the messages above.
exit /b 1
