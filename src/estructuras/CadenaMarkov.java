package estructuras;

import java.util.Random;

// Cadena de Markov: un conjunto de ESTADOS (0, 1, 2...) y, para cada estado, las probabilidades de pasar a cada uno
// de los otros. Lo importante es que el próximo estado depende SOLO del estado actual, no de todo lo que pasó antes
// ("no tiene memoria").
//
// Ejemplo del clima: estados SOL (0) y LLUVIA (1). Si hoy hay sol, mañana hay 80 % de sol y 20 % de lluvia.
// Si hoy llueve, mañana hay 50 % y 50 %. Con setPeso(0, 0, 80), setPeso(0, 1, 20), etc. se arma esa tabla.
//
// En lugar de porcentajes se guardan "pesos" enteros: la probabilidad de ir de A a B es peso(A, B) dividido la suma
// de los pesos de la fila de A. La matriz es una lista enlazada de filas (cada fila, una lista de enteros).
public class CadenaMarkov {

    // Atributos
    private final int estados;
    private final ListaEnlazada<ListaEnlazada<Integer>> filas = new ListaEnlazada<>();

    // Constructor: todos los pesos empiezan en 0
    public CadenaMarkov(int estados) {
        if (estados < 2) {
            throw new IllegalArgumentException("una cadena necesita al menos 2 estados: " + estados);
        }
        this.estados = estados;
        for (int i = 0; i < estados; i++) {
            ListaEnlazada<Integer> fila = new ListaEnlazada<>();
            for (int j = 0; j < estados; j++) {
                fila.agregar(0);
            }
            filas.agregar(fila);
        }
    }

    // Altas
    public void setPeso(int desde, int hasta, int peso) {
        verificarEstado(desde);
        verificarEstado(hasta);
        if (peso < 0) {
            throw new IllegalArgumentException("el peso no puede ser negativo: " + peso);
        }
        ListaEnlazada<Integer> fila = filas.obtener(desde);
        fila.eliminar(hasta);
        fila.insertar(hasta, peso);
    }

    // Consultas
    public int getPeso(int desde, int hasta) {
        verificarEstado(desde);
        verificarEstado(hasta);
        return filas.obtener(desde).obtener(hasta);
    }

    public int getEstados() {
        return estados;
    }

    // Suma de los pesos de una fila (el "total" contra el que se compara cada peso)
    public int sumaDeFila(int desde) {
        verificarEstado(desde);
        ListaEnlazada<Integer> fila = filas.obtener(desde);
        int suma = 0;
        for (int j = 0; j < estados; j++) {
            suma = suma + fila.obtener(j);
        }
        return suma;
    }

    // Todas las filas tienen que sumar algo: si no, desde ese estado no se sabe a dónde ir
    public boolean estaCompleta() {
        for (int i = 0; i < estados; i++) {
            if (sumaDeFila(i) <= 0) {
                return false;
            }
        }
        return true;
    }

    // Probabilidad (entre 0 y 1) de pasar de un estado a otro
    public double probabilidad(int desde, int hasta) {
        int suma = sumaDeFila(desde);
        if (suma <= 0) {
            throw new IllegalStateException("la fila " + desde + " no tiene pesos");
        }
        return (double) getPeso(desde, hasta) / suma;
    }

    // Elige el próximo estado al azar, respetando los pesos de la fila del estado actual.
    // Se tira un número entre 0 y la suma y se ve en qué tramo cae (como una ruleta con porciones desiguales).
    public int siguiente(int actual, Random azar) {
        int suma = sumaDeFila(actual);
        if (suma <= 0) {
            throw new IllegalStateException("la fila " + actual + " no tiene pesos");
        }
        int tirada = azar.nextInt(suma);
        int acumulado = 0;
        for (int j = 0; j < estados; j++) {
            acumulado = acumulado + getPeso(actual, j);
            if (tirada < acumulado) {
                return j;
            }
        }
        throw new IllegalStateException("no debería llegar acá");
    }

    // Recorre la cadena: devuelve "pasos" estados seguidos, empezando por el que viene después de "inicio"
    public ListaEnlazada<Integer> generar(int inicio, int pasos, Random azar) {
        verificarEstado(inicio);
        ListaEnlazada<Integer> camino = new ListaEnlazada<>();
        int actual = inicio;
        for (int i = 0; i < pasos; i++) {
            actual = siguiente(actual, azar);
            camino.agregar(actual);
        }
        return camino;
    }

    // Distribución estacionaria aproximada: qué porción del tiempo pasa la cadena en cada estado si se la deja
    // andar muchísimo. Se calcula repitiendo "distribución nueva = distribución vieja x matriz" hasta que se estabiliza.
    public ListaEnlazada<Double> distribucionEstacionaria(int iteraciones) {
        if (!estaCompleta()) {
            throw new IllegalStateException("la cadena tiene filas sin pesos");
        }
        ListaEnlazada<Double> actual = new ListaEnlazada<>();
        for (int i = 0; i < estados; i++) {
            actual.agregar(1.0 / estados);
        }
        for (int paso = 0; paso < iteraciones; paso++) {
            ListaEnlazada<Double> nueva = new ListaEnlazada<>();
            for (int hasta = 0; hasta < estados; hasta++) {
                double suma = 0;
                for (int desde = 0; desde < estados; desde++) {
                    suma = suma + actual.obtener(desde) * probabilidad(desde, hasta);
                }
                nueva.agregar(suma);
            }
            actual = nueva;
        }
        return actual;
    }

    // Auxiliar privado
    private void verificarEstado(int estado) {
        if (estado < 0 || estado >= estados) {
            throw new IllegalArgumentException("estado fuera de rango: " + estado);
        }
    }
}
