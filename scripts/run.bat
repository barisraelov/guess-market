@echo off
setlocal

rem ---------------------------------------------------------------------------
rem  Guess Market - JavaFX Application (exercise 2)
rem
rem  Double-click this file, or run it from a command prompt. It works from any
rem  folder: jars and native libraries are resolved next to the script.
rem
rem  Requires Java 25 on the PATH. JavaFX and JAXB ship inside this folder.
rem ---------------------------------------------------------------------------

cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo  Java could not be found on this computer.
    echo  Please install Java 25 and make sure "java" is available on the PATH.
    echo.
    pause
    exit /b 1
)

for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set "RAW_VERSION=%%v"
set "RAW_VERSION=%RAW_VERSION:"=%"
for /f "delims=. tokens=1" %%m in ("%RAW_VERSION%") do set "MAJOR=%%m"

if not "%MAJOR%"=="25" (
    echo.
    echo  Warning: this application was built for Java 25, but the Java on your
    echo  PATH reports version %RAW_VERSION%. It may refuse to start.
    echo.
)

if not exist "%~dp0guess-market-ui.jar" (
    echo.
    echo  guess-market-ui.jar was not found next to run.bat.
    echo.
    pause
    exit /b 1
)

if not exist "%~dp0lib\javafx\lib\javafx.controls.jar" (
    echo.
    echo  JavaFX libraries were not found at lib\javafx\lib.
    echo  Extract the full ZIP contents, including the lib folder.
    echo.
    pause
    exit /b 1
)

set "PATH=%~dp0lib\javafx\bin;%PATH%"

java --module-path "%~dp0lib\javafx\lib" --add-modules javafx.controls,javafx.fxml -Djava.library.path="%~dp0lib\javafx\bin" -jar "%~dp0guess-market-ui.jar"
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo.
    echo  The application exited with code %EXIT_CODE%.
    pause
)

exit /b %EXIT_CODE%
