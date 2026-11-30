#!/bin/sh
# Arma la version web (para itch.io): build/web/ con index.html + SolisUmbra.jar, y SolisUmbra-web.zip
cd "$(dirname "$0")" || exit 1
rm -rf build/web build/webclases build/webjar build/webui
mkdir -p build/web build/webclases build/webjar/datos build/webui
javac --release 11 -encoding UTF-8 -d build/webclases -sourcepath src src/juego/Main.java || exit 1
cp datos/eventos.txt build/webjar/datos/eventos.txt
# Las maquetas de GuiaP no las usa el juego: no se incluyen para que la descarga sea mas liviana
cp -r src/ui build/webui/ui
rm -rf build/webui/ui/GuiaP
# Lista de imagenes que el juego precarga al arrancar en el navegador
java web/ListarImagenes.java build/webui/ui || exit 1
jar --create --file build/web/SolisUmbra.jar --main-class juego.Main -C build/webclases . -C build/webui ui -C build/webjar datos || exit 1
cp web/index.html build/web/index.html
rm -f SolisUmbra-web.zip
jar --create --file SolisUmbra-web.zip --no-manifest -C build/web . || exit 1
echo "Listo: SolisUmbra-web.zip (index.html queda en la raiz del zip)"
