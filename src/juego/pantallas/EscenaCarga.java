package juego.pantallas;

import estructuras.ListaEnlazada;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import juego.graficos.ImagenesUi;
import juego.graficos.Paleta;
import juego.graficos.Personajes;
import juego.graficos.TextoPixel;
import juego.recursos.Recursos;
import motor.Escena;

// Pantalla de carga que solo se usa en la versión web (navegador). Dentro del navegador, leer y achicar una imagen la
// PRIMERA vez que se usa tarda bastante más que en una PC, y eso hacía que el juego se trabara de golpe (por ejemplo al
// elegir un ataque). Esta pantalla lee todas las imágenes de antemano, de a una por cuadro, mostrando una barra de
// progreso, y después pasa a la escena siguiente (el menú). La lista de imágenes está en el archivo ui/lista.txt, que se
// arma al crear la versión web; si no está, se pasa directo al menú.
public class EscenaCarga extends Escena {

    // Constantes
    private static final int ANCHO = 1024;
    private static final int ALTO = 640;
    private static final String LISTA = "/ui/lista.txt";

    // Atributos
    private final Recursos recursos;
    private final Escena siguiente;
    private final ListaEnlazada<String> rutas = new ListaEnlazada<>();
    private final BufferedImage borrador = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    private int cargadas;
    private boolean listaLeida;

    // Constructor
    public EscenaCarga(Recursos recursos, Escena siguiente) {
        this.recursos = recursos;
        this.siguiente = siguiente;
    }

    @Override
    public void actualizar(double dt) {
        if (!listaLeida) {
            leerLista();
            listaLeida = true;
            return;
        }
        if (cargadas >= rutas.tamanio()) {
            getContexto().irA(siguiente);
            return;
        }
        precargar(rutas.obtener(cargadas));
        cargadas++;
    }

    // Lee ui/lista.txt (una ruta por línea) desde dentro del .jar
    private void leerLista() {
        try (InputStream entrada = EscenaCarga.class.getResourceAsStream(LISTA)) {
            if (entrada == null) {
                return;
            }
            BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, "UTF-8"));
            String linea = lector.readLine();
            while (linea != null) {
                String ruta = linea.trim();
                if (!ruta.isEmpty()) {
                    rutas.agregar(ruta);
                }
                linea = lector.readLine();
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer la lista de imágenes: " + e.getMessage());
        }
    }

    // Deja la imagen lista en el caché. Para los personajes y los fondos también se prepara la versión achicada que usa el
    // juego (se dibuja una vez sobre un lienzo de 1 x 1 píxel, que no se ve).
    private void precargar(String ruta) {
        ImagenesUi ui = recursos.getUi();
        Graphics2D g = borrador.createGraphics();
        try {
            if (ruta.startsWith("SpriteSheets/")) {
                ui.dibujarPersonaje(g, ruta, 0, 0, Personajes.ESCALA, false);
            } else if (ruta.startsWith("Fondos/") || ruta.startsWith("PantallaVictoria/Fondo")) {
                ui.dibujarEstirada(g, ruta, 0, 0, ANCHO, ALTO);
            } else {
                ui.obtener(ruta);
            }
        } finally {
            g.dispose();
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.setColor(Paleta.NEGRO);
        g.fillRect(0, 0, ANCHO, ALTO);
        TextoPixel.centrado(g, "SOLIS UMBRA", ANCHO / 2.0, 250, 44, Paleta.ORO);
        TextoPixel.centrado(g, "Preparando la mazmorra...", ANCHO / 2.0, 330, 18, Paleta.HUESO);

        int total = Math.max(1, rutas.tamanio());
        double avance = Math.min(1.0, (double) cargadas / total);
        int x = 312;
        int y = 360;
        int ancho = 400;
        g.setColor(Paleta.HUESO);
        g.drawRect(x, y, ancho, 18);
        g.setColor(Paleta.ORO);
        g.fillRect(x + 2, y + 2, (int) Math.round((ancho - 3) * avance), 15);
        TextoPixel.centrado(g, (int) Math.round(avance * 100) + " %", ANCHO / 2.0, 410, 15, Paleta.HUESO);
        TextoPixel.centrado(g, "Solo se hace una vez por visita", ANCHO / 2.0, 450, 13, Paleta.HUESO);
    }
}
