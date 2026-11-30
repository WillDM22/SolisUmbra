package juego.pantallas;

import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.graficos.Paleta;
import juego.graficos.TextoPixel;
import juego.recursos.Recursos;
import juego.reglas.Ranking;
import juego.reglas.RegistroRanking;
import motor.Entrada;
import motor.Escena;

// Salón de la fama: las 10 mejores partidas, sacadas de un árbol binario de búsqueda (recorrido en orden descendente).
// Se abre desde el menú con la tecla R y al terminar una partida.
public class EscenaRanking extends Escena {

    // Constantes
    private static final int ANCHO = 1024;
    private static final int ALTO = 640;
    private static final int X_PANEL = 112;
    private static final int ANCHO_PANEL = 800;
    private static final int Y_PRIMERA_FILA = 190;
    private static final int ALTO_FILA = 38;

    // Atributos
    private final Recursos recursos;
    private final RegistroRanking resaltado;
    private double tiempo;

    // Constructor: "resaltado" es la partida recién terminada (se pinta en dorado); puede ser null
    public EscenaRanking(Recursos recursos, RegistroRanking resaltado) {
        this.recursos = recursos;
        this.resaltado = resaltado;
    }

    @Override
    public void actualizar(double dt) {
        tiempo += dt;
        Entrada entrada = getEntrada();
        if (tiempo > 0.2 && (entrada.fuePresionada(KeyEvent.VK_ESCAPE) || entrada.fuePresionada(KeyEvent.VK_ENTER)
                || entrada.fuePresionada(KeyEvent.VK_SPACE) || entrada.huboClick())) {
            getContexto().irA(new EscenaMenu(recursos));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.drawImage(recursos.getFondoBosque(), 0, 0, ANCHO, ALTO, null);
        g.setColor(new Color(10, 8, 14, 190));
        g.fillRect(0, 0, ANCHO, ALTO);

        TextoPixel.tituloCentrado(g, "SALÓN DE LA FAMA", ANCHO / 2.0, 92, 44, Paleta.ORO);
        TextoPixel.centrado(g, "Las mejores partidas, ordenadas con un árbol binario de búsqueda", ANCHO / 2.0, 128, 15,
                Paleta.HUESO);

        g.setColor(new Color(40, 28, 22, 220));
        g.fillRoundRect(X_PANEL, 152, ANCHO_PANEL, 424, 18, 18);
        g.setColor(Paleta.ORO_OSCURO);
        g.drawRoundRect(X_PANEL, 152, ANCHO_PANEL, 424, 18, 18);

        // Encabezado de la tabla
        TextoPixel.izquierda(g, "#", X_PANEL + 24, 180, 16, Paleta.PERGAMINO_OSCURO);
        TextoPixel.izquierda(g, "Clase", X_PANEL + 80, 180, 16, Paleta.PERGAMINO_OSCURO);
        TextoPixel.derecha(g, "Puntaje", X_PANEL + 400, 180, 16, Paleta.PERGAMINO_OSCURO);
        TextoPixel.derecha(g, "Enemigos", X_PANEL + 540, 180, 16, Paleta.PERGAMINO_OSCURO);
        TextoPixel.derecha(g, "Lugares", X_PANEL + 660, 180, 16, Paleta.PERGAMINO_OSCURO);
        TextoPixel.derecha(g, "Final", X_PANEL + 776, 180, 16, Paleta.PERGAMINO_OSCURO);

        Ranking ranking = recursos.getRanking();
        if (ranking.estaVacio()) {
            TextoPixel.centrado(g, "Todavía no hay partidas terminadas.", ANCHO / 2.0, 360, 20, Paleta.HUESO);
        } else {
            ListaEnlazada<RegistroRanking> tabla = ranking.mejores();
            for (int i = 0; i < tabla.tamanio(); i++) {
                dibujarFila(g, i + 1, tabla.obtener(i), Y_PRIMERA_FILA + ALTO_FILA * i + 24);
            }
        }
        TextoPixel.centrado(g, "ENTER o ESC para volver", ANCHO / 2.0, 608, 15, Paleta.HUESO);
    }

    private void dibujarFila(Graphics2D g, int puesto, RegistroRanking r, double y) {
        boolean esElNuevo = resaltado != null && resaltado.equals(r);
        Color color = esElNuevo ? Paleta.ORO : Paleta.HUESO;
        if (esElNuevo) {
            g.setColor(new Color(240, 200, 60, 50));
            g.fillRoundRect(X_PANEL + 10, (int) y - 26, ANCHO_PANEL - 20, 34, 10, 10);
        }
        TextoPixel.izquierda(g, String.valueOf(puesto), X_PANEL + 24, y, 20, color);
        TextoPixel.izquierda(g, r.getClase().getNombre(), X_PANEL + 80, y, 20, color);
        TextoPixel.derecha(g, String.valueOf(r.getPuntaje()), X_PANEL + 400, y, 20, color);
        TextoPixel.derecha(g, String.valueOf(r.getDerrotados()), X_PANEL + 540, y, 20, color);
        TextoPixel.derecha(g, String.valueOf(r.getLugares()), X_PANEL + 660, y, 20, color);
        TextoPixel.derecha(g, r.esVictoria() ? "Victoria" : "Derrota", X_PANEL + 776, y, 20, color);
    }
}
