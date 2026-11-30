package juego.reglas;

import estructuras.ListaEnlazada;
import estructuras.Trie;
import juego.entidades.Enemigo;

// Catálogo de enemigos con buscador por prefijo. Los nombres se guardan en un TRIE: al escribir "es" aparecen
// enseguida "Esqueleto" y "Espectro" sin recorrer toda la lista de enemigos.
public class Bestiario {

    // Atributos
    private final Trie nombres = new Trie();
    private final ListaEnlazada<Enemigo> enemigos;

    // Constructor: recibe los enemigos y arma el trie con sus nombres
    public Bestiario(ListaEnlazada<Enemigo> enemigos) {
        if (enemigos == null) {
            throw new IllegalArgumentException("el bestiario necesita enemigos");
        }
        this.enemigos = enemigos;
        for (int i = 0; i < enemigos.tamanio(); i++) {
            nombres.insertar(enemigos.obtener(i).getNombre());
        }
    }

    // Los enemigos cuyo nombre empieza con el texto (sin importar mayúsculas ni tildes), en orden alfabético.
    // Con el texto vacío devuelve todos.
    public ListaEnlazada<Enemigo> buscar(String prefijo) {
        ListaEnlazada<String> coincidencias = nombres.autocompletar(prefijo);
        ListaEnlazada<Enemigo> resultado = new ListaEnlazada<>();
        for (int i = 0; i < coincidencias.tamanio(); i++) {
            Enemigo enemigo = porNombre(coincidencias.obtener(i));
            if (enemigo != null) {
                resultado.agregar(enemigo);
            }
        }
        return resultado;
    }

    public boolean existe(String nombre) {
        return nombres.contiene(nombre);
    }

    public int tamanio() {
        return enemigos.tamanio();
    }

    private Enemigo porNombre(String nombre) {
        for (int i = 0; i < enemigos.tamanio(); i++) {
            if (enemigos.obtener(i).getNombre().equals(nombre)) {
                return enemigos.obtener(i);
            }
        }
        return null;
    }
}
