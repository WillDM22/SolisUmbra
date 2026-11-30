package estructuras;

// Árbol general (cada nodo puede tener cualquier cantidad de hijos).
// Cada nodo guarda un dato, una referencia a su padre y una lista enlazada con sus hijos.
// Se usa para el árbol de habilidades de cada clase del juego.
//
// Vocabulario: raíz = el nodo sin padre; hoja = el nodo sin hijos; nivel = distancia a la raíz (la raíz es 0);
// altura = cantidad de niveles del árbol (un árbol de un solo nodo tiene altura 1).
public class Arbol<T> {

    // Atributos
    private final T dato;
    private Arbol<T> padre;
    private final ListaEnlazada<Arbol<T>> hijos = new ListaEnlazada<>();

    // Constructor: crea un nodo suelto (sin padre y sin hijos). Sirve como raíz.
    public Arbol(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("el nodo necesita un dato");
        }
        this.dato = dato;
    }

    // Altas
    // Agrega un hijo al final de la lista de hijos y lo devuelve (para poder seguir colgándole hijos)
    public Arbol<T> agregarHijo(T datoDelHijo) {
        Arbol<T> hijo = new Arbol<>(datoDelHijo);
        hijo.padre = this;
        hijos.agregar(hijo);
        return hijo;
    }

    // Consultas
    public T getDato() {
        return dato;
    }

    public Arbol<T> getPadre() {
        return padre;
    }

    public int cantidadHijos() {
        return hijos.tamanio();
    }

    public Arbol<T> getHijo(int indice) {
        return hijos.obtener(indice);
    }

    public boolean esRaiz() {
        return padre == null;
    }

    public boolean esHoja() {
        return hijos.estaVacia();
    }

    // Cuántos pasos hay hasta la raíz (la raíz está en el nivel 0)
    public int nivel() {
        int pasos = 0;
        Arbol<T> actual = this;
        while (actual.padre != null) {
            pasos++;
            actual = actual.padre;
        }
        return pasos;
    }

    // Cantidad de niveles del subárbol que empieza en este nodo (una hoja tiene altura 1)
    public int altura() {
        int masProfundo = 0;
        for (int i = 0; i < hijos.tamanio(); i++) {
            masProfundo = Math.max(masProfundo, hijos.obtener(i).altura());
        }
        return 1 + masProfundo;
    }

    // Cantidad de nodos del subárbol (este nodo incluido)
    public int tamanio() {
        int total = 1;
        for (int i = 0; i < hijos.tamanio(); i++) {
            total = total + hijos.obtener(i).tamanio();
        }
        return total;
    }

    // Busca (en preorden) el nodo cuyo dato es igual al pedido. Devuelve null si no está.
    public Arbol<T> buscar(T buscado) {
        if (dato.equals(buscado)) {
            return this;
        }
        for (int i = 0; i < hijos.tamanio(); i++) {
            Arbol<T> encontrado = hijos.obtener(i).buscar(buscado);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    // Recorridos
    // Preorden (profundidad): primero el nodo y después cada hijo completo, de izquierda a derecha
    public ListaEnlazada<T> preorden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        agregarEnPreorden(resultado);
        return resultado;
    }

    // Por niveles (anchura): usa una COLA, igual que el recorrido en anchura del grafo
    public ListaEnlazada<T> porNiveles() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        ColaEnlazada<Arbol<T>> pendientes = new ColaEnlazada<>();
        pendientes.encolar(this);
        while (!pendientes.estaVacia()) {
            Arbol<T> actual = pendientes.desencolar();
            resultado.agregar(actual.dato);
            for (int i = 0; i < actual.hijos.tamanio(); i++) {
                pendientes.encolar(actual.hijos.obtener(i));
            }
        }
        return resultado;
    }

    // Los datos que hay que atravesar desde la raíz hasta este nodo. Sube por los padres y los apila:
    // al desapilar salen en el orden correcto (raíz primero).
    public ListaEnlazada<T> caminoDesdeLaRaiz() {
        PilaEnlazada<T> pila = new PilaEnlazada<>();
        Arbol<T> actual = this;
        while (actual != null) {
            pila.apilar(actual.dato);
            actual = actual.padre;
        }
        ListaEnlazada<T> camino = new ListaEnlazada<>();
        while (!pila.estaVacia()) {
            camino.agregar(pila.desapilar());
        }
        return camino;
    }

    // Auxiliar privado
    private void agregarEnPreorden(ListaEnlazada<T> resultado) {
        resultado.agregar(dato);
        for (int i = 0; i < hijos.tamanio(); i++) {
            hijos.obtener(i).agregarEnPreorden(resultado);
        }
    }
}
