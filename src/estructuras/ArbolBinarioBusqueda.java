package estructuras;

// Árbol binario de búsqueda (ABB): cada nodo tiene como máximo dos hijos y cumple siempre esta regla:
//   todo lo que está a la IZQUIERDA es menor que el nodo y todo lo que está a la DERECHA es mayor.
// Por eso buscar descarta una rama entera en cada paso (si el árbol está equilibrado, cuesta O(log n)).
// No admite elementos repetidos (dos elementos "iguales" según compareTo son el mismo).
// Se usa para el ranking de partidas: el recorrido en orden entrega los puntajes ya ordenados.
public class ArbolBinarioBusqueda<T extends Comparable<T>> {

    // Nodo del árbol
    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> izquierdo;
        private Nodo<T> derecho;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    // Atributos
    private Nodo<T> raiz;
    private int tamanio;
    private boolean seEliminoAlgo;

    // Altas
    // Devuelve false si el elemento ya estaba (no se agrega dos veces)
    public boolean insertar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("el elemento no puede ser nulo");
        }
        if (raiz == null) {
            raiz = new Nodo<>(elemento);
            tamanio++;
            return true;
        }
        Nodo<T> actual = raiz;
        while (true) {
            int comparacion = elemento.compareTo(actual.dato);
            if (comparacion == 0) {
                return false;
            }
            if (comparacion < 0) {
                if (actual.izquierdo == null) {
                    actual.izquierdo = new Nodo<>(elemento);
                    tamanio++;
                    return true;
                }
                actual = actual.izquierdo;
            } else {
                if (actual.derecho == null) {
                    actual.derecho = new Nodo<>(elemento);
                    tamanio++;
                    return true;
                }
                actual = actual.derecho;
            }
        }
    }

    // Consultas
    // Devuelve el elemento guardado que es "igual" al pedido (según compareTo), o null si no está
    public T buscar(T clave) {
        Nodo<T> actual = raiz;
        while (actual != null) {
            int comparacion = clave.compareTo(actual.dato);
            if (comparacion == 0) {
                return actual.dato;
            }
            actual = comparacion < 0 ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    public boolean contiene(T clave) {
        return buscar(clave) != null;
    }

    // El menor es el que está más a la izquierda; el mayor, el que está más a la derecha
    public T minimo() {
        if (raiz == null) {
            throw new IllegalStateException("el árbol está vacío");
        }
        return minimoDe(raiz).dato;
    }

    public T maximo() {
        if (raiz == null) {
            throw new IllegalStateException("el árbol está vacío");
        }
        Nodo<T> actual = raiz;
        while (actual.derecho != null) {
            actual = actual.derecho;
        }
        return actual.dato;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return tamanio == 0;
    }

    // Cantidad de niveles (un árbol vacío tiene 0 y uno con un solo nodo, 1)
    public int altura() {
        return alturaDe(raiz);
    }

    // Bajas
    // Devuelve false si el elemento no estaba
    public boolean eliminar(T elemento) {
        seEliminoAlgo = false;
        raiz = eliminarEn(raiz, elemento);
        if (seEliminoAlgo) {
            tamanio--;
        }
        return seEliminoAlgo;
    }

    // Recorridos
    // En orden (izquierda, nodo, derecha): entrega los elementos ORDENADOS de menor a mayor
    public ListaEnlazada<T> enOrden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        agregarEnOrden(raiz, resultado);
        return resultado;
    }

    // Al revés (derecha, nodo, izquierda): de mayor a menor
    public ListaEnlazada<T> enOrdenDescendente() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        agregarEnOrdenDescendente(raiz, resultado);
        return resultado;
    }

    // Preorden (nodo, izquierda, derecha): sirve para copiar el árbol con la misma forma
    public ListaEnlazada<T> preorden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        agregarEnPreorden(raiz, resultado);
        return resultado;
    }

    // Postorden (izquierda, derecha, nodo): los hijos antes que el padre
    public ListaEnlazada<T> postorden() {
        ListaEnlazada<T> resultado = new ListaEnlazada<>();
        agregarEnPostorden(raiz, resultado);
        return resultado;
    }

    // Auxiliares privados
    private Nodo<T> minimoDe(Nodo<T> nodo) {
        Nodo<T> actual = nodo;
        while (actual.izquierdo != null) {
            actual = actual.izquierdo;
        }
        return actual;
    }

    private int alturaDe(Nodo<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(alturaDe(nodo.izquierdo), alturaDe(nodo.derecho));
    }

    // Devuelve la raíz del subárbol ya sin el elemento. Tres casos:
    //   1) hoja: se borra;  2) un solo hijo: el hijo ocupa su lugar;
    //   3) dos hijos: se copia el menor de la derecha (su sucesor) y se borra ese sucesor.
    private Nodo<T> eliminarEn(Nodo<T> nodo, T elemento) {
        if (nodo == null) {
            return null;
        }
        int comparacion = elemento.compareTo(nodo.dato);
        if (comparacion < 0) {
            nodo.izquierdo = eliminarEn(nodo.izquierdo, elemento);
            return nodo;
        }
        if (comparacion > 0) {
            nodo.derecho = eliminarEn(nodo.derecho, elemento);
            return nodo;
        }
        seEliminoAlgo = true;
        if (nodo.izquierdo == null) {
            return nodo.derecho;
        }
        if (nodo.derecho == null) {
            return nodo.izquierdo;
        }
        Nodo<T> sucesor = minimoDe(nodo.derecho);
        Nodo<T> reemplazo = new Nodo<>(sucesor.dato);
        reemplazo.izquierdo = nodo.izquierdo;
        reemplazo.derecho = eliminarEn(nodo.derecho, sucesor.dato);
        return reemplazo;
    }

    private void agregarEnOrden(Nodo<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        agregarEnOrden(nodo.izquierdo, resultado);
        resultado.agregar(nodo.dato);
        agregarEnOrden(nodo.derecho, resultado);
    }

    private void agregarEnOrdenDescendente(Nodo<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        agregarEnOrdenDescendente(nodo.derecho, resultado);
        resultado.agregar(nodo.dato);
        agregarEnOrdenDescendente(nodo.izquierdo, resultado);
    }

    private void agregarEnPreorden(Nodo<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        resultado.agregar(nodo.dato);
        agregarEnPreorden(nodo.izquierdo, resultado);
        agregarEnPreorden(nodo.derecho, resultado);
    }

    private void agregarEnPostorden(Nodo<T> nodo, ListaEnlazada<T> resultado) {
        if (nodo == null) {
            return;
        }
        agregarEnPostorden(nodo.izquierdo, resultado);
        agregarEnPostorden(nodo.derecho, resultado);
        resultado.agregar(nodo.dato);
    }
}
