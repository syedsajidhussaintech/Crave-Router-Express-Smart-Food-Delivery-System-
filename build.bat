@echo off
setlocal EnableDelayedExpansion
set "JDK8_BIN="
if exist "C:\Program Files\Java\jdk1.8.0_231\bin\javac.exe" set "JDK8_BIN=C:\Program Files\Java\jdk1.8.0_231\bin"
if "%JDK8_BIN%"=="" (
    for /d %%D in ("C:\Program Files\Java\jdk1.8*") do (
        if exist "%%D\bin\javac.exe" set "JDK8_BIN=%%D\bin"
    )
)

if not exist out mkdir out
dir /s /B src\*.java > sources.txt

if not "%JDK8_BIN%"=="" (
    echo Using JDK 8: %JDK8_BIN%
    "%JDK8_BIN%\javac.exe" -encoding UTF-8 -d out @sources.txt
    set ERR=%ERRORLEVEL%
) else (
    set "JDK_BIN="
    for /d %%D in ("C:\Program Files\Microsoft\jdk-17*") do (
        if exist "%%D\bin\javac.exe" set "JDK_BIN=%%D\bin"
    )
    if "!JDK_BIN!"=="" (
        for /d %%D in ("C:\Program Files\Java\jdk-*") do (
            if exist "%%D\bin\javac.exe" set "JDK_BIN=%%D\bin"
        )
    )
    if "!JDK_BIN!"=="" (
        echo [ERROR] No compatible JDK found.
        del sources.txt
        exit /b 1
    )

    set "M2_JFX=%USERPROFILE%\.m2\repository\org\openjfx"
    set "JFX_VER=17.0.8"
    set "JFX_MP=!M2_JFX!\javafx-base\!JFX_VER!\javafx-base-!JFX_VER!-win.jar;!M2_JFX!\javafx-graphics\!JFX_VER!\javafx-graphics-!JFX_VER!-win.jar;!M2_JFX!\javafx-controls\!JFX_VER!\javafx-controls-!JFX_VER!-win.jar;!M2_JFX!\javafx-fxml\!JFX_VER!\javafx-fxml-!JFX_VER!-win.jar"

    echo Using JDK: !JDK_BIN! with OpenJFX !JFX_VER!
    "!JDK_BIN!\javac.exe" -encoding UTF-8 --module-path "!JFX_MP!" --add-modules javafx.controls,javafx.fxml -d out @sources.txt
    set ERR=!ERRORLEVEL!
)

del sources.txt

if %ERR% NEQ 0 (
    echo [ERROR] Compilation failed.
    exit /b %ERR%
)

xcopy /E /I /Y resources out >nul
echo [OK] Build succeeded cleanly into out\
