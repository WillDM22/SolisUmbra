package juego.reglas;

import estructuras.ArbolBinarioBusqueda;
import estructuras.ListaEnlazada;

// "Salón de la fama": las mejores partidas, guardadas en un ÁRBOL BINARIO DE BÚSQUEDA ordenado por puntaje.
// Ventajas del ABB para esto: insertar y buscar no necesitan recorrer todo, el peor puesto es simplemente el nodo
// de más a la izquierda (minimo) y el recorrido "en orden descendente" entrega la tabla ya ordenada de mejor a peor.
// Solo se conservan las MAXIMO mejores partidas: al pasarse, se elimina la peor.
public class Ranking {

    // Constantes
    public static final int MAXIMO = 10;

    // Atributos
    private final ArbolBinarioBusqueda<RegistroRanking> arbol = new ArbolBinarioBusqueda<>();

    // Agrega un registro. Devuelve true si quedó dentro del ranking (false si era repetido o no alcanzó el top).
    public boolean agregar(RegistroRanking registro) {
        if (!arbol.insertar(registro)) {
            return false;
        }
        if (arbol.tamanio() > MAXIMO) {
            RegistroRanking peor = arbol.minimo();
            arbol.eliminar(peor);
            return !peor.equals(registro);
        }
        return true;
    }

    // La tabla de mejor a peor
    public ListaEnlazada<RegistroRanking> mejores() {
        return arbol.enOrdenDescendente();
    }

    // Puesto (1 = el mejor) que ocupa el registro; 0 si no está en el ranking
    public int puesto(RegistroRanking registro) {
        ListaEnlazada<RegistroRanking> tabla = mejores();
        for (int i = 0; i < tabla.tamanio(); i++) {
            if (tabla.obtener(i).equals(registro)) {
                return i + 1;
            }
        }
        return 0;
    }

    public boolean contiene(RegistroRanking registro) {
        return arbol.contiene(registro);
    }

    public int tamanio() {
        return arbol.tamanio();
    }

    public boolean estaVacio() {
        return arbol.estaVacio();
    }

    // Altura del árbol (para mostrar en las pruebas y en la defensa que es un ABB real)
    public int altura() {
        return arbol.altura();
    }
}
