package juego.pantallas;

import estructuras.ListaEnlazada;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.entidades.Enemigo;
import juego.entidades.FabricaEnemigos;
import juego.graficos.Paleta;
import juego.graficos.Personajes;
import juego.graficos.TextoPixel;
import juego.recursos.Recursos;
import juego.reglas.Bestiario;
import motor.Entrada;
import motor.Escena;

// Bestiario: se escribe el comienzo del nombre de un enemigo y la lista se filtra al instante (autocompletado con
// un trie). Con ↑ ↓ se elige uno y a la derecha se ve su dibujo y sus datos. Se abre desde el menú con la tecla B.
public class EscenaBestiario extends Escena {

    // Constantes
    private static final int ANCHO = 1024;
    private static final int ALTO = 640;
    private static final int MAX_TEXTO = 14;

    // Atributos
    private final Recursos recursos;
    private final Bestiario bestiario = new Bestiario(FabricaEnemigos.crearTodos());
    private String texto = "";
    private ListaEnlazada<Enemigo> coincidencias;
    private int seleccion;
    private double tiempo;

    // Constructor
    public EscenaBestiario(Recursos recursos) {
        this.recursos = recursos;
        this.coincidencias = bestiario.buscar("");
    }

    @Override
    public void actualizar(double dt) {
        tiempo += dt;
        Entrada entrada = getEntrada();
        if (entrada.fuePresionada(KeyEvent.VK_ESCAPE)) {
            getContexto().irA(new EscenaMenu(recursos));
            return;
        }
        boolean cambio = false;
        for (int letra = KeyEvent.VK_A; letra <= KeyEvent.VK_Z; letra++) {
            if (entrada.fuePresionada(letra) && texto.length() < MAX_TEXTO) {
                texto = texto + (char) ('a' + (letra - KeyEvent.VK_A));
                cambio = true;
            }
        }
        if (entrada.fuePresionada(KeyEvent.VK_BACK_SPACE) && !texto.isEmpty()) {
            texto = texto.substring(0, texto.length() - 1);
            cambio = true;
        }
        if (cambio) {
            coincidencias = bestiario.buscar(texto);
            seleccion = 0;
        }
        if (entrada.fuePresionada(KeyEvent.VK_DOWN) && seleccion < coincidencias.tamanio() - 1) {
            seleccion++;
        }
        if (entrada.fuePresionada(KeyEvent.VK_UP) && seleccion > 0) {
            seleccion--;
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.drawImage(recursos.getFondoBosque(), 0, 0, ANCHO, ALTO, null);
        g.setColor(new Color(10, 8, 14, 190));
        g.fillRect(0, 0, ANCHO, ALTO);
        TextoPixel.tituloCentrado(g, "BESTIARIO", ANCHO / 2.0, 80, 44, Paleta.ORO);

        // Cuadro de búsqueda
        g.setColor(new Color(40, 28, 22, 220));
        g.fillRoundRect(80, 110, 400, 56, 14, 14);
        g.setColor(Paleta.ORO_OSCURO);
        g.drawRoundRect(80, 110, 400, 56, 14, 14);
        String cursor = ((int) (tiempo * 2)) % 2 == 0 ? "_" : " ";
        TextoPixel.izquierda(g, "Buscar: " + texto + cursor, 100, 146, 22, Paleta.HUESO);

        // Lista de coincidencias
        g.setColor(new Color(40, 28, 22, 220));
        g.fillRoundRect(80, 180, 400, 380, 14, 14);
        g.setColor(Paleta.ORO_OSCURO);
        g.drawRoundRect(80, 180, 400, 380, 14, 14);
        if (coincidencias.estaVacia()) {
            TextoPixel.centrado(g, "Ningún enemigo empieza así.", 280, 370, 18, Paleta.HUESO);
        }
        for (int i = 0; i < coincidencias.tamanio(); i++) {
            boolean elegido = i == seleccion;
            if (elegido) {
                g.setColor(new Color(240, 200, 60, 60));
                g.fillRoundRect(92, 196 + i * 42, 376, 38, 10, 10);
            }
            TextoPixel.izquierda(g, (elegido ? "> " : "  ") + coincidencias.obtener(i).getNombre(), 108,
                    224 + i * 42, 22, elegido ? Paleta.ORO : Paleta.HUESO);
        }
        TextoPixel.izquierda(g, coincidencias.tamanio() + " de " + bestiario.tamanio(), 100, 580, 15, Paleta.PERGAMINO_OSCURO);

        // Ficha del enemigo elegido
        g.setColor(new Color(40, 28, 22, 220));
        g.fillRoundRect(510, 110, 434, 450, 14, 14);
        g.setColor(Paleta.ORO_OSCURO);
        g.drawRoundRect(510, 110, 434, 450, 14, 14);
        if (!coincidencias.estaVacia()) {
            Enemigo e = coincidencias.obtener(seleccion);
            TextoPixel.centrado(g, e.getNombre(), 727, 150, 26, Paleta.ORO);
            double pies = Personajes.alturaDePies(e.getSprite());
            Personajes.dibujar(recursos.getUi(), g, e.getSprite(), Personajes.NORMAL, 727, Math.min(pies, 400));
            TextoPixel.izquierda(g, "Vida: " + e.getVidaMaxima(), 540, 470, 20, Paleta.HUESO);
            TextoPixel.izquierda(g, "Daño: " + e.getDanio(), 540, 502, 20, Paleta.HUESO);
            TextoPixel.izquierda(g, "Oro: " + e.getRecompensaOro(), 760, 470, 20, Paleta.HUESO);
            TextoPixel.izquierda(g, "Ataques por ronda: " + e.getTurnosPorRonda(), 540, 534, 20, Paleta.HUESO);
        }
        TextoPixel.centrado(g, "Escribí para buscar   ↑ ↓ elegir   ESC volver", ANCHO / 2.0, 616, 15, Paleta.HUESO);
    }
}
