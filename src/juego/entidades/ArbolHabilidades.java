package juego.entidades;

import estructuras.Arbol;
import estructuras.ListaEnlazada;

// Árbol de habilidades de cada clase, armado con el ÁRBOL general de la carpeta estructuras. Cada nodo guarda el
// código de un hechizo y todas las clases comparten la misma forma (los 4 hechizos de la clase, en su orden):
//
//            hechizo 1 (el inicial, es la raíz)
//             /                \
//        hechizo 2          hechizo 3
//            |
//        hechizo 4
//
// Regla: un hechizo se puede aprender (por ejemplo, con un pergamino de cofre) solo cuando ya se conoce el hechizo
// del que cuelga. La raíz se conoce desde el principio.
public final class ArbolHabilidades {

    // Sin instancias
    private ArbolHabilidades() {
    }

    // Arma el árbol de una clase
    public static Arbol<String> crear(Clase clase) {
        Arbol<String> raiz = new Arbol<>(clase.getHechizo(0));
        Arbol<String> segundo = raiz.agregarHijo(clase.getHechizo(1));
        raiz.agregarHijo(clase.getHechizo(2));
        segundo.agregarHijo(clase.getHechizo(3));
        return raiz;
    }

    // Hechizos que el héroe puede aprender ahora: los que todavía no conoce y cuyo "padre" sí conoce.
    // Se recorre el árbol por niveles, así que salen primero los más cercanos a la raíz.
    // Si el repertorio ya está lleno no hay ninguno.
    public static ListaEnlazada<String> disponibles(Arbol<String> raiz, Jugador jugador) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        if (jugador.cantidadHabilidades() >= Jugador.MAX_HABILIDADES) {
            return resultado;
        }
        ListaEnlazada<String> codigos = raiz.porNiveles();
        for (int i = 0; i < codigos.tamanio(); i++) {
            String codigo = codigos.obtener(i);
            if (!jugador.conoceHabilidad(codigo) && sePuedeAprender(raiz.buscar(codigo), jugador)) {
                resultado.agregar(codigo);
            }
        }
        return resultado;
    }

    // Un nodo se puede aprender si es la raíz o si su padre ya se conoce
    public static boolean sePuedeAprender(Arbol<String> nodo, Jugador jugador) {
        return nodo.esRaiz() || jugador.conoceHabilidad(nodo.getPadre().getDato());
    }
}
