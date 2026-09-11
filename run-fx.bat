@echo off
setlocal
cd /d "%~dp0"

set "JDK=%cd%\tools\jdk\jdk-25.0.4+7"
set "JAVAC=%JDK%\bin\javac.exe"
set "JAVA=%JDK%\bin\java.exe"
set "JFXLIB=%cd%\lib\javafx\lib"
set "JFXBIN=%cd%\lib\javafx\bin"
set "LIBS=%cd%\lib\jakarta.xml.bind-api.jar;%cd%\lib\jaxb-core.jar;%cd%\lib\jaxb-impl.jar;%cd%\lib\jakarta.activation-api.jar;%cd%\lib\angus-activation.jar"

if not exist "%JAVAC%" (
  echo JDK 25 was not found at "%JDK%"
  exit /b 1
)

if not exist "%JFXLIB%\javafx.controls.jar" (
  echo JavaFX SDK was not found at "%JFXLIB%"
  exit /b 1
)

echo [fx] Compiling dto...
if not exist "%cd%\out\dto" mkdir "%cd%\out\dto"
dir /s /b "%cd%\dto\src\*.java" > "%TEMP%\gm-dto-sources.txt"
"%JAVAC%" -encoding UTF-8 -d "%cd%\out\dto" "@%TEMP%\gm-dto-sources.txt"
if errorlevel 1 exit /b 1

echo [fx] Compiling engine...
if not exist "%cd%\out\engine" mkdir "%cd%\out\engine"
dir /s /b "%cd%\engine\src\*.java" > "%TEMP%\gm-engine-sources.txt"
"%JAVAC%" -encoding UTF-8 -cp "%LIBS%;%cd%\out\dto" -d "%cd%\out\engine" "@%TEMP%\gm-engine-sources.txt"
if errorlevel 1 exit /b 1

echo [fx] Compiling ui...
if exist "%cd%\out\ui" rmdir /s /q "%cd%\out\ui"
mkdir "%cd%\out\ui"
dir /s /b "%cd%\ui\src\guessmarket\ui\fx\*.java" > "%TEMP%\gm-ui-sources.txt"
"%JAVAC%" -encoding UTF-8 --module-path "%JFXLIB%" --add-modules javafx.controls,javafx.fxml -cp "%LIBS%;%cd%\out\dto;%cd%\out\engine" -d "%cd%\out\ui" "@%TEMP%\gm-ui-sources.txt"
if errorlevel 1 exit /b 1

echo [fx] Copying FXML and CSS...
if not exist "%cd%\out\ui\guessmarket\ui\fx\css" mkdir "%cd%\out\ui\guessmarket\ui\fx\css"
if not exist "%cd%\out\ui\guessmarket\ui\fx\view" mkdir "%cd%\out\ui\guessmarket\ui\fx\view"
copy /y "%cd%\ui\src\guessmarket\ui\fx\*.fxml" "%cd%\out\ui\guessmarket\ui\fx\" >nul
copy /y "%cd%\ui\src\guessmarket\ui\fx\css\*.css" "%cd%\out\ui\guessmarket\ui\fx\css\" >nul
copy /y "%cd%\ui\src\guessmarket\ui\fx\view\*.fxml" "%cd%\out\ui\guessmarket\ui\fx\view\" >nul

if /i "%~1"=="compile-only" (
  echo [fx] Compile only.
  exit /b 0
)

echo [fx] Starting Guess Market...
set "PATH=%JFXBIN%;%PATH%"
"%JAVA%" --module-path "%JFXLIB%" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -Djava.library.path="%JFXBIN%" -cp "%LIBS%;%cd%\out\dto;%cd%\out\engine;%cd%\out\ui" guessmarket.ui.fx.GuessMarketFxMain
exit /b %ERRORLEVEL%