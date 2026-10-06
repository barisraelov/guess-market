@echo off
setlocal

rem ---------------------------------------------------------------------------
rem  Guess Market - Exercise 3 client
rem
rem  Works from any current directory. Jars and native libraries are resolved
rem  from the folder that contains this script (%~dp0), including paths with
rem  spaces. Requires Java 25 on the PATH. Pass an optional Base URL as the
rem  first argument.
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

set "MISSING="
if not exist "%~dp0guess-market-client.jar" set "MISSING=%MISSING% guess-market-client.jar"
if not exist "%~dp0guess-market-dto.jar" set "MISSING=%MISSING% guess-market-dto.jar"
if not exist "%~dp0lib\gson\gson-2.11.0.jar" set "MISSING=%MISSING% lib\gson\gson-2.11.0.jar"
if not exist "%~dp0lib\okhttp\okhttp-4.9.1.jar" set "MISSING=%MISSING% lib\okhttp\okhttp-4.9.1.jar"
if not exist "%~dp0lib\okhttp\okio-2.8.0.jar" set "MISSING=%MISSING% lib\okhttp\okio-2.8.0.jar"
if not exist "%~dp0lib\okhttp\kotlin-stdlib-1.4.10.jar" set "MISSING=%MISSING% lib\okhttp\kotlin-stdlib-1.4.10.jar"
if not exist "%~dp0lib\okhttp\kotlin-stdlib-common-1.4.10.jar" set "MISSING=%MISSING% lib\okhttp\kotlin-stdlib-common-1.4.10.jar"
if not exist "%~dp0lib\javafx\lib\javafx.controls.jar" set "MISSING=%MISSING% lib\javafx\lib\javafx.controls.jar"
if not exist "%~dp0lib\javafx\lib\javafx.fxml.jar" set "MISSING=%MISSING% lib\javafx\lib\javafx.fxml.jar"
if not exist "%~dp0lib\javafx\lib\javafx.graphics.jar" set "MISSING=%MISSING% lib\javafx\lib\javafx.graphics.jar"
if not exist "%~dp0lib\javafx\bin" set "MISSING=%MISSING% lib\javafx\bin"

if not "%MISSING%"=="" (
    echo.
    echo  Required client files were not found:%MISSING%
    echo  Extract the full ZIP contents, including the client\lib folder.
    echo.
    pause
    exit /b 1
)

set "PATH=%~dp0lib\javafx\bin;%PATH%"
set "CP=%~dp0guess-market-client.jar;%~dp0guess-market-dto.jar;%~dp0lib\gson\gson-2.11.0.jar;%~dp0lib\okhttp\okhttp-4.9.1.jar;%~dp0lib\okhttp\okio-2.8.0.jar;%~dp0lib\okhttp\kotlin-stdlib-1.4.10.jar;%~dp0lib\okhttp\kotlin-stdlib-common-1.4.10.jar"

java --enable-native-access=javafx.graphics --module-path "%~dp0lib\javafx\lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics -Djava.library.path="%~dp0lib\javafx\bin" -cp "%CP%" guessmarket.client.fx.GuessMarketFxMain %*
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo.
    echo  The Guess Market client exited with code %EXIT_CODE%.
    pause
)

exit /b %EXIT_CODE%
