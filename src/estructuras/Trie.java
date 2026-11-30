package estructuras;

// Trie (árbol de prefijos): guarda palabras letra por letra. Las palabras que empiezan igual comparten el camino.
// Por ejemplo "lobo" y "lodo" comparten los nodos "l" y "o" y recién se separan en la tercera letra.
// Buscar una palabra (o saber si existe alguna que empiece con un prefijo) cuesta tanto como el largo del texto,
// sin importar cuántas palabras haya guardadas. Se usa en el bestiario del juego para el buscador con autocompletado.
// No distingue mayúsculas de minúsculas ni tildes ("Araña" se encuentra escribiendo "aran").
public class Trie {

    // Nodo del trie: una letra, sus hijos (siempre ordenados por letra) y, si en este nodo termina una palabra,
    // la palabra completa tal como se guardó
    private static class Nodo {
        private final char letra;
        private final ListaEnlazada<Nodo> hijos = new ListaEnlazada<>();
        private String palabra;

        private Nodo(char letra) {
            this.letra = letra;
        }
    }

    // Atributos
    private final Nodo raiz = new Nodo('\0');
    private int cantidad;

    // Altas
    // Devuelve false si la palabra ya estaba
    public boolean insertar(String palabra) {
        if (palabra == null || palabra.trim().isEmpty()) {
            throw new IllegalArgumentException("la palabra no puede estar vacía");
        }
        Nodo actual = raiz;
        for (int i = 0; i < palabra.length(); i++) {
            char letra = normalizar(palabra.charAt(i));
            Nodo hijo = buscarHijo(actual, letra);
            if (hijo == null) {
                hijo = agregarHijoOrdenado(actual, letra);
            }
            actual = hijo;
        }
        if (actual.palabra != null) {
            return false;
        }
        actual.palabra = palabra;
        cantidad++;
        return true;
    }

    // Consultas
    // ¿Está guardada exactamente esta palabra?
    public boolean contiene(String palabra) {
        Nodo nodo = nodoDe(palabra);
        return nodo != null && nodo.palabra != null;
    }

    // ¿Hay alguna palabra que empiece con este prefijo?
    public boolean tienePrefijo(String prefijo) {
        return nodoDe(prefijo) != null;
    }

    // Todas las palabras que empiezan con el prefijo, en orden alfabético (con "" devuelve todas)
    public ListaEnlazada<String> autocompletar(String prefijo) {
        ListaEnlazada<String> resultado = new ListaEnlazada<>();
        Nodo nodo = nodoDe(prefijo);
        if (nodo != null) {
            juntarPalabras(nodo, resultado);
        }
        return resultado;
    }

    public int tamanio() {
        return cantidad;
    }

    // Convierte una letra a su forma de búsqueda: minúscula y sin tilde ni eñe
    public static char normalizar(char c) {
        char minuscula = Character.toLowerCase(c);
        if (minuscula == 'á') {
            return 'a';
        }
        if (minuscula == 'é') {
            return 'e';
        }
        if (minuscula == 'í') {
            return 'i';
        }
        if (minuscula == 'ó') {
            return 'o';
        }
        if (minuscula == 'ú' || minuscula == 'ü') {
            return 'u';
        }
        if (minuscula == 'ñ') {
            return 'n';
        }
        return minuscula;
    }

    // Auxiliares privados
    // Baja letra por letra siguiendo el texto. Devuelve null si el camino no existe.
    private Nodo nodoDe(String texto) {
        if (texto == null) {
            return null;
        }
        Nodo actual = raiz;
        for (int i = 0; i < texto.length(); i++) {
            actual = buscarHijo(actual, normalizar(texto.charAt(i)));
            if (actual == null) {
                return null;
            }
        }
        return actual;
    }

    private Nodo buscarHijo(Nodo padre, char letra) {
        for (int i = 0; i < padre.hijos.tamanio(); i++) {
            Nodo hijo = padre.hijos.obtener(i);
            if (hijo.letra == letra) {
                return hijo;
            }
        }
        return null;
    }

    // Crea el hijo en el lugar que le toca para que la lista de hijos quede ordenada por letra
    private Nodo agregarHijoOrdenado(Nodo padre, char letra) {
        Nodo nuevo = new Nodo(letra);
        int posicion = 0;
        while (posicion < padre.hijos.tamanio() && padre.hijos.obtener(posicion).letra < letra) {
            posicion++;
        }
        padre.hijos.insertar(posicion, nuevo);
        return nuevo;
    }

    // Recorrido en profundidad: primero la palabra que termina en este nodo (la más corta) y después los hijos
    private void juntarPalabras(Nodo nodo, ListaEnlazada<String> resultado) {
        if (nodo.palabra != null) {
            resultado.agregar(nodo.palabra);
        }
        for (int i = 0; i < nodo.hijos.tamanio(); i++) {
            juntarPalabras(nodo.hijos.obtener(i), resultado);
        }
    }
}
