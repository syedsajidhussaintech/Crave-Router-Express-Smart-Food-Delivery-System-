@echo off
setlocal EnableDelayedExpansion
call "%~dp0build.bat"
if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%

set "JDK8_BIN="
if exist "C:\Program Files\Java\jdk1.8.0_231\bin\java.exe" set "JDK8_BIN=C:\Program Files\Java\jdk1.8.0_231\bin"
if "%JDK8_BIN%"=="" (
    for /d %%D in ("C:\Program Files\Java\jdk1.8*") do (
        if exist "%%D\bin\java.exe" set "JDK8_BIN=%%D\bin"
    )
)

echo Launching CraveRoute Express (JavaFX)...
if not "%JDK8_BIN%"=="" (
    "%JDK8_BIN%\java.exe" -cp out com.fooddelivery.ui.MainApp
) else (
    set "JDK_BIN="
    for /d %%D in ("C:\Program Files\Microsoft\jdk-17*") do (
        if exist "%%D\bin\java.exe" set "JDK_BIN=%%D\bin"
    )
    if "!JDK_BIN!"=="" (
        for /d %%D in ("C:\Program Files\Java\jdk-*") do (
            if exist "%%D\bin\java.exe" set "JDK_BIN=%%D\bin"
        )
    )
    set "M2_JFX=%USERPROFILE%\.m2\repository\org\openjfx"
    set "JFX_VER=17.0.8"
    set "JFX_MP=!M2_JFX!\javafx-base\!JFX_VER!\javafx-base-!JFX_VER!-win.jar;!M2_JFX!\javafx-graphics\!JFX_VER!\javafx-graphics-!JFX_VER!-win.jar;!M2_JFX!\javafx-controls\!JFX_VER!\javafx-controls-!JFX_VER!-win.jar;!M2_JFX!\javafx-fxml\!JFX_VER!\javafx-fxml-!JFX_VER!-win.jar"
    "!JDK_BIN!\java.exe" "-Djavafx.cachedir=%~dp0out\.jfx-cache" --module-path "!JFX_MP!" --add-modules javafx.controls,javafx.fxml -cp out com.fooddelivery.ui.MainApp
)
