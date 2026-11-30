@echo off
setlocal enableextensions
cd /d "%~dp0"
echo ==============================================
echo   Solis Umbra - crear la version web (itch.io)
echo ==============================================
echo.

where javac >nul 2>nul
if errorlevel 1 (
    echo No se encontro javac. Instala un JDK 17 o superior y reabri esta ventana.
    pause
    exit /b 1
)

echo [1/3] Compilando para el navegador...
if exist build\web rmdir /s /q build\web
if exist build\webclases rmdir /s /q build\webclases
if exist build\webjar rmdir /s /q build\webjar
if exist build\webui rmdir /s /q build\webui
mkdir build\web
mkdir build\webclases
mkdir build\webjar\datos
mkdir build\webui
javac --release 11 -encoding UTF-8 -d build\webclases -sourcepath src src\juego\Main.java
if errorlevel 1 (
    echo No se pudo compilar el proyecto.
    pause
    exit /b 1
)

echo [2/3] Armando el .jar (codigo + imagenes + eventos)...
copy /y datos\eventos.txt build\webjar\datos\eventos.txt >nul
rem Las maquetas de GuiaP no las usa el juego: no se incluyen para que la descarga sea mas liviana
xcopy /e /i /q /y src\ui build\webui\ui >nul
if exist build\webui\ui\GuiaP rmdir /s /q build\webui\ui\GuiaP
rem Lista de imagenes que el juego precarga al arrancar en el navegador
java web\ListarImagenes.java build\webui\ui
if errorlevel 1 (
    echo No se pudo armar la lista de imagenes.
    pause
    exit /b 1
)
jar --create --file build\web\SolisUmbra.jar --main-class juego.Main -C build\webclases . -C build\webui ui -C build\webjar datos
if errorlevel 1 (
    echo No se pudo crear el .jar
    pause
    exit /b 1
)
copy /y web\index.html build\web\index.html >nul

echo [3/3] Comprimiendo...
if exist SolisUmbra-web.zip del SolisUmbra-web.zip
jar --create --file SolisUmbra-web.zip --no-manifest -C build\web .
if errorlevel 1 (
    echo No se pudo crear el zip.
    pause
    exit /b 1
)
echo.
echo Listo: SolisUmbra-web.zip
echo Subilo a itch.io como proyecto de tipo HTML (index.html queda en la raiz del zip).
echo.
pause
