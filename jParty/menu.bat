@echo off
setlocal enabledelayedexpansion

:menu
cls
title PartyOn - Main Menu
color 0B

echo.
echo JPARTY .bat
echo.
echo  Please select an option:
echo.
echo  [1] -* Build and Run
echo  [2] + Build Only
echo  [3] ! Run (from existing JAR)
echo  [4] #  Development Mode (auto-reload)
echo  [5] ~ Clean Project
echo  [6] [] Create Distribution Package
echo  [7] @  Open Browser (localhost:8080)
echo  [8] =  Show System Info
echo  [9] X  Exit
echo.

set /p choice="Enter your choice (1-9): "

if "%choice%"=="1" goto buildrun
if "%choice%"=="2" goto build
if "%choice%"=="3" goto run
if "%choice%"=="4" goto devrun
if "%choice%"=="5" goto clean
if "%choice%"=="6" goto package
if "%choice%"=="7" goto browser
if "%choice%"=="8" goto sysinfo
if "%choice%"=="9" goto end

echo.
color 0C
echo X Invalid choice! Please enter a number between 1 and 9.
timeout /t 2 >nul
goto menu

:buildrun
cls
color 0B
echo.

echo          + Building Project...
echo.
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    color 0C
    echo.
    echo X BUILD FAILED!
    pause
    goto menu
)
color 0A
echo.
echo OK Build Successful! Starting server in 2 seconds...
timeout /t 2 /nobreak >nul
cls
echo.

echo           * Server Running - Press Ctrl+C to Stop

echo.
java -jar target\jParty-0.0.1-SNAPSHOT.jar
goto menu

:build
cls
color 0B
echo.
echo
echo           + Building Project...
echo
echo.
call mvnw.cmd clean package -DskipTests
if errorlevel 1 (
    color 0C
    echo.
    echo X BUILD FAILED!
) else (
    color 0A
    echo.
    echo OK BUILD SUCCESSFUL!
    echo JAR file: target\jParty-0.0.1-SNAPSHOT.jar
)
echo.
pause
goto menu

:run
cls
color 0A
echo.
echo
echo           >> Starting Server...
echo
echo.
if not exist "target\jParty-0.0.1-SNAPSHOT.jar" (
    color 0C
    echo X ERROR: JAR file not found!
    echo.
    echo File: target\jParty-0.0.1-SNAPSHOT.jar
    echo.
    echo Please build the project first (Option 1 or 2)
    echo.
    pause
    goto menu
)
java -jar target\jParty-0.0.1-SNAPSHOT.jar
goto menu

:devrun
cls
color 0D
echo.
echo          # Development Mode
echo.
call mvnw.cmd spring-boot:run
goto menu

:clean
cls
color 0E
echo.

echo        ~ Cleaning Project...
echo.
call mvnw.cmd clean
echo.
if errorlevel 1 (
    echo X Clean failed!
) else (
    echo OK Clean complete!
)
pause
goto menu

:package
cls
color 0D
echo.

echo           [] Creating Distribution Package...

echo.

if not exist "target\jParty-0.0.1-SNAPSHOT.jar" (
    echo JAR file not found! Building first...
    echo.
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        color 0C
        echo X Build failed! Cannot create package.
        pause
        goto menu
    )
)

set "dist_folder=PartyOn-Distribution"
if exist "%dist_folder%" rmdir /s /q "%dist_folder%"
mkdir "%dist_folder%"

echo.
echo Copying files...
copy target\jParty-0.0.1-SNAPSHOT.jar "%dist_folder%\PartyOn.jar" >nul

echo Creating run script...
(
echo @echo off
echo title PartyOn - Audio Streaming Server
echo color 0A
echo cls
echo Starting server...
echo.
echo ! Make sure Stereo Mix is enabled
echo @ Open browser: http://localhost:8080
echo STOP Press Ctrl+C to stop
echo.
java -jar PartyOn.jar
pause
) > "%dist_folder%\run.bat"

echo Creating README...
(

echo          PartyOn - Audio Streaming Server

echo.
echo REQUIREMENTS:
echo - Java 17 or higher
echo - Windows OS
echo - Stereo Mix enabled
echo.
echo QUICK START:
echo 1. Run 'run.bat'
echo 2. Open browser: http://localhost:8080
echo.
echo ENABLE STEREO MIX:
echo 1. Open Sounds -> Recording
echo 2. Enable "Stereo Mix"
echo.
echo ACCESS FROM OTHER DEVICES:
echo http://YOUR-PC-IP:8080
echo IP: ipconfig
) > "%dist_folder%\README.txt"

color 0A
echo.
echo OK Distribution package created!

echo.
echo Location: %cd%\%dist_folder%
echo.
pause
goto menu

:browser
echo.
echo @ Opening browser at http://localhost:8080...
start http://localhost:8080
timeout /t 2 >nul
goto menu

:sysinfo
cls
color 0E
echo.

echo = System Information

echo Java Version:
java -version 2>&1
echo.
echo Maven:
call mvnw.cmd -version
echo.
echo Network Info:
ipconfig | findstr /i "IPv4"
echo.
echo Project Location:
echo %cd%
echo.
echo JAR Status:
if exist "target\jParty-0.0.1-SNAPSHOT.jar" (
    echo OK JAR file exists
) else (
    echo X JAR file not found
)
echo.
pause
goto menu

:end
cls
echo.
echo Thank you for using PartyOn!
timeout /t 2 >nul
exit
