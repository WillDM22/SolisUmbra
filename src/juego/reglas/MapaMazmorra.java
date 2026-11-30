package juego.reglas;

import estructuras.CadenaMarkov;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import java.util.Random;

// Mapa de la mazmorra: un GRAFO DIRIGIDO de nodos organizados en "pisos" (columnas) de izquierda a derecha.
//   piso 0: inicio | pisos 1 a 6: 2 o 3 lugares cada uno | piso 7: jefe final
// El mapa se genera a partir de una semilla: la misma semilla produce siempre el mismo mapa,
// por eso al guardar la partida alcanza con guardar la semilla.
// El TIPO de cada lugar (combate, evento o cofre) se elige con una CADENA DE MARKOV: la probabilidad de cada tipo
// depende del tipo del lugar anterior (después de un combate es poco probable otro combate, etc.). Así el mapa no
// se llena de batallas seguidas ni de cofres seguidos. Además se descartan los mapas con muy pocos o demasiados
// lugares de un tipo (ver balanceado).
public class MapaMazmorra {

    // Constantes
    public static final int ANCHO = 1024;
    public static final int ALTO = 640;
    public static final int PISOS = 8;
    private static final int MARGEN_X = 94;
    private static final int SEPARACION_X = 120;
    private static final int ARRIBA = 172;
    private static final int ABAJO = 492;

    // Estados de la cadena de Markov: uno por cada tipo de lugar que se puede sortear
    private static final int ESTADO_COMBATE = 0;
    private static final int ESTADO_EVENTO = 1;
    private static final int ESTADO_COFRE = 2;
    // Cuántos lugares de cada tipo tiene que tener un mapa para considerarse equilibrado
    private static final int MIN_COMBATES = 5;
    private static final int MAX_COMBATES = 8;
    private static final int MIN_EVENTOS = 3;
    private static final int MAX_COFRES = 5;
    private static final int INTENTOS = 30;
    private static final CadenaMarkov CADENA_DE_TIPOS = crearCadenaDeTipos();

    // Atributos
    private final long semilla;
    private final Grafo<NodoMapa> grafo = new Grafo<>();
    private int idInicio;
    private int idJefe;

    // Constructor: genera el mapa completo
    public MapaMazmorra(long semilla) {
        this.semilla = semilla;
        generar();
    }

    // Generación
    private void generar() {
        Random azar = new Random(semilla);
        idInicio = grafo.agregarVertice(new NodoMapa(0, TipoNodo.INICIO, 0, MARGEN_X, (ARRIBA + ABAJO) / 2));
        ListaEnlazada<Integer> pisoAnterior = new ListaEnlazada<>();
        pisoAnterior.agregar(idInicio);

        // Primero se decide cuántos lugares tiene cada piso (2 o 3) y de qué tipo es cada uno
        ListaEnlazada<Integer> cantidades = new ListaEnlazada<>();
        for (int piso = 1; piso < PISOS - 1; piso++) {
            cantidades.agregar(2 + azar.nextInt(2));
        }
        ListaEnlazada<TipoNodo> tipos = elegirTipos(azar, cantidades);
        int proximoTipo = 0;

        for (int piso = 1; piso < PISOS - 1; piso++) {
            int cantidad = cantidades.obtener(piso - 1);
            ListaEnlazada<Integer> pisoActual = new ListaEnlazada<>();
            for (int k = 0; k < cantidad; k++) {
                TipoNodo tipo = tipos.obtener(proximoTipo);
                proximoTipo++;
                int x = MARGEN_X + piso * SEPARACION_X;
                int franja = (ABAJO - ARRIBA) / cantidad;
                int y = ARRIBA + franja * k + franja / 2 + azar.nextInt(31) - 15;
                int id = grafo.cantidadVertices();
                pisoActual.agregar(grafo.agregarVertice(new NodoMapa(id, tipo, piso, x, y)));
            }
            conectarPisos(pisoAnterior, pisoActual, azar);
            pisoAnterior = pisoActual;
        }

        int idUltimo = grafo.cantidadVertices();
        NodoMapa jefe = new NodoMapa(idUltimo, TipoNodo.JEFE, PISOS - 1,
                MARGEN_X + (PISOS - 1) * SEPARACION_X, (ARRIBA + ABAJO) / 2);
        idJefe = grafo.agregarVertice(jefe);
        ListaEnlazada<Integer> pisoJefe = new ListaEnlazada<>();
        pisoJefe.agregar(idJefe);
        conectarPisos(pisoAnterior, pisoJefe, azar);
    }

    // CADENA DE MARKOV de los tipos de lugar. Cada fila es "el lugar anterior fue...": los pesos dicen qué tipo suele
    // venir después. Después de un combate suele venir un evento o un combate, después de un evento casi siempre un
    // combate, y después de un cofre un combate o un evento (rara vez otro cofre).
    private static CadenaMarkov crearCadenaDeTipos() {
        CadenaMarkov cadena = new CadenaMarkov(3);
        cadena.setPeso(ESTADO_COMBATE, ESTADO_COMBATE, 50);
        cadena.setPeso(ESTADO_COMBATE, ESTADO_EVENTO, 40);
        cadena.setPeso(ESTADO_COMBATE, ESTADO_COFRE, 10);
        cadena.setPeso(ESTADO_EVENTO, ESTADO_COMBATE, 55);
        cadena.setPeso(ESTADO_EVENTO, ESTADO_EVENTO, 30);
        cadena.setPeso(ESTADO_EVENTO, ESTADO_COFRE, 15);
        cadena.setPeso(ESTADO_COFRE, ESTADO_COMBATE, 60);
        cadena.setPeso(ESTADO_COFRE, ESTADO_EVENTO, 35);
        cadena.setPeso(ESTADO_COFRE, ESTADO_COFRE, 5);
        return cadena;
    }

    // Sortea los tipos de todos los lugares (en orden: piso por piso, de arriba hacia abajo). Si el resultado no es
    // equilibrado se vuelve a sortear (hasta INTENTOS veces); como el azar viene de la semilla, el resultado es siempre
    // el mismo para la misma semilla.
    private ListaEnlazada<TipoNodo> elegirTipos(Random azar, ListaEnlazada<Integer> cantidades) {
        ListaEnlazada<TipoNodo> tipos = sortearTipos(azar, cantidades);
        int intento = 1;
        while (!balanceado(tipos) && intento < INTENTOS) {
            tipos = sortearTipos(azar, cantidades);
            intento++;
        }
        return tipos;
    }

    private ListaEnlazada<TipoNodo> sortearTipos(Random azar, ListaEnlazada<Integer> cantidades) {
        ListaEnlazada<TipoNodo> tipos = new ListaEnlazada<>();
        // El primer lugar del mapa viene "después de un evento" (una fila neutra de la cadena)
        int estado = ESTADO_EVENTO;
        for (int piso = 1; piso < PISOS - 1; piso++) {
            for (int k = 0; k < cantidades.obtener(piso - 1); k++) {
                // En los pisos 2, 4 y 6 el primer lugar siempre es un cofre (el último queda justo antes del jefe)
                if (k == 0 && (piso == 2 || piso == 4 || piso == 6)) {
                    estado = ESTADO_COFRE;
                } else {
                    estado = CADENA_DE_TIPOS.siguiente(estado, azar);
                }
                tipos.agregar(tipoDe(estado));
            }
        }
        return tipos;
    }

    private boolean balanceado(ListaEnlazada<TipoNodo> tipos) {
        int combates = 0;
        int eventos = 0;
        int cofres = 0;
        for (int i = 0; i < tipos.tamanio(); i++) {
            TipoNodo tipo = tipos.obtener(i);
            if (tipo == TipoNodo.COMBATE) {
                combates++;
            } else if (tipo == TipoNodo.EVENTO) {
                eventos++;
            } else {
                cofres++;
            }
        }
        return combates >= MIN_COMBATES && combates <= MAX_COMBATES && eventos >= MIN_EVENTOS && cofres <= MAX_COFRES;
    }

    private static TipoNodo tipoDe(int estado) {
        if (estado == ESTADO_COMBATE) {
            return TipoNodo.COMBATE;
        }
        if (estado == ESTADO_EVENTO) {
            return TipoNodo.EVENTO;
        }
        return TipoNodo.COFRE;
    }

    // Conecta un piso con el siguiente de modo que ningún lugar quede sin salida ni sin entrada
    private void conectarPisos(ListaEnlazada<Integer> anterior, ListaEnlazada<Integer> siguiente, Random azar) {
        int n = anterior.tamanio();
        int m = siguiente.tamanio();
        // 1) cada lugar del piso anterior se conecta con el lugar "proporcional" del siguiente
        for (int i = 0; i < n; i++) {
            int j = indiceProporcional(i, n, m);
            grafo.agregarArista(anterior.obtener(i), siguiente.obtener(j));
            // 2) a veces, un segundo camino a un vecino
            if (m > 1 && azar.nextInt(100) < 40) {
                int vecino = j + 1;
                if (vecino >= m) {
                    vecino = j - 1;
                }
                grafo.agregarArista(anterior.obtener(i), siguiente.obtener(vecino));
            }
        }
        // 3) si algún lugar del siguiente piso quedó sin entrada, se lo conecta con el más cercano
        for (int j = 0; j < m; j++) {
            if (!tieneEntrada(anterior, siguiente.obtener(j))) {
                int i = indiceProporcional(j, m, n);
                grafo.agregarArista(anterior.obtener(i), siguiente.obtener(j));
            }
        }
    }

    // Posición i de n (0..n-1) llevada a una posición de 0..m-1
    private int indiceProporcional(int i, int n, int m) {
        if (n == 1 || m == 1) {
            return m == 1 ? 0 : (m - 1) / 2;
        }
        double ubicacion = (double) i / (n - 1);
        return (int) Math.round(ubicacion * (m - 1));
    }

    private boolean tieneEntrada(ListaEnlazada<Integer> anterior, int destino) {
        for (int i = 0; i < anterior.tamanio(); i++) {
            if (grafo.existeArista(anterior.obtener(i), destino)) {
                return true;
            }
        }
        return false;
    }

    // Consultas
    public Grafo<NodoMapa> getGrafo() {
        return grafo;
    }

    public NodoMapa getNodo(int id) {
        return grafo.obtener(id);
    }

    public int getIdInicio() {
        return idInicio;
    }

    public int getIdJefe() {
        return idJefe;
    }

    public long getSemilla() {
        return semilla;
    }

    public int cantidadNodos() {
        return grafo.cantidadVertices();
    }
}
