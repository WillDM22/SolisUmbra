package juego.pantallas;

import estructuras.Arbol;
import estructuras.ListaEnlazada;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import juego.entidades.ArbolHabilidades;
import juego.entidades.CatalogoHabilidades;
import juego.entidades.Habilidad;
import juego.entidades.Jugador;
import juego.graficos.Paleta;
import juego.graficos.TextoPixel;
import juego.recursos.Recursos;
import juego.reglas.Partida;
import motor.Entrada;
import motor.Escena;

// Árbol de habilidades del héroe, dibujado a partir del ÁRBOL general (estructuras.Arbol): la raíz a la izquierda y
// cada nivel una columna más a la derecha. En dorado lo que ya sabe, con borde verde lo que puede aprender en el
// próximo cofre, y en gris lo que todavía está bloqueado. Se abre desde el mapa con la tecla T.
public class EscenaArbolHabilidades extends Escena {

    // Constantes
    private static final int ANCHO = 1024;
    private static final int ALTO = 640;
    private static final int X_RAIZ = 130;
    private static final int SEPARACION_X = 280;
    private static final int Y_PRIMERA_HOJA = 210;
    private static final int SEPARACION_Y = 110;
    private static final int ANCHO_CAJA = 200;
    private static final int ALTO_CAJA = 64;

    // Atributos
    private final Recursos recursos;
    private final Partida partida;
    private final Arbol<String> raiz;
    private final ListaEnlazada<String> orden;
    private int seleccion;
    private double tiempo;

    // Constructor
    public EscenaArbolHabilidades(Recursos recursos, Partida partida) {
        this.recursos = recursos;
        this.partida = partida;
        this.raiz = partida.getJugador().getArbolHabilidades();
        this.orden = raiz.porNiveles();
    }

    @Override
    public void actualizar(double dt) {
        tiempo += dt;
        Entrada entrada = getEntrada();
        if (entrada.fuePresionada(KeyEvent.VK_ESCAPE) || entrada.fuePresionada(KeyEvent.VK_T)
                || entrada.fuePresionada(KeyEvent.VK_ENTER)) {
            getContexto().irA(new EscenaMapa(recursos, partida, true));
            return;
        }
        if (entrada.fuePresionada(KeyEvent.VK_RIGHT) || entrada.fuePresionada(KeyEvent.VK_DOWN)
                || entrada.fuePresionada(KeyEvent.VK_D) || entrada.fuePresionada(KeyEvent.VK_S)) {
            seleccion = (seleccion + 1) % orden.tamanio();
        }
        if (entrada.fuePresionada(KeyEvent.VK_LEFT) || entrada.fuePresionada(KeyEvent.VK_UP)
                || entrada.fuePresionada(KeyEvent.VK_A) || entrada.fuePresionada(KeyEvent.VK_W)) {
            seleccion = (seleccion + orden.tamanio() - 1) % orden.tamanio();
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        g.drawImage(recursos.getFondoBosque(), 0, 0, ANCHO, ALTO, null);
        g.setColor(new Color(10, 8, 14, 190));
        g.fillRect(0, 0, ANCHO, ALTO);
        Jugador jugador = partida.getJugador();
        TextoPixel.tituloCentrado(g, "ÁRBOL DE HABILIDADES", ANCHO / 2.0, 82, 40, Paleta.ORO);
        TextoPixel.centrado(g, jugador.getClase().getNombre(), ANCHO / 2.0, 116, 20, Paleta.HUESO);

        // Primero las líneas (así quedan detrás de las cajas) y después las cajas
        dibujarLineas(g, raiz);
        ListaEnlazada<String> disponibles = jugador.habilidadesDisponibles();
        for (int i = 0; i < orden.tamanio(); i++) {
            Arbol<String> nodo = raiz.buscar(orden.obtener(i));
            dibujarCaja(g, nodo, jugador, disponibles, i == seleccion);
        }
        dibujarDetalle(g, jugador, disponibles);
        TextoPixel.centrado(g, "← → elegir   T o ESC volver", ANCHO / 2.0, 616, 15, Paleta.HUESO);
    }

    // Posición de cada nodo: la columna depende del nivel; las hojas se reparten en filas de arriba hacia abajo y
    // cada padre queda en el medio de sus hijos
    private double centroX(Arbol<String> nodo) {
        return X_RAIZ + nodo.nivel() * SEPARACION_X + ANCHO_CAJA / 2.0;
    }

    private double centroY(Arbol<String> nodo) {
        if (nodo.esHoja()) {
            return Y_PRIMERA_HOJA + SEPARACION_Y * hojasAntesDe(nodo);
        }
        double suma = 0;
        for (int i = 0; i < nodo.cantidadHijos(); i++) {
            suma = suma + centroY(nodo.getHijo(i));
        }
        return suma / nodo.cantidadHijos();
    }

    // Cuántas hojas aparecen antes en el recorrido en preorden (el índice de fila de esta hoja)
    private int hojasAntesDe(Arbol<String> hoja) {
        ListaEnlazada<String> recorrido = raiz.preorden();
        int cuenta = 0;
        for (int i = 0; i < recorrido.tamanio(); i++) {
            String codigo = recorrido.obtener(i);
            if (codigo.equals(hoja.getDato())) {
                return cuenta;
            }
            if (raiz.buscar(codigo).esHoja()) {
                cuenta++;
            }
        }
        return cuenta;
    }

    private void dibujarLineas(Graphics2D g, Arbol<String> nodo) {
        g.setColor(Paleta.ORO_OSCURO);
        g.setStroke(new BasicStroke(3));
        for (int i = 0; i < nodo.cantidadHijos(); i++) {
            Arbol<String> hijo = nodo.getHijo(i);
            g.drawLine((int) centroX(nodo) + ANCHO_CAJA / 2, (int) centroY(nodo),
                    (int) centroX(hijo) - ANCHO_CAJA / 2, (int) centroY(hijo));
            dibujarLineas(g, hijo);
        }
        g.setStroke(new BasicStroke(1));
    }

    private void dibujarCaja(Graphics2D g, Arbol<String> nodo, Jugador jugador, ListaEnlazada<String> disponibles,
                             boolean elegido) {
        String codigo = nodo.getDato();
        boolean conocida = jugador.conoceHabilidad(codigo);
        boolean disponible = estaEn(disponibles, codigo);
        int x = (int) centroX(nodo) - ANCHO_CAJA / 2;
        int y = (int) centroY(nodo) - ALTO_CAJA / 2;

        Color relleno = conocida ? new Color(120, 90, 20, 235) : new Color(40, 34, 44, 235);
        Color borde = conocida ? Paleta.ORO : disponible ? Paleta.BOSQUE_CLARO : Paleta.PIEDRA_OSCURA;
        Color texto = conocida ? Paleta.ORO : disponible ? Paleta.HUESO : Paleta.PIEDRA;
        g.setColor(relleno);
        g.fillRoundRect(x, y, ANCHO_CAJA, ALTO_CAJA, 14, 14);
        g.setColor(borde);
        g.setStroke(new BasicStroke(elegido ? 4 : 2));
        g.drawRoundRect(x, y, ANCHO_CAJA, ALTO_CAJA, 14, 14);
        g.setStroke(new BasicStroke(1));
        String nombre = CatalogoHabilidades.crear(codigo).getNombre();
        TextoPixel.centrado(g, nombre, x + ANCHO_CAJA / 2.0, y + 28, 18, texto);
        String estado = conocida ? "Aprendida" : disponible ? "Disponible" : "Bloqueada";
        TextoPixel.centrado(g, estado, x + ANCHO_CAJA / 2.0, y + 52, 14, texto);
        if (elegido && ((int) (tiempo * 3)) % 2 == 0) {
            g.setColor(Paleta.ORO);
            g.drawRoundRect(x - 5, y - 5, ANCHO_CAJA + 10, ALTO_CAJA + 10, 18, 18);
        }
    }

    // Cuadro de abajo: qué hace la habilidad elegida y por qué está bloqueada o disponible
    private void dibujarDetalle(Graphics2D g, Jugador jugador, ListaEnlazada<String> disponibles) {
        Arbol<String> nodo = raiz.buscar(orden.obtener(seleccion));
        Habilidad habilidad = CatalogoHabilidades.crear(nodo.getDato());
        g.setColor(new Color(40, 28, 22, 220));
        g.fillRoundRect(112, 450, 800, 140, 14, 14);
        g.setColor(Paleta.ORO_OSCURO);
        g.drawRoundRect(112, 450, 800, 140, 14, 14);
        TextoPixel.izquierda(g, habilidad.getNombre(), 136, 484, 22, Paleta.ORO);
        TextoPixel.izquierda(g, "Maná " + habilidad.getCostoMana() + "   Energía " + habilidad.getCostoEnergia(),
                700, 484, 17, Paleta.HUESO);
        TextoPixel.parrafo(g, habilidad.getDescripcion(), 136, 516, 750, 17, Paleta.HUESO);
        String estado;
        if (jugador.conoceHabilidad(nodo.getDato())) {
            estado = "Ya la sabés.";
        } else if (estaEn(disponibles, nodo.getDato())) {
            estado = "Podés aprenderla con un pergamino de cofre.";
        } else if (!ArbolHabilidades.sePuedeAprender(nodo, jugador)) {
            estado = "Bloqueada: primero hay que aprender "
                    + CatalogoHabilidades.crear(nodo.getPadre().getDato()).getNombre() + ".";
        } else {
            estado = "Tu repertorio está lleno (máximo " + Jugador.MAX_HABILIDADES + ").";
        }
        TextoPixel.izquierda(g, estado, 136, 566, 17, Paleta.BOSQUE_CLARO);
    }

    private boolean estaEn(ListaEnlazada<String> lista, String codigo) {
        for (int i = 0; i < lista.tamanio(); i++) {
            if (lista.obtener(i).equals(codigo)) {
                return true;
            }
        }
        return false;
    }
}
