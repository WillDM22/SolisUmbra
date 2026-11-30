package juego;

import juego.pantallas.EscenaCarga;
import juego.opciones.Opciones;
import juego.pantallas.EscenaMenu;
import motor.Escena;
import juego.recursos.Recursos;
import juego.ventana.VentanaJuego;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class Main {

    // Punto de entrada: abre la ventana con el menú principal.
    // Las carpetas "datos" (eventos.txt, guardado.txt y opciones.txt) y "assets" (imágenes opcionales)
    // están en la raíz del proyecto. Cuando el juego se empaqueta como .exe, el lanzador define la propiedad
    // "solis.base" con la carpeta de la aplicación, y de ahí se leen "datos" y "assets".
    //
    // Versión web (navegador, con CheerpJ): el lanzador define "solis.web=true" y "solis.base=/files". En el navegador
    // la única carpeta donde se puede escribir es /files (se conserva entre visitas), así que ahí viven guardado.txt y
    // opciones.txt; eventos.txt viaja dentro del .jar y se copia a esa carpeta al arrancar.
    public static void main(String[] args) {
        String base = System.getProperty("solis.base");
        String prefijo = (base == null || base.isEmpty()) ? "" : base + File.separator;
        if (Boolean.getBoolean("solis.web")) {
            copiarEventosDelJar(prefijo + "datos");
        }
        Recursos recursos = new Recursos(prefijo + "datos", prefijo + "assets");
        Escena inicial = new EscenaMenu(recursos);
        if (Boolean.getBoolean("solis.web")) {
            // En el navegador el juego arranca ocupando todo el cuadro de la página (se puede cambiar en Opciones)
            recursos.getOpciones().setResolucion(Opciones.PANTALLA_COMPLETA);
            // En el navegador se leen todas las imágenes antes del menú (si no, el juego se traba al usarlas por primera vez)
            inicial = new EscenaCarga(recursos, inicial);
        }
        VentanaJuego.abrir("Solis Umbra", recursos.getOpciones(), inicial);
    }

    // Copia datos/eventos.txt desde dentro del .jar a la carpeta de datos. Si no está en el .jar o no se puede copiar,
    // no pasa nada: los eventos usan su respaldo.
    private static void copiarEventosDelJar(String carpeta) {
        new File(carpeta).mkdirs();
        try (InputStream entrada = Main.class.getResourceAsStream("/datos/eventos.txt")) {
            if (entrada == null) {
                return;
            }
            try (FileOutputStream salida = new FileOutputStream(new File(carpeta, "eventos.txt"))) {
                byte[] buffer = new byte[4096];
                int leidos = entrada.read(buffer);
                while (leidos != -1) {
                    salida.write(buffer, 0, leidos);
                    leidos = entrada.read(buffer);
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudieron copiar los eventos: " + e.getMessage());
        }
    }
}
