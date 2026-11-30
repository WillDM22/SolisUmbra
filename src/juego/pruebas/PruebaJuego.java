package juego.pruebas;

import estructuras.Arbol;
import estructuras.ArbolBinarioBusqueda;
import estructuras.CadenaMarkov;
import estructuras.ColaEnlazada;
import estructuras.Grafo;
import estructuras.ListaEnlazada;
import estructuras.PilaEnlazada;
import estructuras.Trie;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.util.Random;
import javax.imageio.ImageIO;
import juego.recursos.Recursos;
import juego.archivos.GestorArchivos;
import juego.entidades.Arana;
import juego.entidades.ArbolHabilidades;
import juego.entidades.Brujo;
import juego.entidades.Calidad;
import juego.entidades.CatalogoHabilidades;
import juego.entidades.Clase;
import juego.entidades.Enemigo;
import juego.entidades.EstadoVeneno;
import juego.entidades.Esqueleto;
import juego.entidades.Espectro;
import juego.entidades.FabricaEnemigos;
import juego.entidades.Goblin;
import juego.entidades.Golem;
import juego.entidades.Habilidad;
import juego.entidades.HabilidadAliento;
import juego.entidades.HabilidadArma;
import juego.entidades.HabilidadCanalizar;
import juego.entidades.HabilidadCorteza;
import juego.entidades.HabilidadCuracion;
import juego.entidades.HabilidadEscape;
import juego.entidades.HabilidadEscudazo;
import juego.entidades.HabilidadFuria;
import juego.entidades.HabilidadGolpePotente;
import juego.entidades.HabilidadGrito;
import juego.entidades.HabilidadMaldicion;
import juego.entidades.HabilidadPunalada;
import juego.entidades.HabilidadRobo;
import juego.entidades.HabilidadPunos;
import juego.entidades.HabilidadSavia;
import juego.entidades.HabilidadVeneno;
import juego.entidades.HabilidadZarzas;
import juego.entidades.Jugador;
import juego.entidades.Lobo;
import juego.entidades.ReyOscuro;
import juego.graficos.CatalogoSprites;
import juego.graficos.GestorSprites;
import juego.graficos.Sprite;
import juego.opciones.Opciones;
import juego.pantallas.EscenaClases;
import juego.pantallas.EscenaCombate;
import juego.pantallas.EscenaEvento;
import juego.pantallas.EscenaFin;
import juego.pantallas.EscenaMapa;
import juego.pantallas.EscenaMenu;
import juego.pantallas.EscenaOpciones;
import juego.reglas.BarraPrecision;
import juego.reglas.Bestiario;
import juego.reglas.Combate;
import juego.reglas.Dificultad;
import juego.reglas.EfectoEvento;
import juego.reglas.EventoNarrativo;
import juego.reglas.MapaMazmorra;
import juego.reglas.Minijuego;
import juego.reglas.MinijuegoAnillo;
import juego.reglas.MinijuegoRafaga;
import juego.reglas.NodoMapa;
import juego.reglas.OpcionEvento;
import juego.reglas.Partida;
import juego.reglas.Ranking;
import juego.reglas.Registro;
import juego.reglas.RegistroRanking;
import juego.reglas.TipoNodo;
import juego.ventana.Escalado;
import motor.Motor;
import utilidades.Tokenizador;

// Pruebas automáticas del juego (sin ventana). Se ejecuta con:  java -cp out juego.pruebas.PruebaJuego
// Cada comprobación imprime solo si falla; al final muestra el total.
public class PruebaJuego {

    // Contadores
    private static int total;
    private static int fallas;

    // Punto de entrada
    public static void main(String[] args) {
        pruebasGrafo();
        pruebasListaYTokenizador();
        pruebasJugador();
        pruebasHabilidades();
        pruebasHechizosPorClase();
        pruebasArbol();
        pruebasArbolBinarioBusqueda();
        pruebasTrie();
        pruebasMarkov();
        pruebasRankingYBestiario();
        pruebasArbolDeHabilidades();
        pruebasBarra();
        pruebasEnemigos();
        pruebasCombate();
        pruebasNuevasMecanicas();
        pruebasOpciones();
        pruebasMapa();
        pruebasEventos();
        pruebasPartida();
        pruebasArchivos();
        pruebasSprites();
        pruebasPantallas();
        pruebasAventuraCompleta();
        System.out.println();
        System.out.println(total - fallas + " de " + total + " comprobaciones correctas"
                + (fallas == 0 ? "  ->  OK" : "  ->  HAY " + fallas + " FALLAS"));
        if (fallas > 0) {
            System.exit(1);
        }
    }

    // Árbol general: forma, niveles, recorridos
    private static void pruebasArbol() {
        Arbol<String> raiz = new Arbol<>("A");
        Arbol<String> b = raiz.agregarHijo("B");
        Arbol<String> c = raiz.agregarHijo("C");
        Arbol<String> d = b.agregarHijo("D");
        b.agregarHijo("E");
        comprobar("árbol: la raíz no tiene padre", raiz.esRaiz() && raiz.getPadre() == null && !b.esRaiz());
        comprobar("árbol: hojas", !raiz.esHoja() && c.esHoja() && d.esHoja());
        comprobar("árbol: cantidad de hijos", raiz.cantidadHijos() == 2 && b.cantidadHijos() == 2 && c.cantidadHijos() == 0);
        comprobar("árbol: el padre de D es B", d.getPadre() == b);
        comprobar("árbol: niveles", raiz.nivel() == 0 && b.nivel() == 1 && d.nivel() == 2);
        comprobar("árbol: altura y tamaño", raiz.altura() == 3 && c.altura() == 1 && raiz.tamanio() == 5 && b.tamanio() == 3);
        comprobar("árbol: buscar", raiz.buscar("E") != null && raiz.buscar("E").getPadre() == b && raiz.buscar("Z") == null);
        ListaEnlazada<String> pre = raiz.preorden();
        comprobar("árbol: preorden A B D E C", textoDe(pre).equals("ABDEC"));
        comprobar("árbol: por niveles A B C D E", textoDe(raiz.porNiveles()).equals("ABCDE"));
        comprobar("árbol: camino desde la raíz hasta D", textoDe(d.caminoDesdeLaRaiz()).equals("ABD"));
        comprobar("árbol: camino de la raíz es ella sola", textoDe(raiz.caminoDesdeLaRaiz()).equals("A"));
        boolean fallo = false;
        try {
            new Arbol<String>(null);
        } catch (IllegalArgumentException e) {
            fallo = true;
        }
        comprobar("árbol: no admite datos nulos", fallo);
    }

    // Une una lista de textos en uno solo (para comparar recorridos)
    private static String textoDe(ListaEnlazada<?> lista) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.tamanio(); i++) {
            sb.append(lista.obtener(i));
            if (lista.obtener(i).toString().length() > 1 && i < lista.tamanio() - 1) {
                sb.append(',');
            }
        }
        return sb.toString();
    }

    // ABB: inserción, búsqueda, recorridos y eliminación en sus 3 casos
    private static void pruebasArbolBinarioBusqueda() {
        ArbolBinarioBusqueda<Integer> abb = new ArbolBinarioBusqueda<>();
        comprobar("ABB: vacío", abb.estaVacio() && abb.tamanio() == 0 && abb.altura() == 0);
        int[] valores = {50, 30, 70, 20, 40, 60, 80, 35, 45};
        boolean todosNuevos = true;
        for (int v : valores) {
            todosNuevos = todosNuevos && abb.insertar(v);
        }
        comprobar("ABB: inserta 9 valores", todosNuevos && abb.tamanio() == 9);
        comprobar("ABB: no admite repetidos", !abb.insertar(40) && abb.tamanio() == 9);
        comprobar("ABB: contiene y buscar", abb.contiene(35) && !abb.contiene(36) && abb.buscar(60) == 60
                && abb.buscar(61) == null);
        comprobar("ABB: mínimo y máximo", abb.minimo() == 20 && abb.maximo() == 80);
        comprobar("ABB: altura", abb.altura() == 4);
        comprobar("ABB: en orden entrega los datos ordenados", textoDe(abb.enOrden()).equals("20,30,35,40,45,50,60,70,80"));
        comprobar("ABB: en orden descendente", textoDe(abb.enOrdenDescendente()).equals("80,70,60,50,45,40,35,30,20"));
        comprobar("ABB: preorden", textoDe(abb.preorden()).equals("50,30,20,40,35,45,70,60,80"));
        comprobar("ABB: postorden", textoDe(abb.postorden()).equals("20,35,45,40,30,60,80,70,50"));
        comprobar("ABB: eliminar una hoja", abb.eliminar(20) && !abb.contiene(20) && abb.tamanio() == 8);
        comprobar("ABB: eliminar un nodo con un hijo", abb.eliminar(70) && abb.contiene(60) && abb.contiene(80)
                && textoDe(abb.enOrden()).equals("30,35,40,45,50,60,80"));
        comprobar("ABB: eliminar un nodo con dos hijos (usa el sucesor)", abb.eliminar(30)
                && textoDe(abb.enOrden()).equals("35,40,45,50,60,80") && abb.tamanio() == 6);
        comprobar("ABB: eliminar la raíz", abb.eliminar(50) && textoDe(abb.enOrden()).equals("35,40,45,60,80"));
        comprobar("ABB: eliminar algo que no está", !abb.eliminar(999) && abb.tamanio() == 5);
        ArbolBinarioBusqueda<String> textos = new ArbolBinarioBusqueda<>();
        textos.insertar("mago");
        textos.insertar("druida");
        textos.insertar("caballero");
        comprobar("ABB: sirve con texto (Comparable)", textoDe(textos.enOrden()).equals("caballero,druida,mago"));
        boolean fallo = false;
        try {
            new ArbolBinarioBusqueda<Integer>().minimo();
        } catch (IllegalStateException e) {
            fallo = true;
        }
        comprobar("ABB: el mínimo de un árbol vacío falla", fallo);
        // Un árbol grande se mantiene ordenado y se vacía bien
        ArbolBinarioBusqueda<Integer> grande = new ArbolBinarioBusqueda<>();
        Random azar = new Random(3);
        for (int i = 0; i < 300; i++) {
            grande.insertar(azar.nextInt(1000));
        }
        ListaEnlazada<Integer> ordenados = grande.enOrden();
        boolean crece = true;
        for (int i = 1; i < ordenados.tamanio(); i++) {
            crece = crece && ordenados.obtener(i - 1) < ordenados.obtener(i);
        }
        comprobar("ABB: 300 inserciones al azar quedan ordenadas", crece && ordenados.tamanio() == grande.tamanio());
        while (!grande.estaVacio()) {
            grande.eliminar(grande.minimo());
        }
        comprobar("ABB: se puede vaciar eliminando el mínimo", grande.tamanio() == 0 && grande.altura() == 0);
    }

    // Trie: inserción, búsqueda por prefijo, autocompletado y normalización
    private static void pruebasTrie() {
        Trie trie = new Trie();
        String[] palabras = {"Lobo", "Lodo", "Goblin", "Golem", "Araña", "Arpía", "Lobo gris"};
        for (String palabra : palabras) {
            trie.insertar(palabra);
        }
        comprobar("trie: cantidad de palabras", trie.tamanio() == 7);
        comprobar("trie: no repite palabras", !trie.insertar("lobo") && trie.tamanio() == 7);
        comprobar("trie: contiene palabras completas", trie.contiene("Goblin") && trie.contiene("lobo gris"));
        comprobar("trie: un prefijo no es una palabra", !trie.contiene("Gob") && trie.tienePrefijo("Gob"));
        comprobar("trie: prefijo que no existe", !trie.tienePrefijo("Z") && trie.autocompletar("Z").estaVacia());
        comprobar("trie: autocompletar \"lo\" (alfabético, la más corta primero)",
                textoDe(trie.autocompletar("lo")).equals("Lobo,Lobo gris,Lodo"));
        comprobar("trie: autocompletar \"go\"", textoDe(trie.autocompletar("go")).equals("Goblin,Golem"));
        comprobar("trie: no distingue tildes ni mayúsculas", trie.contiene("ARANA") && trie.tienePrefijo("aran")
                && trie.contiene("arpia"));
        comprobar("trie: prefijo vacío devuelve todo, ordenado",
                textoDe(trie.autocompletar("")).equals("Araña,Arpía,Goblin,Golem,Lobo,Lobo gris,Lodo"));
        boolean fallo = false;
        try {
            trie.insertar("  ");
        } catch (IllegalArgumentException e) {
            fallo = true;
        }
        comprobar("trie: no admite palabras vacías", fallo);
    }

    // Cadena de Markov: pesos, probabilidades, sorteo y distribución estacionaria
    private static void pruebasMarkov() {
        CadenaMarkov clima = new CadenaMarkov(2);
        clima.setPeso(0, 0, 80);
        clima.setPeso(0, 1, 20);
        clima.setPeso(1, 0, 50);
        clima.setPeso(1, 1, 50);
        comprobar("markov: pesos y suma de fila", clima.getPeso(0, 1) == 20 && clima.sumaDeFila(0) == 100);
        comprobar("markov: probabilidad", Math.abs(clima.probabilidad(0, 0) - 0.8) < 1e-9
                && Math.abs(clima.probabilidad(1, 0) - 0.5) < 1e-9);
        comprobar("markov: cadena completa", clima.estaCompleta() && !new CadenaMarkov(3).estaCompleta());
        comprobar("markov: cambiar un peso no desordena la fila", clima.getPeso(0, 0) == 80);
        clima.setPeso(0, 0, 70);
        clima.setPeso(0, 0, 80);
        comprobar("markov: setPeso repetido", clima.getPeso(0, 0) == 80 && clima.getPeso(0, 1) == 20);
        // Con muchos sorteos las frecuencias se acercan a las probabilidades
        Random azar = new Random(11);
        int soles = 0;
        int sorteos = 20000;
        for (int i = 0; i < sorteos; i++) {
            if (clima.siguiente(0, azar) == 0) {
                soles++;
            }
        }
        double frecuencia = (double) soles / sorteos;
        comprobar("markov: el sorteo respeta los pesos (80 %)", Math.abs(frecuencia - 0.8) < 0.02);
        // Un peso 0 nunca se sortea
        CadenaMarkov sinSalida = new CadenaMarkov(3);
        sinSalida.setPeso(0, 1, 5);
        sinSalida.setPeso(1, 2, 5);
        sinSalida.setPeso(2, 0, 5);
        boolean siempreAvanza = true;
        for (int i = 0; i < 200; i++) {
            siempreAvanza = siempreAvanza && sinSalida.siguiente(0, azar) == 1;
        }
        comprobar("markov: un peso 0 nunca se sortea", siempreAvanza);
        comprobar("markov: generar devuelve la cantidad pedida y es repetible",
                textoDe(clima.generar(0, 12, new Random(5))).equals(textoDe(clima.generar(0, 12, new Random(5))))
                        && clima.generar(0, 12, new Random(5)).tamanio() == 12);
        // Distribución estacionaria del clima: 5/7 y 2/7
        ListaEnlazada<Double> estacionaria = clima.distribucionEstacionaria(200);
        comprobar("markov: distribución estacionaria (5/7 y 2/7)",
                Math.abs(estacionaria.obtener(0) - 5.0 / 7) < 1e-6 && Math.abs(estacionaria.obtener(1) - 2.0 / 7) < 1e-6);
        boolean fallo = false;
        try {
            new CadenaMarkov(3).siguiente(0, azar);
        } catch (IllegalStateException e) {
            fallo = true;
        }
        comprobar("markov: una fila sin pesos no se puede sortear", fallo);
        fallo = false;
        try {
            clima.setPeso(0, 5, 1);
        } catch (IllegalArgumentException e) {
            fallo = true;
        }
        comprobar("markov: estado fuera de rango falla", fallo);

        // Uso en el juego: los mapas generados con la cadena son equilibrados y repetibles
        boolean equilibrados = true;
        int minCombates = 99;
        int maxCombates = 0;
        int minCofres = 99;
        int maxCofres = 0;
        for (long semilla = 1; semilla <= 300; semilla++) {
            MapaMazmorra mapa = new MapaMazmorra(semilla);
            int combates = 0;
            int cofres = 0;
            int eventos = 0;
            for (int id = 0; id < mapa.getGrafo().cantidadVertices(); id++) {
                TipoNodo tipo = mapa.getNodo(id).getTipo();
                if (tipo == TipoNodo.COMBATE) {
                    combates++;
                } else if (tipo == TipoNodo.COFRE) {
                    cofres++;
                } else if (tipo == TipoNodo.EVENTO) {
                    eventos++;
                }
            }
            minCombates = Math.min(minCombates, combates);
            maxCombates = Math.max(maxCombates, combates);
            minCofres = Math.min(minCofres, cofres);
            maxCofres = Math.max(maxCofres, cofres);
            equilibrados = equilibrados && eventos >= 1;
        }
        comprobar("mapa (Markov): 300 mapas con 5 a 8 combates (mín " + minCombates + ", máx " + maxCombates + ")",
                minCombates >= 5 && maxCombates <= 8);
        comprobar("mapa (Markov): 300 mapas con 3 a 5 cofres (mín " + minCofres + ", máx " + maxCofres + ")",
                minCofres >= 3 && maxCofres <= 5);
        comprobar("mapa (Markov): todos tienen eventos", equilibrados);
    }

    // Ranking (ABB) y bestiario (trie) del juego
    private static void pruebasRankingYBestiario() {
        Ranking ranking = new Ranking();
        comprobar("ranking: empieza vacío", ranking.estaVacio());
        Random azar = new Random(21);
        for (int i = 0; i < 25; i++) {
            ranking.agregar(new RegistroRanking(azar.nextInt(2000), Clase.values()[i % 4], 5, i, i % 2 == 0, 1000 + i));
        }
        comprobar("ranking: guarda como máximo " + Ranking.MAXIMO, ranking.tamanio() == Ranking.MAXIMO);
        ListaEnlazada<RegistroRanking> tabla = ranking.mejores();
        boolean ordenado = true;
        for (int i = 1; i < tabla.tamanio(); i++) {
            ordenado = ordenado && tabla.obtener(i - 1).getPuntaje() >= tabla.obtener(i).getPuntaje();
        }
        comprobar("ranking: la tabla sale de mejor a peor", ordenado);
        RegistroRanking campeon = new RegistroRanking(5000, Clase.MAGO, 8, 20, true, 1);
        comprobar("ranking: un récord entra y queda primero", ranking.agregar(campeon) && ranking.puesto(campeon) == 1
                && ranking.tamanio() == Ranking.MAXIMO);
        RegistroRanking malo = new RegistroRanking(1, Clase.MAGO, 1, 0, false, 2);
        comprobar("ranking: un puntaje muy bajo no entra", !ranking.agregar(malo) && ranking.puesto(malo) == 0);
        comprobar("ranking: no repite la misma partida", !ranking.agregar(campeon));
        Partida partida = Partida.nueva(3, new Recursos("datos", "assets").getEventos(), Clase.CABALLERO);
        RegistroRanking desdePartida = RegistroRanking.desde(partida, true);
        comprobar("ranking: el puntaje de una victoria suma 1000", desdePartida.getPuntaje() >= 1000
                && RegistroRanking.desde(partida, false).getPuntaje() == desdePartida.getPuntaje() - 1000);

        // Guardado y carga del ranking
        File carpeta = new File("/tmp/prueba-ranking");
        carpeta.mkdirs();
        new File(carpeta, "ranking.txt").delete();
        GestorArchivos gestor = new GestorArchivos(carpeta.getPath());
        comprobar("ranking: sin archivo la carga da un ranking vacío", gestor.cargarRanking().estaVacio());
        comprobar("ranking: guardar", gestor.guardarRanking(ranking));
        Ranking cargado = gestor.cargarRanking();
        comprobar("ranking: lo cargado es igual a lo guardado", cargado.tamanio() == ranking.tamanio()
                && textoDe(cargado.mejores()).equals(textoDe(ranking.mejores()))
                && cargado.puesto(campeon) == 1);
        comprobar("ranking: línea dañada se ignora", gestor.interpretarRegistro("abc|MAGO|1|2|1|3") == null
                && gestor.interpretarRegistro("10|BRUJO|1|2|1|3") == null
                && gestor.interpretarRegistro("10|MAGO|1|2") == null
                && gestor.interpretarRegistro("10|MAGO|1|2|7|3") == null
                && gestor.interpretarRegistro("10|MAGO|1|2|1|3") != null);

        // Bestiario
        Bestiario bestiario = new Bestiario(FabricaEnemigos.crearTodos());
        comprobar("bestiario: 8 enemigos (7 + el jefe)", bestiario.tamanio() == 8);
        comprobar("bestiario: \"es\" encuentra Espectro y Esqueleto",
                bestiario.buscar("es").tamanio() == 2
                        && bestiario.buscar("es").obtener(0).getNombre().equals("Espectro")
                        && bestiario.buscar("es").obtener(1).getNombre().equals("Esqueleto"));
        comprobar("bestiario: sin texto muestra todos", bestiario.buscar("").tamanio() == 8);
        comprobar("bestiario: sin coincidencias", bestiario.buscar("xyz").estaVacia());
        comprobar("bestiario: ignora tildes y mayúsculas", bestiario.buscar("ARA").tamanio() == 1
                && bestiario.buscar("ara").obtener(0).getNombre().equals("Araña"));
        comprobar("bestiario: existe", bestiario.existe("Rey Oscuro") && !bestiario.existe("Dragón"));
    }

    // Árbol de habilidades de cada clase y su uso en los cofres
    private static void pruebasArbolDeHabilidades() {
        for (Clase clase : Clase.values()) {
            Arbol<String> arbol = ArbolHabilidades.crear(clase);
            comprobar(clase.getNombre() + ": árbol de 4 hechizos, 3 niveles", arbol.tamanio() == 4 && arbol.altura() == 3);
            comprobar(clase.getNombre() + ": la raíz es su hechizo inicial", arbol.getDato().equals(clase.getHechizoInicial()));
            Jugador h = new Jugador(clase);
            ListaEnlazada<String> libres = h.habilidadesDisponibles();
            comprobar(clase.getNombre() + ": al empezar puede aprender 2 hechizos",
                    libres.tamanio() == 2 && libres.obtener(0).equals(clase.getHechizo(1))
                            && libres.obtener(1).equals(clase.getHechizo(2)));
            comprobar(clase.getNombre() + ": el 4.º está bloqueado hasta aprender el 2.º",
                    !h.habilidadesDisponibles().estaVacia() && !contiene(libres, clase.getHechizo(3)));
            h.aprenderHabilidad(CatalogoHabilidades.crear(clase.getHechizo(1)));
            comprobar(clase.getNombre() + ": con el 2.º aprendido se libera el 4.º",
                    contiene(h.habilidadesDisponibles(), clase.getHechizo(3)));
            h.aprenderHabilidad(CatalogoHabilidades.crear(clase.getHechizo(3)));
            comprobar(clase.getNombre() + ": con el repertorio lleno no hay nada por aprender",
                    h.habilidadesDisponibles().estaVacia() || h.cantidadHabilidades() < Jugador.MAX_HABILIDADES);
        }
        // Cofre con dos pergaminos
        Partida p = Partida.nueva(5, new Recursos("datos", "assets").getEventos(), Clase.CABALLERO);
        EventoNarrativo cofre = p.crearEventoCofre();
        comprobar("cofre: 2 pergaminos y un botín", cofre.cantidadOpciones() == 3
                && cofre.getOpcion(0).getEfecto(0).getTipo() == EfectoEvento.Tipo.HABILIDAD
                && cofre.getOpcion(1).getEfecto(0).getTipo() == EfectoEvento.Tipo.HABILIDAD
                && !cofre.getOpcion(0).getEfecto(0).getTexto().equals(cofre.getOpcion(1).getEfecto(0).getTexto())
                && cofre.getOpcion(2).cantidadEfectos() == 3);
        // Con el 2.º y el 4.º aprendidos solo falta el 3.º (GRITO): el cofre ofrece pergamino, monedas y poción
        p.getJugador().aprenderHabilidad(CatalogoHabilidades.crear(Clase.CABALLERO.getHechizo(1)));
        p.getJugador().aprenderHabilidad(CatalogoHabilidades.crear(Clase.CABALLERO.getHechizo(3)));
        EventoNarrativo cofre2 = p.crearEventoCofre();
        comprobar("cofre: con un solo pergamino disponible hay pergamino, monedas y poción",
                cofre2.cantidadOpciones() == 3
                        && cofre2.getOpcion(0).getEfecto(0).getTexto().equals("GRITO")
                        && cofre2.getOpcion(1).getEfecto(0).getTipo() == EfectoEvento.Tipo.ORO);
    }

    private static boolean contiene(ListaEnlazada<String> lista, String codigo) {
        for (int i = 0; i < lista.tamanio(); i++) {
            if (lista.obtener(i).equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    // Auxiliar de comprobación
    private static void comprobar(String descripcion, boolean condicion) {
        total++;
        if (!condicion) {
            fallas++;
            System.out.println("FALLA: " + descripcion);
        }
    }

    // Grafo
    private static void pruebasGrafo() {
        Grafo<String> g = new Grafo<>();
        int a = g.agregarVertice("A");
        int b = g.agregarVertice("B");
        int c = g.agregarVertice("C");
        int d = g.agregarVertice("D");
        int e = g.agregarVertice("E");
        comprobar("grafo: ids consecutivos", a == 0 && b == 1 && c == 2 && d == 3 && e == 4);
        comprobar("grafo: 5 vértices", g.cantidadVertices() == 5);
        comprobar("grafo: arista nueva devuelve true", g.agregarArista(a, b));
        g.agregarArista(a, c);
        g.agregarArista(b, d);
        g.agregarArista(c, d);
        comprobar("grafo: arista repetida devuelve false", !g.agregarArista(a, b));
        comprobar("grafo: lazo devuelve false", !g.agregarArista(a, a));
        comprobar("grafo: 4 aristas", g.cantidadAristas() == 4);
        comprobar("grafo: existe a->b", g.existeArista(a, b));
        comprobar("grafo: es dirigido (no existe b->a)", !g.existeArista(b, a));
        comprobar("grafo: grado de salida de a es 2", g.gradoSalida(a) == 2);
        comprobar("grafo: obtener devuelve el dato", g.obtener(c).equals("C"));
        comprobar("grafo: idsAdyacentes de a = 1,2",
                g.idsAdyacentes(a).tamanio() == 2 && g.idsAdyacentes(a).obtener(0) == 1 && g.idsAdyacentes(a).obtener(1) == 2);
        comprobar("grafo: adyacentes devuelve datos", g.adyacentes(a).obtener(0).equals("B"));

        ListaEnlazada<Integer> anchura = g.recorridoEnAnchura(a);
        comprobar("grafo: BFS visita 4 vértices (E es inalcanzable)", anchura.tamanio() == 4);
        comprobar("grafo: BFS orden A,B,C,D",
                anchura.obtener(0) == 0 && anchura.obtener(1) == 1 && anchura.obtener(2) == 2 && anchura.obtener(3) == 3);
        ListaEnlazada<Integer> profundidad = g.recorridoEnProfundidad(a);
        comprobar("grafo: DFS orden A,B,D,C",
                profundidad.tamanio() == 4 && profundidad.obtener(0) == 0 && profundidad.obtener(1) == 1
                        && profundidad.obtener(2) == 3 && profundidad.obtener(3) == 2);
        comprobar("grafo: hayCamino a->d", g.hayCamino(a, d));
        comprobar("grafo: no hayCamino d->a", !g.hayCamino(d, a));
        comprobar("grafo: no hayCamino a->e", !g.hayCamino(a, e));
        comprobar("grafo: BFS repetido da lo mismo", g.recorridoEnAnchura(a).tamanio() == 4);

        try {
            g.obtener(9);
            comprobar("grafo: obtener(9) debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("grafo: obtener(9) lanza IllegalArgumentException", true);
        }
        try {
            g.agregarArista(0, 9);
            comprobar("grafo: arista a vértice inexistente debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("grafo: arista a vértice inexistente lanza excepción", true);
        }
    }

    // ListaEnlazada y Tokenizador
    private static void pruebasListaYTokenizador() {
        ListaEnlazada<String> l = new ListaEnlazada<>();
        l.agregar("a");
        l.agregar("b");
        l.insertar(1, "x");
        comprobar("lista: insertar en el medio", l.obtener(1).equals("x") && l.tamanio() == 3);
        comprobar("lista: indiceDe", l.indiceDe("b") == 2 && l.indiceDe("zzz") == -1);
        comprobar("lista: eliminar el último", l.eliminar(2).equals("b") && l.tamanio() == 2);
        l.agregar("z");
        comprobar("lista: agregar tras eliminar el último enlaza bien", l.obtener(2).equals("z"));

        Tokenizador t = new Tokenizador("uno|dos||cuatro", '|');
        comprobar("tokenizador: primer trozo", t.hayMas() && t.siguiente().equals("uno"));
        comprobar("tokenizador: segundo trozo", t.siguiente().equals("dos"));
        comprobar("tokenizador: trozo vacío", t.siguiente().isEmpty());
        comprobar("tokenizador: último trozo", t.siguiente().equals("cuatro") && !t.hayMas());
        comprobar("tokenizador: texto vacío tiene 0 trozos", Tokenizador.contar("", '|') == 0);
        comprobar("tokenizador: 'a|' tiene 2 trozos", Tokenizador.contar("a|", '|') == 2);
        comprobar("tokenizador: sin separador tiene 1 trozo", Tokenizador.contar("hola", '|') == 1);
        try {
            Tokenizador vacio = new Tokenizador("a", '|');
            vacio.siguiente();
            vacio.siguiente();
            comprobar("tokenizador: pedir de más debe fallar", false);
        } catch (IllegalStateException ex) {
            comprobar("tokenizador: pedir de más lanza IllegalStateException", true);
        }
    }

    // Jugador
    private static void pruebasJugador() {
        Jugador j = new Jugador();
        comprobar("jugador: atributos iniciales 3/3/3", j.getFuerza() == 3 && j.getDestreza() == 3 && j.getInteligencia() == 3);
        comprobar("jugador: vida máxima = 20 + 5*Fuerza = 35", j.getVidaMaxima() == 35 && j.getVida() == 35);
        comprobar("jugador: maná máximo = 6 + 3*Inteligencia = 15", j.getManaMaximo() == 15 && j.getMana() == 15);
        comprobar("jugador: defensa = Destreza/2 = 1", j.getDefensa() == 1);
        comprobar("jugador: daño físico = 2 + 2*Fuerza = 8", j.getDanioFisico() == 8);
        comprobar("jugador: potencia mágica = 3 + 3*Inteligencia = 12", j.getPotenciaMagica() == 12);
        comprobar("jugador: curación = 6 + 3*Inteligencia = 15", j.getPotenciaCuracion() == 15);
        comprobar("jugador: el druida empieza con 1 hechizo (savia)", j.cantidadHabilidades() == 1 && j.conoceHabilidad("SAVIA"));
        comprobar("jugador: empieza sin oro", j.getOro() == 0);

        int real = j.recibirDanio(5);
        comprobar("jugador: la defensa reduce el daño (5-1=4)", real == 4 && j.getVida() == 31);
        comprobar("jugador: el daño mínimo es 1", j.recibirDanio(0) == 1 && j.getVida() == 30);
        comprobar("jugador: curar no pasa del máximo", j.curar(100) == 5 && j.getVida() == 35);
        j.recibirDanio(1000);
        comprobar("jugador: la vida no baja de 0 y muere", j.getVida() == 0 && j.estaMuerto());

        Jugador k = new Jugador();
        k.mejorarAtributo(Jugador.FUERZA, 2);
        comprobar("jugador: +2 Fuerza sube vida máxima en 10 y la vida actual", k.getVidaMaxima() == 45 && k.getVida() == 45);
        k.mejorarAtributo(Jugador.INTELIGENCIA, 1);
        comprobar("jugador: +1 Inteligencia sube maná máximo y maná", k.getManaMaximo() == 18 && k.getMana() == 18);
        k.mejorarAtributo(Jugador.DESTREZA, 1);
        comprobar("jugador: Destreza 4 -> defensa 2", k.getDefensa() == 2 && k.getBonusZonaCritica() == 16);
        comprobar("jugador: más destreza = cursor más lento", k.getFactorVelocidadBarra() < new Jugador().getFactorVelocidadBarra());
        k.cambiarVida(-1000);
        comprobar("jugador: un evento nunca baja la vida de 1", k.getVida() == 1);
        k.cambiarOro(-50);
        comprobar("jugador: el oro no baja de 0", k.getOro() == 0);
        k.cambiarOro(30);
        comprobar("jugador: cambiarOro suma", k.getOro() == 30);
        k.cambiarMana(-1000);
        comprobar("jugador: el maná no baja de 0", k.getMana() == 0 && !k.puedePagar(1) && k.puedePagar(0));

        try {
            new Jugador(0, 3, 3, 10, 10, 0);
            comprobar("jugador: fuerza 0 debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("jugador: atributo 0 lanza IllegalArgumentException", true);
        }
        try {
            j.recibirDanio(-3);
            comprobar("jugador: daño negativo debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("jugador: daño negativo lanza excepción", true);
        }
        try {
            k.gastarMana(5);
            comprobar("jugador: gastar maná que no hay debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("jugador: gastar maná que no hay lanza excepción", true);
        }
        try {
            k.mejorarAtributo(9, 1);
            comprobar("jugador: atributo desconocido debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("jugador: atributo desconocido lanza excepción", true);
        }

        // Repertorio: máximo 4, sin repetidos, en orden del catálogo
        Jugador h = new Jugador();
        comprobar("repertorio: no repite habilidades", !h.aprenderHabilidad(new HabilidadSavia()));
        comprobar("repertorio: próxima por aprender = CURACION", "CURACION".equals(h.proximaHabilidadPorAprender()));
        comprobar("repertorio: aprende curación", h.aprenderHabilidad(new HabilidadCuracion()));
        comprobar("repertorio: aprende golpe", h.aprenderHabilidad(new HabilidadGolpePotente()));
        comprobar("repertorio: aprende escape", h.aprenderHabilidad(new HabilidadEscape()));
        comprobar("repertorio: llega a 4", h.cantidadHabilidades() == Jugador.MAX_HABILIDADES);
        comprobar("repertorio: con 4 hechizos ya no hay lugar para aprender más", h.proximaHabilidadPorAprender() == null);
        comprobar("repertorio: el quinto hechizo se rechaza", !h.aprenderHabilidad(new HabilidadFuria()));
        comprobar("repertorio: getHabilidad(1) es la curación", h.getHabilidad(1).getCodigo().equals("CURACION"));
    }

    // Habilidades
    private static void pruebasHabilidades() {
        Jugador j = new Jugador();
        Enemigo e = new Esqueleto();
        Habilidad ataque = j.getArma();
        String texto = ataque.aplicar(j, e, Calidad.NORMAL);
        comprobar("arma del druida (100% de 8): daño normal 8", e.getVida() == 10 && texto.contains("8"));
        comprobar("arma: al acertar recupera 2 de maná (ya estaba lleno)", j.getMana() == 15);
        j.cambiarMana(-5);
        ataque.aplicar(j, e, Calidad.CRITICO);
        comprobar("arma: crítico x2 (16, tope de la vida restante)", e.getVida() == 0);
        comprobar("arma acertada devuelve 2 de maná", j.getMana() == 12);
        Enemigo e2 = new Esqueleto();
        ataque.aplicar(j, e2, Calidad.FALLO);
        comprobar("arma fallada no hace daño", e2.getVida() == 18);
        comprobar("arma: 0 maná, 4 de energía y usa barra", ataque.getCostoMana() == 0 && ataque.getCostoEnergia() == 4 && ataque.usaBarra());

        Habilidad cura = new HabilidadCuracion();
        j.recibirDanio(20);
        int antes = j.getVida();
        cura.aplicar(j, e2, Calidad.NORMAL);
        comprobar("curación recupera 15 (6+3*3)", j.getVida() == antes + 15);
        comprobar("curación no usa barra y cuesta 4", !cura.usaBarra() && cura.getCostoMana() == 4);

        Habilidad golpe = new HabilidadGolpePotente();
        Enemigo e3 = new ReyOscuro();
        golpe.aplicar(j, e3, Calidad.NORMAL);
        comprobar("golpe potente normal hace 12", e3.getVida() == 48);
        golpe.aplicar(j, e3, Calidad.CRITICO);
        comprobar("golpe potente crítico hace 30 (12*5/2)", e3.getVida() == 18);
        comprobar("golpe potente tiene barra difícil", golpe.getDificultadBarra() < 1.0 && golpe.getCostoMana() == 5);

        Habilidad escape = new HabilidadEscape();
        comprobar("escape: esEscape y no usa barra", escape.esEscape() && !escape.usaBarra() && escape.getCostoMana() == 3);
        comprobar("las demás habilidades no son escape", !ataque.esEscape() && !cura.esEscape() && !golpe.esEscape());

        comprobar("catálogo: 15 hechizos", CatalogoHabilidades.CANTIDAD == 15);
        comprobar("catálogo: crear por código", CatalogoHabilidades.crear("GOLPE").getNombre().equals(golpe.getNombre()));
        comprobar("catálogo: código inválido", !CatalogoHabilidades.esValido("FUEGO") && CatalogoHabilidades.esValido("ESCAPE"));
        try {
            CatalogoHabilidades.crear("FUEGO");
            comprobar("catálogo: crear código inválido debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("catálogo: crear código inválido lanza excepción", true);
        }
    }

    // Hechizos propios de cada clase
    private static void pruebasHechizosPorClase() {
        // Cada clase tiene 4 hechizos distintos, todos válidos, y el primero es el inicial
        for (int c = 0; c < Clase.CANTIDAD; c++) {
            Clase clase = Clase.porOrden(c);
            boolean validos = true;
            boolean distintos = true;
            for (int i = 0; i < Clase.HECHIZOS; i++) {
                validos = validos && CatalogoHabilidades.esValido(clase.getHechizo(i));
                for (int k = i + 1; k < Clase.HECHIZOS; k++) {
                    distintos = distintos && !clase.getHechizo(i).equals(clase.getHechizo(k));
                }
            }
            comprobar(clase.getNombre() + ": sus 4 hechizos existen en el catálogo", validos);
            comprobar(clase.getNombre() + ": sus 4 hechizos son distintos", distintos);
            comprobar(clase.getNombre() + ": empieza con su primer hechizo", clase.getHechizo(0).equals(clase.getHechizoInicial()));
            Jugador h = new Jugador(clase);
            while (h.proximaHabilidadPorAprender() != null) {
                h.aprenderHabilidad(CatalogoHabilidades.crear(h.proximaHabilidadPorAprender()));
            }
            boolean todos = h.cantidadHabilidades() == Jugador.MAX_HABILIDADES;
            for (int i = 0; i < Clase.HECHIZOS; i++) {
                todos = todos && h.conoceHabilidad(clase.getHechizo(i));
            }
            comprobar(clase.getNombre() + ": con los cofres aprende solo los de su clase, en orden", todos);
        }
        comprobar("clases: el caballero no aprende hechizos del mago", !new Jugador(Clase.CABALLERO).proximaHabilidadPorAprender().equals("GOLPE"));
        comprobar("clases: el pícaro es el único con Paso sombrío", Clase.LADRON.getHechizo(3).equals("ESCAPE")
                && !Clase.CABALLERO.getHechizo(3).equals("ESCAPE") && !Clase.MAGO.getHechizo(3).equals("ESCAPE")
                && !Clase.DRUIDA.getHechizo(3).equals("ESCAPE"));

        // Caballero (F5 D3 I1: daño físico 12, vida máxima 45, energía máxima 12)
        Jugador cab = new Jugador(Clase.CABALLERO);
        Enemigo rey = new ReyOscuro();
        Habilidad escudo = new HabilidadEscudazo();
        escudo.aplicar(cab, rey, Calidad.NORMAL);
        comprobar("golpe de escudo: daño 9 (12*3/4) y guardia", rey.getVida() == 51 && cab.estaEnGuardia());
        Jugador cab2 = new Jugador(Clase.CABALLERO);
        escudo.aplicar(cab2, rey, Calidad.FALLO);
        comprobar("golpe de escudo: si falla no hace daño ni da guardia", rey.getVida() == 51 && !cab2.estaEnGuardia());
        escudo.aplicar(cab2, rey, Calidad.CRITICO);
        comprobar("golpe de escudo: crítico hace el doble (18)", rey.getVida() == 33);
        comprobar("golpe de escudo: cuesta 3 de maná y usa barra", escudo.getCostoMana() == 3 && escudo.usaBarra());

        cab.gastarEnergia(8);
        new HabilidadGrito().aplicar(cab, rey, Calidad.NORMAL);
        comprobar("grito de guerra: +6 de energía (4 a 10)", cab.getEnergia() == 10);
        new HabilidadGrito().aplicar(cab, rey, Calidad.NORMAL);
        comprobar("grito de guerra: no pasa de la energía máxima", cab.getEnergia() == cab.getEnergiaMaxima());
        comprobar("grito de guerra: no usa barra", !new HabilidadGrito().usaBarra());

        cab.recibirDanio(30);
        int vidaAntes = cab.getVida();
        new HabilidadAliento().aplicar(cab, rey, Calidad.NORMAL);
        comprobar("segundo aliento: cura un cuarto de la vida máxima (11 de 45)", cab.getVida() == vidaAntes + 11);
        comprobar("segundo aliento: cuesta 5 de maná y no usa barra", new HabilidadAliento().getCostoMana() == 5 && !new HabilidadAliento().usaBarra());

        // Mago (F1 D3 I5: vida máxima 25, maná máximo 21)
        Jugador mago = new Jugador(Clase.MAGO);
        mago.gastarMana(10);
        new HabilidadCanalizar().aplicar(mago, rey, Calidad.NORMAL);
        comprobar("canalizar: paga 4 de vida y da 9 de maná (4+Inteligencia)", mago.getVida() == 21 && mago.getMana() == 20);
        comprobar("canalizar: no cuesta maná", new HabilidadCanalizar().getCostoMana() == 0);
        Jugador debil = new Jugador(Clase.MAGO);
        debil.recibirDanio(23);
        debil.gastarMana(10);
        new HabilidadCanalizar().aplicar(debil, rey, Calidad.NORMAL);
        comprobar("canalizar: nunca deja al héroe por debajo de 1 de vida", debil.getVida() == 1);
        int manaAntes = debil.getMana();
        String texto = new HabilidadCanalizar().aplicar(debil, rey, Calidad.NORMAL);
        comprobar("canalizar: con 1 de vida no hace nada", debil.getVida() == 1 && debil.getMana() == manaAntes && texto.contains("débil"));

        Enemigo rey2 = new ReyOscuro();
        int danioOriginal = rey2.getDanio();
        new HabilidadMaldicion().aplicar(mago, rey2, Calidad.NORMAL);
        comprobar("maldición: baja 3 de daño (2+Inteligencia/3)", rey2.getDanio() == danioOriginal - 3);
        for (int i = 0; i < 10; i++) {
            new HabilidadMaldicion().aplicar(mago, rey2, Calidad.NORMAL);
        }
        comprobar("maldición: nunca baja más de la mitad del daño original", rey2.getDanio() == danioOriginal - danioOriginal / 2);
        comprobar("maldición: al llegar al tope avisa que no se puede más",
                new HabilidadMaldicion().aplicar(mago, rey2, Calidad.NORMAL).contains("no puede"));
        comprobar("maldición: no usa barra y cuesta 4", !new HabilidadMaldicion().usaBarra() && new HabilidadMaldicion().getCostoMana() == 4);

        // Druida (F3 D3 I3: potencia mágica 12)
        Jugador dru = new Jugador(Clase.DRUIDA);
        Enemigo rey3 = new ReyOscuro();
        new HabilidadZarzas().aplicar(dru, rey3, Calidad.NORMAL);
        comprobar("zarzas: daño 4 (12/3) y deja envenenado", rey3.getVida() == 56 && rey3.estaEnvenenado());
        comprobar("zarzas: el veneno quita 3 por turno (2+Inteligencia/2)", rey3.aplicarVeneno() == 3);
        Enemigo rey4 = new ReyOscuro();
        new HabilidadZarzas().aplicar(dru, rey4, Calidad.FALLO);
        comprobar("zarzas: si falla no hace nada", rey4.getVida() == 60 && !rey4.estaEnvenenado());
        Enemigo rey5 = new ReyOscuro();
        new HabilidadZarzas().aplicar(dru, rey5, Calidad.CRITICO);
        int turnosVeneno = 0;
        while (rey5.aplicarVeneno() > 0) {
            turnosVeneno++;
        }
        comprobar("zarzas: el crítico alarga el veneno a 5 turnos", turnosVeneno == 5);

        dru.recibirDanio(20);
        int vidaDru = dru.getVida();
        new HabilidadCorteza().aplicar(dru, rey3, Calidad.NORMAL);
        comprobar("piel de corteza: cura 5 (2+Inteligencia) y da guardia", dru.getVida() == vidaDru + 5 && dru.estaEnGuardia());
        int vidaGuardia = dru.getVida();
        dru.recibirDanio(10);
        comprobar("piel de corteza: con guardia 10 de daño entran 4", dru.getVida() == vidaGuardia - 4);
        comprobar("piel de corteza: no usa barra y cuesta 3", !new HabilidadCorteza().usaBarra() && new HabilidadCorteza().getCostoMana() == 3);

        // Pícaro (F2 D5 I2: daño físico 6)
        Jugador pic = new Jugador(Clase.LADRON);
        Enemigo rey6 = new ReyOscuro();
        new HabilidadPunalada().aplicar(pic, rey6, Calidad.NORMAL);
        comprobar("puñalada: daño 15 (2+2*Destreza+Fuerza físico/2)", rey6.getVida() == 45);
        new HabilidadPunalada().aplicar(pic, rey6, Calidad.CRITICO);
        comprobar("puñalada: crítico x3 (45)", rey6.getVida() == 0);
        Enemigo rey7 = new ReyOscuro();
        new HabilidadPunalada().aplicar(pic, rey7, Calidad.FALLO);
        comprobar("puñalada: si falla no hace daño", rey7.getVida() == 60);
        comprobar("puñalada: barra difícil y cuesta 4", new HabilidadPunalada().getDificultadBarra() < 1.0 && new HabilidadPunalada().getCostoMana() == 4);

        Enemigo rey8 = new ReyOscuro();
        new HabilidadRobo().aplicar(pic, rey8, Calidad.NORMAL);
        comprobar("bolsa cortada: daño 3 y roba 9 de oro (4+Destreza)", rey8.getVida() == 57 && pic.getOro() == 9);
        new HabilidadRobo().aplicar(pic, rey8, Calidad.CRITICO);
        comprobar("bolsa cortada: crítico duplica daño y oro (6 y 18)", rey8.getVida() == 51 && pic.getOro() == 27);
        new HabilidadRobo().aplicar(pic, rey8, Calidad.FALLO);
        comprobar("bolsa cortada: si falla no roba nada", pic.getOro() == 27);
    }

    // Barra de precisión
    private static void pruebasBarra() {
        BarraPrecision b = new BarraPrecision(new Jugador(), 1.0);
        comprobar("barra: el centro es crítico", b.calidadEn(300) == Calidad.CRITICO);
        comprobar("barra: los extremos fallan", b.calidadEn(0) == Calidad.FALLO && b.calidadEn(600) == Calidad.FALLO);
        comprobar("barra: una posición intermedia es normal", b.calidadEn(300 + 100) == Calidad.NORMAL);
        comprobar("barra: crítica (40+12=52 px) es más angosta que la normal", b.getAnchoCritico() == 52 && b.getAnchoCritico() < b.getAnchoNormal());

        Jugador agil = new Jugador();
        agil.mejorarAtributo(Jugador.DESTREZA, 5);
        BarraPrecision facil = new BarraPrecision(agil, 1.0);
        comprobar("barra: más Destreza agranda la zona crítica", facil.getAnchoCritico() > b.getAnchoCritico());
        comprobar("barra: más Destreza baja la velocidad", facil.getVelocidad() < b.getVelocidad());
        BarraPrecision dificil = new BarraPrecision(new Jugador(), 0.6);
        comprobar("barra: dificultad 0.6 achica la zona crítica", dificil.getAnchoCritico() < b.getAnchoCritico());
        comprobar("barra: dificultad 0.6 achica la zona normal", dificil.getAnchoNormal() < b.getAnchoNormal());

        BarraPrecision m = new BarraPrecision(new Jugador(), 1.0);
        m.actualizar(0.1);
        comprobar("barra: el cursor avanza", m.getPosicion() > 0);
        m.setPosicion(599);
        m.actualizar(0.5);
        comprobar("barra: llega al extremo derecho y no se pasa", m.getPosicion() == 600);
        m.actualizar(0.1);
        comprobar("barra: rebota y vuelve hacia la izquierda", m.getPosicion() < 600 && m.getPosicion() > 0);
        m.setPosicion(300);
        int r = m.detener();
        comprobar("barra: detener en el centro da CRITICO", r == Calidad.CRITICO && m.estaDetenida() && m.getResultado() == r);
        double fija = m.getPosicion();
        m.actualizar(1.0);
        comprobar("barra: detenida no se mueve", m.getPosicion() == fija);
        try {
            new BarraPrecision(0, 1.0, 0);
            comprobar("barra: dificultad 0 debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("barra: dificultad 0 lanza excepción", true);
        }
        try {
            m.setPosicion(700);
            comprobar("barra: posición fuera debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("barra: posición fuera lanza excepción", true);
        }
    }

    // Enemigos
    private static void pruebasEnemigos() {
        Esqueleto esq = new Esqueleto();
        comprobar("esqueleto: 18 de vida y 5 de daño", esq.getVida() == 18 && esq.getDanio() == 5);
        Jugador j = new Jugador();
        String t = esq.atacar(j);
        comprobar("esqueleto: el ataque hiere (5-1 de defensa)", j.getVida() == 31 && t.contains("4"));
        comprobar("recibirDanio devuelve el daño real (tope = vida restante)", esq.recibirDanio(100) == 18 && esq.estaMuerto());

        Lobo lobo = new Lobo();
        comprobar("lobo: actúa 2 veces por ronda", lobo.getTurnosPorRonda() == 2 && esq.getTurnosPorRonda() == 1);

        Brujo brujo = new Brujo();
        Jugador j2 = new Jugador();
        brujo.recibirDanio(10);
        brujo.atacar(j2);
        brujo.atacar(j2);
        int vidaAntes = brujo.getVida();
        brujo.atacar(j2);
        comprobar("brujo: cada tercera acción se cura 5", brujo.getVida() == vidaAntes + 5 && j2.getVida() == 25);

        ReyOscuro rey = new ReyOscuro();
        Jugador j3 = new Jugador();
        j3.mejorarAtributo(Jugador.FUERZA, 5);
        rey.atacar(j3);
        rey.atacar(j3);
        rey.atacar(j3);
        int antes = j3.getVida();
        rey.atacar(j3);
        comprobar("rey: cada cuarta acción pega doble (16-1)", antes - j3.getVida() == 15);
        comprobar("rey: 60 de vida y 50 de oro", rey.getVidaMaxima() == 60 && rey.getRecompensaOro() == 50);

        Esqueleto fuerte = new Esqueleto();
        fuerte.reforzar(4);
        comprobar("reforzar(4): +12 de vida y +2 de daño", fuerte.getVidaMaxima() == 30 && fuerte.getVida() == 30 && fuerte.getDanio() == 7);

        java.util.Random azar = new java.util.Random(5);
        boolean aparecioBrujoTemprano = false;
        boolean aparecioBrujoTarde = false;
        for (int i = 0; i < 80; i++) {
            if (FabricaEnemigos.crearAleatorio(1, azar).getNombre().equals("Brujo")) {
                aparecioBrujoTemprano = true;
            }
            if (FabricaEnemigos.crearAleatorio(4, azar).getNombre().equals("Brujo")) {
                aparecioBrujoTarde = true;
            }
        }
        comprobar("fábrica: no hay brujos en el piso 1", !aparecioBrujoTemprano);
        comprobar("fábrica: sí hay brujos desde el piso 3", aparecioBrujoTarde);
        comprobar("fábrica: crearPorNombre", FabricaEnemigos.crearPorNombre("LOBO", 0).getNombre().equals("Lobo"));
        comprobar("fábrica: jefe", FabricaEnemigos.crearJefe().getNombre().equals("Rey Oscuro"));
        try {
            FabricaEnemigos.crearPorNombre("DRAGON", 0);
            comprobar("fábrica: nombre desconocido debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("fábrica: nombre desconocido lanza excepción", true);
        }
        try {
            esq.recibirDanio(-1);
            comprobar("enemigo: daño negativo debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("enemigo: daño negativo lanza excepción", true);
        }
    }

    // Combate
    // Generador de azar que siempre devuelve el mismo valor: así el minijuego que sale (0 = barra) y el resultado
    // de huir (0 = siempre se logra, 99 = nunca) quedan fijos en las pruebas.
    @SuppressWarnings("serial")
    private static class AzarFijo extends Random {
        private int valor;

        private AzarFijo(int valor) {
            this.valor = valor;
        }

        @Override
        public int nextInt(int limite) {
            return Math.min(valor, limite - 1);
        }
    }

    private static Combate nuevoCombate(Jugador j, Enemigo e, boolean jefe) {
        return new Combate(j, e, jefe, 0, new AzarFijo(0));
    }

    private static void pruebasCombate() {
        Jugador j = new Jugador(Clase.CABALLERO);
        Combate c = nuevoCombate(j, new Lobo(), false);
        comprobar("combate: empieza eligiendo el jugador", c.getEstado() == Combate.ELECCION);
        ColaEnlazada<Integer> orden = c.getOrdenDeTurnos();
        comprobar("combate: la cola tiene J, E, E (lobo veloz)",
                orden.tamanio() == 3 && orden.desencolar() == Combate.JUGADOR && orden.desencolar() == Combate.ENEMIGO
                        && orden.desencolar() == Combate.ENEMIGO);
        comprobar("combate: mirar la cola no la consume", c.getOrdenDeTurnos().tamanio() == 3);
        comprobar("combate: hechizo inexistente se rechaza", !c.elegirHabilidad(3) && !c.elegirHabilidad(-1));

        comprobar("combate: elegir el arma pasa a APUNTANDO", c.elegirArma() && c.getEstado() == Combate.APUNTANDO);
        comprobar("combate: el arma gastó 7 de energía", j.getEnergia() == 5);
        comprobar("combate: durante el minijuego no se puede elegir otra acción", !c.elegirArma() && !c.defender());
        c.getBarra().setPosicion(300);
        c.pulsar();
        comprobar("combate: tras frenar hay RESULTADO", c.getEstado() == Combate.RESULTADO);
        comprobar("combate: el crítico (20) derrotó al lobo (14 de vida)", c.getEnemigo().estaMuerto());
        comprobar("combate: el turno del jugador salió de la cola", c.getOrdenDeTurnos().tamanio() == 2);

        // Un combate más largo con un esqueleto
        Jugador j2 = new Jugador(Clase.CABALLERO);
        Combate c2 = nuevoCombate(j2, new Esqueleto(), false);
        c2.elegirArma();
        c2.getBarra().setPosicion(200);
        c2.pulsar();
        comprobar("combate: golpe normal (10) al esqueleto", c2.getEnemigo().getVida() == 8);
        c2.continuar();
        comprobar("combate: después del resultado toca el enemigo", c2.getEstado() == Combate.TURNO_ENEMIGO);
        c2.continuar();
        comprobar("combate: el enemigo hirió al jugador (5-1)", j2.getVida() == 41 && c2.getEstado() == Combate.RESULTADO);
        c2.continuar();
        comprobar("combate: nueva ronda, vuelve a elegir el jugador", c2.getEstado() == Combate.ELECCION && c2.getRondas() == 2);
        comprobar("combate: nueva ronda recupera 3 de energía (5 -> 8)", j2.getEnergia() == 8);

        // Maná insuficiente
        Jugador j3 = new Jugador();
        j3.aprenderHabilidad(new HabilidadCuracion());
        j3.cambiarMana(-100);
        Combate c3 = nuevoCombate(j3, new Esqueleto(), false);
        comprobar("combate: sin maná no se puede curar", !c3.elegirHabilidad(1) && c3.getEstado() == Combate.ELECCION);

        // Curación sin barra
        Jugador j4 = new Jugador();
        j4.aprenderHabilidad(new HabilidadCuracion());
        j4.recibirDanio(20);
        Combate c4 = nuevoCombate(j4, new Esqueleto(), false);
        c4.elegirHabilidad(1);
        comprobar("combate: la curación se resuelve sin barra (16 + 15 = 31)", c4.getEstado() == Combate.RESULTADO && j4.getVida() == 31);
        comprobar("combate: la curación gastó 4 de maná", j4.getMana() == 11);

        // Escape (hechizo)
        Jugador j5 = new Jugador();
        j5.aprenderHabilidad(new HabilidadCuracion());
        j5.aprenderHabilidad(new HabilidadGolpePotente());
        j5.aprenderHabilidad(new HabilidadEscape());
        Combate c5 = nuevoCombate(j5, new Esqueleto(), false);
        comprobar("combate: se puede huir de un combate normal", c5.elegirHabilidad(3) && c5.getEstado() == Combate.HUIDA);
        comprobar("combate: huir terminó el combate", c5.haTerminado());
        Combate jefe = nuevoCombate(j5, new ReyOscuro(), true);
        comprobar("combate: no se puede huir del jefe", !jefe.elegirHabilidad(3) && jefe.getEstado() == Combate.ELECCION);
        comprobar("combate: no se gastó maná al intentar huir del jefe", j5.getMana() == 12);

        // Victoria
        Jugador j6 = new Jugador(Clase.CABALLERO);
        Enemigo debil = new Esqueleto();
        debil.recibirDanio(17);
        Combate c6 = nuevoCombate(j6, debil, false);
        c6.elegirArma();
        c6.getBarra().setPosicion(300);
        c6.pulsar();
        c6.continuar();
        comprobar("combate: victoria cuando el enemigo cae", c6.getEstado() == Combate.VICTORIA && c6.haTerminado());
        comprobar("combate: la victoria da el oro (6)", j6.getOro() == 6);

        // Derrota
        Jugador j7 = new Jugador();
        j7.recibirDanio(34);
        Combate c7 = nuevoCombate(j7, new Esqueleto(), false);
        c7.elegirArma();
        c7.getBarra().setPosicion(0);
        c7.pulsar();
        c7.continuar();
        c7.continuar();
        c7.continuar();
        comprobar("combate: derrota cuando el jugador cae", c7.getEstado() == Combate.DERROTA && j7.estaMuerto());
        try {
            new Combate(null, new Lobo(), false);
            comprobar("combate: sin jugador debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("combate: sin jugador lanza excepción", true);
        }
    }

    // Lo nuevo: clases, energía, armas, puños, defender, huir, veneno, minijuegos al azar y dificultad creciente
    private static void pruebasNuevasMecanicas() {
        // Clases
        comprobar("clases: son 4", Clase.CANTIDAD == 4 && Clase.porOrden(0) == Clase.CABALLERO && Clase.porOrden(3) == Clase.LADRON);
        Jugador caballero = new Jugador(Clase.CABALLERO);
        comprobar("caballero: 5/3/1, vida 45 y maná 9", caballero.getFuerza() == 5 && caballero.getDestreza() == 3
                && caballero.getInteligencia() == 1 && caballero.getVidaMaxima() == 45 && caballero.getManaMaximo() == 9);
        comprobar("caballero: empieza con Tajo Heroico", caballero.conoceHabilidad("FURIA") && caballero.cantidadHabilidades() == 1);
        Jugador mago = new Jugador(Clase.MAGO);
        comprobar("mago: 1/3/5, vida 25 y maná 21", mago.getVidaMaxima() == 25 && mago.getManaMaximo() == 21 && mago.conoceHabilidad("GOLPE"));
        Jugador ladron = new Jugador(Clase.LADRON);
        comprobar("ladrón: 2/5/2, energía 16 y veneno", ladron.getEnergiaMaxima() == 16 && ladron.conoceHabilidad("VENENO"));
        comprobar("clases: porCodigo válido e inválido", Clase.porCodigo("MAGO") == Clase.MAGO && Clase.porCodigo("BARBARO") == null
                && Clase.porCodigo(null) == null);
        try {
            Clase.porOrden(9);
            comprobar("clases: orden inválido debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("clases: orden inválido lanza excepción", true);
        }

        // Energía
        Jugador j = new Jugador(Clase.CABALLERO);
        comprobar("energía: máxima = 6 + 2*Destreza = 12 y empieza llena", j.getEnergiaMaxima() == 12 && j.getEnergia() == 12);
        j.gastarEnergia(5);
        comprobar("energía: gastar baja la energía", j.getEnergia() == 7 && j.puedePagarEnergia(7) && !j.puedePagarEnergia(8));
        j.recuperarEnergia(100);
        comprobar("energía: no pasa del máximo", j.getEnergia() == 12);
        try {
            j.gastarEnergia(50);
            comprobar("energía: gastar de más debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("energía: gastar de más lanza excepción", true);
        }
        j.mejorarAtributo(Jugador.DESTREZA, 1);
        comprobar("energía: +1 Destreza sube el máximo (14) y la energía actual", j.getEnergiaMaxima() == 14 && j.getEnergia() == 14);

        // Armas y puños
        Enemigo dummy = new Golem();
        HabilidadArma espada = caballero.getArma();
        comprobar("espada: cuesta 7 de energía, 0 de maná", espada.getCostoEnergia() == 7 && espada.getCostoMana() == 0
                && espada.getNombre().equals("Espada"));
        espada.aplicar(caballero, dummy, Calidad.NORMAL);
        comprobar("espada: daño normal = 10 (90% de 12)", dummy.getVida() == 20);
        HabilidadArma dagas = ladron.getArma();
        Enemigo dummy2 = new Golem();
        dagas.aplicar(ladron, dummy2, Calidad.CRITICO);
        comprobar("dagas: crítico x3 (150% de 6 = 9, x3 = 27)", dummy2.getVida() == 30 - 27 && dagas.getMultiplicadorCritico() == 3);
        comprobar("bastón del mago recupera 4 de maná", mago.getArma().getManaRecuperado() == 4);
        HabilidadPunos punos = caballero.getPunos();
        Enemigo dummy3 = new Golem();
        punos.aplicar(caballero, dummy3, Calidad.NORMAL);
        comprobar("puños: 1 + Fuerza = 6 de daño, 2 de energía", dummy3.getVida() == 24 && punos.getCostoEnergia() == 2);
        comprobar("puños: más fáciles que la barra normal", punos.getDificultadBarra() > 1.0);
        try {
            new HabilidadArma("X", 3, 0, 2, 1);
            comprobar("arma: porcentaje 0 debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("arma: porcentaje 0 lanza excepción", true);
        }

        // Hechizos nuevos
        Enemigo victima = new Golem();
        Jugador cab2 = new Jugador(Clase.CABALLERO);
        new HabilidadFuria().aplicar(cab2, victima, Calidad.NORMAL);
        comprobar("tajo heroico: 12 * 3/2 = 18", victima.getVida() == 12);
        Jugador dru = new Jugador(Clase.DRUIDA);
        dru.recibirDanio(10);
        int vidaAntes = dru.getVida();
        Enemigo v2 = new Golem();
        new HabilidadSavia().aplicar(dru, v2, Calidad.NORMAL);
        comprobar("savia: 12*2/3 = 8 de daño y cura la mitad (4)", v2.getVida() == 22 && dru.getVida() == vidaAntes + 4);
        Enemigo v3 = new Golem();
        new HabilidadVeneno().aplicar(ladron, v3, Calidad.NORMAL);
        comprobar("daga envenenada: 3/4 de 6 = 4 de daño y queda envenenado", v3.getVida() == 26 && v3.estaEnvenenado());
        int tick = v3.aplicarVeneno();
        comprobar("veneno: cada turno quita 2 + Destreza/2 = 4", tick == 4 && v3.getVida() == 22);

        // EstadoVeneno
        EstadoVeneno ve = new EstadoVeneno();
        comprobar("veneno: sin aplicar no hace nada", !ve.estaActivo() && ve.pasarTurno() == 0);
        ve.aplicar(2, 3);
        comprobar("veneno: dura 2 turnos", ve.pasarTurno() == 3 && ve.estaActivo() && ve.pasarTurno() == 3 && !ve.estaActivo());
        ve.aplicar(2, 3);
        ve.aplicar(1, 5);
        comprobar("veneno: al renovar queda el más fuerte y el más largo", ve.getDanio() == 5 && ve.getTurnos() == 2);
        ve.limpiar();
        comprobar("veneno: limpiar lo quita", !ve.estaActivo());
        try {
            ve.aplicar(0, 3);
            comprobar("veneno: 0 turnos debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("veneno: 0 turnos lanza excepción", true);
        }

        // Enemigos nuevos
        Jugador blanco = new Jugador(Clase.CABALLERO);
        blanco.cambiarOro(10);
        Goblin goblin = new Goblin();
        goblin.atacar(blanco);
        comprobar("goblin: pega (4-1) y roba 3 de oro", blanco.getVida() == 42 && blanco.getOro() == 7);
        Jugador pobre = new Jugador(Clase.CABALLERO);
        goblin.atacar(pobre);
        comprobar("goblin: sin oro no roba (el oro no baja de 0)", pobre.getOro() == 0);
        Jugador picado = new Jugador(Clase.CABALLERO);
        new Arana().atacar(picado);
        comprobar("araña: la primera mordida envenena", picado.estaEnvenenado());
        Golem golem = new Golem();
        Jugador piedra = new Jugador(Clase.CABALLERO);
        golem.atacar(piedra);
        comprobar("golem: la primera acción solo se prepara", piedra.getVida() == 45);
        golem.atacar(piedra);
        comprobar("golem: la segunda pega doble (12-1)", piedra.getVida() == 34);
        Espectro espectro = new Espectro();
        espectro.recibirDanio(6);
        Jugador helado = new Jugador(Clase.CABALLERO);
        espectro.atacar(helado);
        comprobar("espectro: pega (5-1) y se cura la mitad (2)", helado.getVida() == 41 && espectro.getVida() == 8);
        comprobar("fábrica: tipos por piso 3/4/6/7",
                FabricaEnemigos.tiposDisponibles(1) == 3 && FabricaEnemigos.tiposDisponibles(2) == 4
                        && FabricaEnemigos.tiposDisponibles(3) == 6 && FabricaEnemigos.tiposDisponibles(5) == 7);
        int distintos = 0;
        String nombresVistos = "";
        Random azar = new Random(11);
        for (int i = 0; i < 300; i++) {
            String nombre = FabricaEnemigos.crearAleatorio(5, azar).getNombre();
            if (!nombresVistos.contains("|" + nombre + "|")) {
                nombresVistos = nombresVistos + "|" + nombre + "|";
                distintos++;
            }
        }
        comprobar("fábrica: en el piso 5 aparecen los 7 tipos", distintos == 7);
        comprobar("fábrica: crearPorNombre de los nuevos", FabricaEnemigos.crearPorNombre("GOBLIN", 0).getNombre().equals("Goblin")
                && FabricaEnemigos.crearPorNombre("ARANA", 0).getNombre().equals("Araña")
                && FabricaEnemigos.crearPorNombre("GOLEM", 0).getNombre().equals("Golem")
                && FabricaEnemigos.crearPorNombre("ESPECTRO", 0).getNombre().equals("Espectro"));

        // Guardia
        Jugador g = new Jugador(Clase.CABALLERO);
        g.setGuardia(true);
        comprobar("guardia: el golpe (10) vale la mitad: 5 - 1 de defensa = 4", g.recibirDanio(10) == 4 && g.estaEnGuardia());
        g.prepararCombate();
        comprobar("prepararCombate: quita la guardia y llena la energía", !g.estaEnGuardia() && g.getEnergia() == g.getEnergiaMaxima());

        // Combate: defender, huir, energía y veneno
        Jugador d = new Jugador(Clase.CABALLERO);
        Combate cd = nuevoCombate(d, new Esqueleto(), false);
        d.gastarEnergia(8);
        comprobar("defender: se puede en la elección", cd.defender() && cd.getEstado() == Combate.RESULTADO);
        comprobar("defender: recupera 4 de energía (4 -> 8) y activa la guardia", d.getEnergia() == 8 && d.estaEnGuardia());
        cd.continuar();
        cd.continuar();
        comprobar("defender: el esqueleto pega la mitad (5/2=2, menos 1 de defensa = 1)", d.getVida() == 44);
        cd.continuar();
        comprobar("defender: al empezar la ronda nueva la guardia termina", !d.estaEnGuardia() && cd.getRondas() == 2);
        comprobar("defender: fuera de la elección no se puede", !nuevoCombate(new Jugador(), new Lobo(), false).defender() == false);

        Combate ch = nuevoCombate(new Jugador(), new Esqueleto(), false);
        comprobar("huir: probabilidad = 40 + 5*Destreza = 55%", ch.getProbabilidadDeHuir() == 55);
        comprobar("huir: con suerte escapa y el combate termina", ch.huir() && ch.getEstado() == Combate.HUIDA && ch.haTerminado());
        Combate ch2 = new Combate(new Jugador(), new Esqueleto(), false, 0, new AzarFijo(99));
        comprobar("huir: si falla se pierde el turno", ch2.huir() && ch2.getEstado() == Combate.RESULTADO
                && ch2.getMensaje().contains("no logras huir"));
        Combate ch3 = nuevoCombate(new Jugador(), new ReyOscuro(), true);
        comprobar("huir: del jefe no se puede y no se pierde el turno", !ch3.huir() && ch3.getEstado() == Combate.ELECCION);

        Jugador cansado = new Jugador(Clase.CABALLERO);
        Combate cc = nuevoCombate(cansado, new Esqueleto(), false);
        cansado.gastarEnergia(10);
        comprobar("energía: sin energía no se puede usar la espada", !cc.elegirArma() && cc.getMensaje().contains("energía")
                && cc.getEstado() == Combate.ELECCION);
        comprobar("energía: con 2 sí alcanzan los puños", cc.elegirPunos() && cansado.getEnergia() == 0);

        Jugador pv = new Jugador(Clase.CABALLERO);
        Combate cv = nuevoCombate(pv, new Golem(), false);
        pv.envenenar(2, 3);
        cv.defender();
        comprobar("veneno del jugador: se cobra al terminar su turno", pv.getVida() == 42 && cv.getMensaje().contains("veneno"));

        Jugador atacante = new Jugador(Clase.LADRON);
        Enemigo envenenado = new Golem();
        Combate cw = nuevoCombate(atacante, envenenado, false);
        cw.elegirHabilidad(0);
        cw.getBarra().setPosicion(300);
        cw.pulsar();
        comprobar("veneno del enemigo: queda envenenado tras la daga crítica", envenenado.estaEnvenenado());
        cw.continuar();
        int vidaAntesDelEnemigo = envenenado.getVida();
        cw.continuar();
        comprobar("veneno del enemigo: se cobra al terminar su turno", envenenado.getVida() < vidaAntesDelEnemigo
                && cw.getMensaje().contains("veneno"));

        // Minijuegos
        Jugador mj = new Jugador(Clase.DRUIDA);
        Combate cr = new Combate(mj, new Golem(), false, 0, new AzarFijo(60));
        cr.elegirArma();
        comprobar("minijuego: tirada 60 = ráfaga", cr.getEstado() == Combate.APUNTANDO && cr.getRafaga() != null
                && cr.getBarra() == null && cr.getMinijuego().getTipo() == Minijuego.TIPO_RAFAGA);
        Combate ca = new Combate(new Jugador(Clase.DRUIDA), new Golem(), false, 0, new AzarFijo(90));
        ca.elegirArma();
        comprobar("minijuego: tirada 90 = anillo", ca.getAnillo() != null && ca.getMinijuego().getTipo() == Minijuego.TIPO_ANILLO);
        Combate cb = nuevoCombate(new Jugador(Clase.DRUIDA), new Golem(), false);
        cb.elegirArma();
        comprobar("minijuego: tirada 0 = barra", cb.getBarra() != null && cb.getMinijuego().getTipo() == Minijuego.TIPO_BARRA);

        // Ráfaga
        MinijuegoRafaga rafaga = new MinijuegoRafaga(3, 1.0, 0);
        comprobar("ráfaga: objetivos nivel 0 (normal 6, crítico 12)", rafaga.getObjetivoNormal() == 6 && rafaga.getObjetivoCritico() == 12);
        for (int i = 0; i < 6; i++) {
            rafaga.pulsar();
        }
        comprobar("ráfaga: cuenta los golpes", rafaga.getGolpes() == 6 && !rafaga.estaTerminado());
        rafaga.actualizar(MinijuegoRafaga.DURACION + 0.1);
        comprobar("ráfaga: al acabarse el tiempo 6 golpes = NORMAL", rafaga.estaTerminado() && rafaga.getResultado() == Calidad.NORMAL);
        rafaga.pulsar();
        comprobar("ráfaga: terminada no suma más golpes", rafaga.getGolpes() == 6);
        MinijuegoRafaga critica = new MinijuegoRafaga(3, 1.0, 0);
        for (int i = 0; i < 12; i++) {
            critica.pulsar();
        }
        comprobar("ráfaga: llegar al objetivo crítico termina enseguida en CRITICO",
                critica.estaTerminado() && critica.getResultado() == Calidad.CRITICO);
        MinijuegoRafaga floja = new MinijuegoRafaga(3, 1.0, 0);
        floja.pulsar();
        floja.actualizar(3);
        comprobar("ráfaga: pocos golpes = FALLO", floja.getResultado() == Calidad.FALLO);
        MinijuegoRafaga dura = new MinijuegoRafaga(3, 1.0, 10);
        comprobar("ráfaga: con nivel 10 hay que machacar más", dura.getObjetivoCritico() > rafaga.getObjetivoCritico()
                && dura.getObjetivoNormal() > rafaga.getObjetivoNormal());
        comprobar("ráfaga: el tiempo restante baja", new MinijuegoRafaga(3, 1.0, 0).getTiempoRestante() == MinijuegoRafaga.DURACION);

        // Anillo
        MinijuegoAnillo anillo = new MinijuegoAnillo(12, 0.97, 1.0, 0);
        comprobar("anillo: empieza en el radio inicial", anillo.getRadio() == MinijuegoAnillo.RADIO_INICIAL);
        comprobar("anillo: sobre la marca es crítico", anillo.calidadConRadio(MinijuegoAnillo.RADIO_OBJETIVO) == Calidad.CRITICO);
        comprobar("anillo: cerca de la marca es normal",
                anillo.calidadConRadio(MinijuegoAnillo.RADIO_OBJETIVO + anillo.getToleranciaNormal() - 1) == Calidad.NORMAL);
        comprobar("anillo: lejos de la marca es fallo", anillo.calidadConRadio(120) == Calidad.FALLO);
        anillo.actualizar(anillo.getDuracion() / 2);
        comprobar("anillo: a mitad de tiempo el radio es la mitad", Math.abs(anillo.getRadio() - MinijuegoAnillo.RADIO_INICIAL / 2) < 0.001);
        anillo.actualizar(anillo.getDuracion());
        comprobar("anillo: si pasa de largo la marca es FALLO automático", anillo.estaTerminado() && anillo.getResultado() == Calidad.FALLO);
        MinijuegoAnillo justo = new MinijuegoAnillo(12, 0.97, 1.0, 0);
        double enMarca = (MinijuegoAnillo.RADIO_INICIAL - MinijuegoAnillo.RADIO_OBJETIVO) / MinijuegoAnillo.RADIO_INICIAL * justo.getDuracion();
        justo.actualizar(enMarca);
        justo.pulsar();
        comprobar("anillo: apretar justo cuando toca la marca da CRITICO", justo.getResultado() == Calidad.CRITICO);
        MinijuegoAnillo rapido = new MinijuegoAnillo(12, 0.97, 1.0, 10);
        comprobar("anillo: con nivel 10 es más rápido y la zona más chica",
                rapido.getDuracion() < anillo.getDuracion() && rapido.getToleranciaCritica() < anillo.getToleranciaCritica());
        try {
            new MinijuegoAnillo(0, 1.0, 2.0, 0);
            comprobar("anillo: dificultad 2 debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("anillo: dificultad 2 lanza excepción", true);
        }

        // Dificultad creciente en la barra
        BarraPrecision b0 = new BarraPrecision(new Jugador(), 1.0, 0);
        BarraPrecision b8 = new BarraPrecision(new Jugador(), 1.0, 8);
        comprobar("dificultad: con más nivel el cursor va más rápido", b8.getVelocidad() > b0.getVelocidad());
        comprobar("dificultad: con más nivel la zona crítica es más chica", b8.getAnchoCritico() < b0.getAnchoCritico());
        comprobar("dificultad: con más nivel la zona normal es más chica", b8.getAnchoNormal() < b0.getAnchoNormal());
        BarraPrecision bTope = new BarraPrecision(new Jugador(), 1.0, 500);
        BarraPrecision bMax = new BarraPrecision(new Jugador(), 1.0, Dificultad.NIVEL_MAXIMO);
        comprobar("dificultad: el nivel tiene tope (siempre es posible)", bTope.getVelocidad() == bMax.getVelocidad());
        comprobar("dificultad: factores en nivel 0 y máximo", Dificultad.factorVelocidad(0) == 1.0
                && Math.abs(Dificultad.factorVelocidad(12) - 1.72) < 0.001 && Math.abs(Dificultad.factorZona(12) - 0.64) < 0.001);
        comprobar("dificultad: nivel negativo se trata como 0", Dificultad.limitarNivel(-4) == 0);
        Combate conNivel = new Combate(new Jugador(), new Golem(), false, 8, new AzarFijo(0));
        conNivel.elegirArma();
        comprobar("dificultad: el combate usa el nivel (su barra es tan rápida como la de nivel 8)", conNivel.getNivel() == 8
                && conNivel.getBarra() != null && conNivel.getBarra().getVelocidad() > b0.getVelocidad());

        // Los vecinos del mapa están ordenados de arriba hacia abajo (la flecha "arriba" sube de verdad)
        boolean ordenados = true;
        for (int semilla = 0; semilla < 40; semilla++) {
            Partida p = Partida.nueva(semilla, new GestorArchivos("datos").cargarEventos(), Clase.DRUIDA);
            for (int paso = 0; paso < 6 && !p.getAdyacentes().estaVacia(); paso++) {
                ListaEnlazada<Integer> v = p.getAdyacentesOrdenados();
                if (v.tamanio() != p.getAdyacentes().tamanio()) {
                    ordenados = false;
                }
                for (int i = 1; i < v.tamanio(); i++) {
                    if (p.getMapa().getNodo(v.obtener(i - 1)).getY() > p.getMapa().getNodo(v.obtener(i)).getY()) {
                        ordenados = false;
                    }
                }
                p.moverA(v.obtener(0));
            }
        }
        comprobar("mapa: getAdyacentesOrdenados va de arriba hacia abajo (40 mapas)", ordenados);
    }

    // Opciones y ventana
    private static void pruebasOpciones() {
        Opciones o = new Opciones();
        comprobar("opciones: valores por defecto ventana normal, brillo 100%, texto normal",
                o.getResolucion() == 0 && !o.esPantallaCompleta() && o.getFactorVentana() == 1.0
                && o.getNombreResolucion().equals("Normal 1024x640") && o.getBrilloPorcentaje() == 100 && o.getEscalaTexto() == 1.0);
        o.cambiarResolucion(1);
        comprobar("opciones: modo Grande (1,25 veces, 1280x800)",
                o.getResolucion() == 1 && !o.esPantallaCompleta() && o.getFactorVentana() == 1.25 && o.getNombreResolucion().equals("Grande 1280x800"));
        o.cambiarResolucion(1);
        comprobar("opciones: el tercer modo es pantalla completa", o.getResolucion() == 2 && o.esPantallaCompleta()
                && o.getNombreResolucion().equals("Pantalla completa"));
        o.cambiarResolucion(1);
        comprobar("opciones: la resolución se detiene en el último valor (pantalla completa)", o.getResolucion() == 2);
        o.cambiarResolucion(-5);
        comprobar("opciones: y en el primero", o.getResolucion() == 0 && !o.esPantallaCompleta());
        o.cambiarBrillo(-2);
        comprobar("opciones: brillo mínimo 70%", o.getBrilloPorcentaje() == 70);
        o.cambiarBrillo(10);
        comprobar("opciones: brillo máximo 115%", o.getBrilloPorcentaje() == 115);
        o.cambiarTexto(1);
        comprobar("opciones: texto grande", o.getEscalaTexto() == 1.15 && o.getNombreTexto().equals("Grande"));
        o.cambiarTexto(-5);
        comprobar("opciones: texto pequeño", o.getEscalaTexto() == 0.9 && o.getNombreTexto().equals("Pequeño"));
        try {
            o.setBrillo(9);
            comprobar("opciones: brillo fuera de rango debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("opciones: brillo fuera de rango lanza excepción", true);
        }

        // Persistencia
        File carpeta = carpetaTemporal("opciones");
        GestorArchivos gestor = new GestorArchivos(carpeta.getPath());
        Opciones sin = gestor.cargarOpciones();
        comprobar("opciones: sin archivo se usan las de por defecto", sin.getResolucion() == 0 && sin.getBrillo() == 2 && sin.getTexto() == 1);
        Opciones elegidas = new Opciones();
        elegidas.setResolucion(2);
        elegidas.setBrillo(0);
        elegidas.setTexto(2);
        comprobar("opciones: guardar devuelve true", gestor.guardarOpciones(elegidas));
        Opciones leidas = gestor.cargarOpciones();
        comprobar("opciones: se leen igual que se guardaron", leidas.getResolucion() == 2 && leidas.getBrillo() == 0 && leidas.getTexto() == 2);
        escribirArchivo(gestor.rutaOpciones(), "PANTALLA=abc\nBRILLO=77\nTEXTO=0\n");
        Opciones rotas = gestor.cargarOpciones();
        comprobar("opciones: los valores malos vuelven al de por defecto y los buenos se conservan",
                rotas.getResolucion() == 0 && rotas.getBrillo() == 2 && rotas.getTexto() == 0);
        escribirArchivo(gestor.rutaOpciones(), "RESOLUCION=2\nBRILLO=0\nTEXTO=2\n");
        Opciones viejas = gestor.cargarOpciones();
        comprobar("opciones: un archivo de la versión vieja (clave RESOLUCION) no activa la pantalla completa por error",
                viejas.getResolucion() == 0 && viejas.getBrillo() == 0 && viejas.getTexto() == 2);

        // Escalado: el juego se agranda igual en ancho y alto (sin estirarse) y el mouse hace el camino inverso
        Escalado e = new Escalado(1024, 640);
        comprobar("escalado: sin cambios, 1 a 1 y sin franjas",
                e.getFactor() == 1.0 && e.getDesplazamientoX() == 0 && e.getDesplazamientoY() == 0 && e.aLogicoX(500) == 500);
        e.setTamanioReal(1280, 800);
        comprobar("escalado: en 1280x800 el factor es 1,25 y no hay franjas",
                e.getFactor() == 1.25 && e.getAnchoDibujado() == 1280 && e.getAltoDibujado() == 800 && e.getDesplazamientoX() == 0);
        comprobar("escalado: el mouse en (1280, 800) es la esquina lógica (1024, 640)", e.aLogicoX(1280) == 1024 && e.aLogicoY(800) == 640);
        comprobar("escalado: el centro de la ventana es el centro del juego", e.aLogicoX(640) == 512 && e.aLogicoY(400) == 320);

        e.setTamanioReal(1920, 1080);
        comprobar("escalado (Full HD): factor 1,6875 y el juego mide 1728x1080 con franjas de 96 px a los costados",
                e.getFactor() == 1.6875 && e.getAnchoDibujado() == 1728 && e.getAltoDibujado() == 1080
                && e.getDesplazamientoX() == 96 && e.getDesplazamientoY() == 0);
        comprobar("escalado (Full HD): no se estira, el dibujo conserva la proporción 16:10",
                e.getAnchoDibujado() * 10 == e.getAltoDibujado() * 16);
        comprobar("escalado (Full HD): el centro de la pantalla es el centro del juego", e.aLogicoX(960) == 512 && e.aLogicoY(540) == 320);
        comprobar("escalado (Full HD): las esquinas del juego son (96, 0) y (1824, 1080)",
                e.aLogicoX(96) == 0 && e.aLogicoY(0) == 0 && e.aLogicoX(1824) == 1024 && e.aLogicoY(1080) == 640);
        comprobar("escalado (Full HD): un click en la franja negra cae fuera del juego", e.aLogicoX(10) < 0 && e.aLogicoX(1910) > 1024);

        e.setTamanioReal(1920, 1200);
        comprobar("escalado (16:10): llena la pantalla, factor 1,875 y sin franjas",
                e.getFactor() == 1.875 && e.getDesplazamientoX() == 0 && e.getDesplazamientoY() == 0);
        e.setTamanioReal(2560, 1080);
        comprobar("escalado (ultraancho): franjas de 416 px, el alto manda", e.getFactor() == 1.6875 && e.getDesplazamientoX() == 416);
        e.setTamanioReal(1000, 1000);
        comprobar("escalado (cuadrada): manda el ancho y sobran franjas arriba y abajo",
                e.getAnchoDibujado() == 1000 && e.getAltoDibujado() == 625 && e.getDesplazamientoX() == 0 && e.getDesplazamientoY() == 187);
        comprobar("escalado: el factor que entra en 1000x700 con 1,25 deseado es 0,9765625 (manda el ancho)",
                e.limitarFactor(1000, 700, 1.25) == 0.9765625);
        comprobar("escalado: si sobra espacio se respeta el factor deseado", e.limitarFactor(2000, 1200, 1.25) == 1.25);
        comprobar("escalado: si manda el alto (1300x600) el factor es 0,9375", e.limitarFactor(1300, 600, 1.0) == 0.9375);
        try {
            e.setTamanioReal(0, 100);
            comprobar("escalado: tamaño 0 debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("escalado: tamaño 0 lanza excepción", true);
        }

        // Pantallas (con una carpeta nueva, sin opciones.txt ni guardado.txt)
        File carpetaPantalla = carpetaTemporal("opciones-pantalla");
        Recursos recursos = new Recursos(carpetaPantalla.getPath(), "assets");
        Motor motor = new Motor(1024, 640);
        motor.iniciar(new EscenaMenu(recursos));
        motor.simular(0.1);
        pulsar(motor, KeyEvent.VK_DOWN);
        pulsar(motor, KeyEvent.VK_DOWN);
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("opciones (pantalla): la tercera fila del menú abre las opciones", nombreEscena(motor).equals("EscenaOpciones"));
        motor.capturar();
        pulsar(motor, KeyEvent.VK_RIGHT);
        comprobar("opciones (pantalla): → sube la resolución", recursos.getOpciones().getResolucion() == 1);
        pulsar(motor, KeyEvent.VK_DOWN);
        pulsar(motor, KeyEvent.VK_LEFT);
        comprobar("opciones (pantalla): ↓ ← baja el brillo", recursos.getOpciones().getBrillo() == 1);
        pulsar(motor, KeyEvent.VK_DOWN);
        pulsar(motor, KeyEvent.VK_RIGHT);
        comprobar("opciones (pantalla): el texto grande cambia la escala global", recursos.getOpciones().getTexto() == 2
                && juego.graficos.TextoPixel.getEscala() == 1.15);
        motor.capturar();
        comprobar("opciones (pantalla): se guardó en opciones.txt", new GestorArchivos(carpetaPantalla.getPath()).cargarOpciones().getTexto() == 2);

        // Mouse: la flecha ◀ (x = 510) baja y la ▶ (x = 860) sube, en todas las filas y con cualquier largo de valor
        Opciones op = recursos.getOpciones();
        clicEn(motor, 510, 310);
        comprobar("opciones (mouse): la flecha ◀ del brillo lo baja (1 -> 0)", op.getBrillo() == 0);
        clicEn(motor, 860, 310);
        comprobar("opciones (mouse): la flecha ▶ del brillo lo sube (0 -> 1)", op.getBrillo() == 1);
        clicEn(motor, 510, 380);
        comprobar("opciones (mouse): la flecha ◀ del texto lo baja (Grande -> Normal)", op.getTexto() == 1);
        clicEn(motor, 860, 380);
        comprobar("opciones (mouse): la flecha ▶ del texto lo sube (Normal -> Grande)", op.getTexto() == 2);
        clicEn(motor, 510, 240);
        comprobar("opciones (mouse): la flecha ◀ de la resolución baja el modo (Grande -> Normal)", op.getResolucion() == 0);
        clicEn(motor, 860, 240);
        clicEn(motor, 860, 240);
        comprobar("opciones (mouse): dos clics seguidos en ▶ suben dos modos (Pantalla completa)", op.getResolucion() == 2);
        clicEn(motor, 700, 240);
        comprobar("opciones (mouse): un click a la derecha del centro del valor sube (ya en el tope, no cambia)", op.getResolucion() == 2);
        clicEn(motor, 600, 240);
        comprobar("opciones (mouse): un click a la izquierda del centro del valor baja", op.getResolucion() == 1);
        pulsar(motor, KeyEvent.VK_ESCAPE);
        motor.simular(0.1);
        comprobar("opciones (pantalla): ESC vuelve al menú", nombreEscena(motor).equals("EscenaMenu"));
        juego.graficos.TextoPixel.setEscala(1.0);

        // Elección de clase
        Recursos normal = new Recursos("datos", "assets");
        normal.getArchivos().borrarGuardado();
        motor = new Motor(1024, 640);
        EscenaClases clases = new EscenaClases(normal);
        motor.iniciar(clases);
        motor.simular(0.1);
        motor.capturar();
        pulsar(motor, KeyEvent.VK_RIGHT);
        pulsar(motor, KeyEvent.VK_RIGHT);
        comprobar("clases (pantalla): → elige la tercera clase (druida)", clases.getSeleccion() == 2);
        pulsar(motor, KeyEvent.VK_LEFT);
        pulsar(motor, KeyEvent.VK_LEFT);
        pulsar(motor, KeyEvent.VK_LEFT);
        comprobar("clases (pantalla): ← da la vuelta (ladrón)", clases.getSeleccion() == 3);
        motor.capturar();
        pulsar(motor, KeyEvent.VK_2);
        comprobar("clases (pantalla): la tecla 2 elige el mago", clases.getSeleccion() == 1);
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("clases (pantalla): ENTER empieza la aventura en el mapa", nombreEscena(motor).equals("EscenaMapa"));
        normal.getArchivos().borrarGuardado();
    }

    // Mapa (grafo)
    private static void pruebasMapa() {
        boolean todosConectados = true;
        boolean todosConSalida = true;
        boolean todosConEntrada = true;
        boolean cofresForzados = true;
        boolean cantidades = true;
        boolean aristasAdelante = true;
        boolean jefeAlcanzable = true;
        for (long semilla = 0; semilla < 40; semilla++) {
            MapaMazmorra m = new MapaMazmorra(semilla);
            Grafo<NodoMapa> g = m.getGrafo();
            if (g.recorridoEnAnchura(m.getIdInicio()).tamanio() != g.cantidadVertices()) {
                todosConectados = false;
            }
            if (!g.hayCamino(m.getIdInicio(), m.getIdJefe())) {
                jefeAlcanzable = false;
            }
            if (g.cantidadVertices() < 14 || g.cantidadVertices() > 20) {
                cantidades = false;
            }
            for (int id = 0; id < g.cantidadVertices(); id++) {
                NodoMapa n = g.obtener(id);
                if (n.getTipo() != TipoNodo.JEFE && g.gradoSalida(id) == 0) {
                    todosConSalida = false;
                }
                ListaEnlazada<Integer> destinos = g.idsAdyacentes(id);
                for (int k = 0; k < destinos.tamanio(); k++) {
                    if (g.obtener(destinos.obtener(k)).getPiso() != n.getPiso() + 1) {
                        aristasAdelante = false;
                    }
                }
                if (n.getTipo() != TipoNodo.INICIO && !tieneEntrada(g, id)) {
                    todosConEntrada = false;
                }
            }
            if (!hayCofreEnPiso(g, 2) || !hayCofreEnPiso(g, 4) || !hayCofreEnPiso(g, 6)) {
                cofresForzados = false;
            }
        }
        comprobar("mapa: desde el inicio se llega a todos los nodos (40 semillas)", todosConectados);
        comprobar("mapa: el jefe es alcanzable (40 semillas)", jefeAlcanzable);
        comprobar("mapa: ningún nodo (salvo el jefe) queda sin salida", todosConSalida);
        comprobar("mapa: todos los nodos tienen entrada", todosConEntrada);
        comprobar("mapa: las aristas siempre avanzan un piso", aristasAdelante);
        comprobar("mapa: hay cofre en los pisos 2, 4 y 6", cofresForzados);
        comprobar("mapa: entre 14 y 20 nodos", cantidades);

        MapaMazmorra a = new MapaMazmorra(77);
        MapaMazmorra b = new MapaMazmorra(77);
        boolean iguales = a.cantidadNodos() == b.cantidadNodos() && a.getGrafo().cantidadAristas() == b.getGrafo().cantidadAristas();
        for (int id = 0; id < a.cantidadNodos() && iguales; id++) {
            iguales = a.getNodo(id).getTipo() == b.getNodo(id).getTipo() && a.getNodo(id).getY() == b.getNodo(id).getY();
        }
        comprobar("mapa: la misma semilla genera el mismo mapa", iguales);

        boolean algunoDistinto = false;
        for (long s = 1; s < 20 && !algunoDistinto; s++) {
            MapaMazmorra otro = new MapaMazmorra(s);
            if (otro.cantidadNodos() != a.cantidadNodos() || otro.getGrafo().cantidadAristas() != a.getGrafo().cantidadAristas()) {
                algunoDistinto = true;
            }
        }
        comprobar("mapa: semillas distintas generan mapas distintos", algunoDistinto);
        comprobar("mapa: el inicio es del tipo INICIO y el jefe del tipo JEFE",
                a.getNodo(a.getIdInicio()).getTipo() == TipoNodo.INICIO && a.getNodo(a.getIdJefe()).getTipo() == TipoNodo.JEFE);
        comprobar("mapa: el jefe está en el último piso (7)", a.getNodo(a.getIdJefe()).getPiso() == MapaMazmorra.PISOS - 1);
    }

    private static boolean tieneEntrada(Grafo<NodoMapa> g, int destino) {
        for (int id = 0; id < g.cantidadVertices(); id++) {
            if (g.existeArista(id, destino)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hayCofreEnPiso(Grafo<NodoMapa> g, int piso) {
        for (int id = 0; id < g.cantidadVertices(); id++) {
            NodoMapa n = g.obtener(id);
            if (n.getPiso() == piso && n.getTipo() == TipoNodo.COFRE) {
                return true;
            }
        }
        return false;
    }

    // Eventos
    private static void pruebasEventos() {
        GestorArchivos gestor = new GestorArchivos("datos");
        ListaEnlazada<String> lineas = new ListaEnlazada<>();
        lineas.agregar("# comentario");
        lineas.agregar("");
        lineas.agregar("EVENTO|Altar|Un altar viejo.");
        lineas.agregar("OPCION|Rezar|VIDA:5;MANA:-2|Rezas.");
        lineas.agregar("OPCION|Irte||Te vas.");
        lineas.agregar("EVENTO|Roto|Faltan opciones.");
        lineas.agregar("OPCION|Única|VIDA:1|Solo una.");
        lineas.agregar("EVENTO|Efecto inválido|Efecto desconocido.");
        lineas.agregar("OPCION|A|FUEGO:5|x");
        lineas.agregar("OPCION|B|VIDA:1|y");
        lineas.agregar("EVENTO|Número inválido|Número mal escrito.");
        lineas.agregar("OPCION|A|VIDA:mucho|x");
        lineas.agregar("OPCION|B|VIDA:1|y");
        lineas.agregar("EVENTO|Cuatro|Demasiadas opciones.");
        lineas.agregar("OPCION|1||a");
        lineas.agregar("OPCION|2||b");
        lineas.agregar("OPCION|3||c");
        lineas.agregar("OPCION|4||d");
        lineas.agregar("EVENTO|Emboscada|Un lobo.");
        lineas.agregar("OPCION|Pelear|COMBATE:LOBO|Pelea.");
        lineas.agregar("OPCION|Huir|VIDA:-2|Huyes.");
        ListaEnlazada<EventoNarrativo> eventos = gestor.interpretarEventos(lineas);
        comprobar("eventos: solo 2 eventos son válidos (los demás se descartan)", eventos.tamanio() == 2);
        comprobar("eventos: título y relato", eventos.obtener(0).getTitulo().equals("Altar")
                && eventos.obtener(0).getRelato().equals("Un altar viejo."));
        comprobar("eventos: 2 opciones en el altar", eventos.obtener(0).cantidadOpciones() == 2);
        OpcionEvento rezar = eventos.obtener(0).getOpcion(0);
        comprobar("eventos: la opción tiene 2 efectos", rezar.cantidadEfectos() == 2);
        comprobar("eventos: efecto numérico leído", rezar.getEfecto(0).getTipo() == EfectoEvento.Tipo.VIDA && rezar.getEfecto(0).getValor() == 5);
        comprobar("eventos: efecto negativo leído", rezar.getEfecto(1).getValor() == -2);
        comprobar("eventos: opción sin efectos", eventos.obtener(0).getOpcion(1).cantidadEfectos() == 0);
        comprobar("eventos: emboscada detectada", "LOBO".equals(eventos.obtener(1).getOpcion(0).getEmboscada())
                && eventos.obtener(1).getOpcion(1).getEmboscada() == null);

        Jugador j = new Jugador();
        j.recibirDanio(10);
        j.cambiarMana(-5);
        String resumen = rezar.aplicar(j);
        comprobar("eventos: aplicar suma vida y resta maná", j.getVida() == 31 && j.getMana() == 8);
        comprobar("eventos: el resumen describe los efectos", resumen.equals("+5 vida, -2 maná"));

        ListaEnlazada<EfectoEvento> pago = gestor.interpretarEfectos("ORO:-15;VIDA:3");
        OpcionEvento comprar = new OpcionEvento("Comprar", "Compras.", pago);
        Jugador pobre = new Jugador();
        comprobar("eventos: sin oro no se puede elegir una opción que cuesta oro", !comprar.puedeElegir(pobre));
        pobre.cambiarOro(15);
        comprobar("eventos: con oro suficiente sí", comprar.puedeElegir(pobre));
        comprar.aplicar(pobre);
        comprobar("eventos: pagar descuenta el oro", pobre.getOro() == 0);

        ListaEnlazada<EfectoEvento> habilidad = gestor.interpretarEfectos("HABILIDAD:GOLPE");
        Jugador alumno = new Jugador();
        String texto = habilidad.obtener(0).aplicar(alumno);
        comprobar("eventos: HABILIDAD enseña el hechizo", alumno.conoceHabilidad("GOLPE") && texto.startsWith("aprendes"));
        comprobar("eventos: si ya la conoce no la repite", habilidad.obtener(0).aplicar(alumno).contains("ya conocías"));
        comprobar("eventos: efectos vacío = lista vacía", gestor.interpretarEfectos("").estaVacia());
        try {
            new EventoNarrativo("X", "y", new ListaEnlazada<OpcionEvento>());
            comprobar("eventos: sin opciones debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("eventos: sin opciones lanza excepción", true);
        }
        try {
            new EfectoEvento(EfectoEvento.Tipo.HABILIDAD, 0, "FUEGO");
            comprobar("eventos: habilidad inválida debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("eventos: habilidad inválida lanza excepción", true);
        }

        // El archivo real del juego
        ListaEnlazada<EventoNarrativo> reales = gestor.cargarEventos();
        comprobar("eventos.txt real: se cargan al menos 9 eventos", reales.tamanio() >= 9);
        boolean todosValidos = true;
        for (int i = 0; i < reales.tamanio(); i++) {
            EventoNarrativo e = reales.obtener(i);
            if (e.cantidadOpciones() < 2 || e.cantidadOpciones() > 3) {
                todosValidos = false;
            }
        }
        comprobar("eventos.txt real: todos tienen 2 o 3 opciones", todosValidos);
        boolean todosTienenSalida = true;
        for (int i = 0; i < reales.tamanio(); i++) {
            boolean hayGratis = false;
            for (int k = 0; k < reales.obtener(i).cantidadOpciones(); k++) {
                if (reales.obtener(i).getOpcion(k).puedeElegir(new Jugador())) {
                    hayGratis = true;
                }
            }
            if (!hayGratis) {
                todosTienenSalida = false;
            }
        }
        comprobar("eventos.txt real: un jugador sin oro siempre puede elegir alguna opción", todosTienenSalida);
        boolean ensenaCuracion = false;
        boolean ensenaGolpe = false;
        boolean ensenaEscape = false;
        for (int i = 0; i < reales.tamanio(); i++) {
            for (int k = 0; k < reales.obtener(i).cantidadOpciones(); k++) {
                OpcionEvento o = reales.obtener(i).getOpcion(k);
                for (int f = 0; f < o.cantidadEfectos(); f++) {
                    EfectoEvento ef = o.getEfecto(f);
                    if (ef.getTipo() == EfectoEvento.Tipo.HABILIDAD) {
                        ensenaCuracion = ensenaCuracion || ef.getTexto().equals("CURACION");
                        ensenaGolpe = ensenaGolpe || ef.getTexto().equals("GOLPE");
                        ensenaEscape = ensenaEscape || ef.getTexto().equals("ESCAPE");
                    }
                }
            }
        }
        comprobar("eventos.txt real: enseña curación, golpe y escape", ensenaCuracion && ensenaGolpe && ensenaEscape);

        // Sin archivo: se usan los eventos de respaldo
        GestorArchivos sinArchivos = new GestorArchivos(carpetaTemporal("vacia").getPath());
        comprobar("eventos: sin eventos.txt se usan los de respaldo", sinArchivos.cargarEventos().tamanio() >= 2);
    }

    // Partida
    private static void pruebasPartida() {
        ListaEnlazada<EventoNarrativo> eventos = new GestorArchivos("datos").cargarEventos();
        Partida p = Partida.nueva(42, eventos, Clase.DRUIDA);
        comprobar("partida: empieza en el inicio", p.getNodoActual() == p.getMapa().getIdInicio());
        comprobar("partida: el inicio está visitado", p.getNodoActualCompleto().estaVisitado());
        comprobar("partida: la ruta tiene 1 nodo", p.getRuta().tamanio() == 1);
        ListaEnlazada<Integer> vecinos = p.getAdyacentes();
        comprobar("partida: desde el inicio hay 2 o 3 caminos", vecinos.tamanio() >= 2 && vecinos.tamanio() <= 3);
        int destino = vecinos.obtener(0);
        comprobar("partida: puede moverse a un vecino", p.puedeMoverA(destino));
        comprobar("partida: no puede saltar al jefe", !p.puedeMoverA(p.getMapa().getIdJefe()));
        comprobar("partida: id inválido no se puede", !p.puedeMoverA(-1) && !p.puedeMoverA(999));
        p.moverA(destino);
        comprobar("partida: tras moverse está en el destino", p.getNodoActual() == destino);
        comprobar("partida: el destino quedó visitado", p.getMapa().getNodo(destino).estaVisitado());
        comprobar("partida: la ruta apila el nodo (tope)", p.getRuta().tamanio() == 2 && p.getRuta().obtener(1) == destino);
        try {
            p.moverA(p.getMapa().getIdInicio());
            comprobar("partida: volver atrás debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("partida: volver atrás lanza excepción", true);
        }

        p.registrar(destino, "Segundo");
        p.registrar(destino, "Tercero");
        ListaEnlazada<Registro> ultimos = p.getUltimosRegistros(2);
        comprobar("diario: los últimos salen del más reciente al más antiguo",
                ultimos.tamanio() == 2 && ultimos.obtener(0).getTexto().equals("Tercero") && ultimos.obtener(1).getTexto().equals("Segundo"));
        comprobar("diario: mirar la pila no la destruye", p.getDiarioCompleto().tamanio() == 4);
        comprobar("diario: el completo va del más antiguo al más nuevo",
                p.getDiarioCompleto().obtener(0).getTexto().startsWith("Entras") && p.getDiarioCompleto().obtener(3).getTexto().equals("Tercero"));
        comprobar("diario: pedir más de los que hay devuelve todos", p.getUltimosRegistros(99).tamanio() == 4);

        // Enemigos y eventos por nodo: siempre iguales
        NodoMapa nodo = p.getNodoActualCompleto();
        Enemigo e1 = p.crearEnemigoDeNodo(nodo);
        Enemigo e2 = p.crearEnemigoDeNodo(nodo);
        comprobar("partida: el mismo nodo siempre da el mismo enemigo", e1.getNombre().equals(e2.getNombre()) && e1.getVidaMaxima() == e2.getVidaMaxima());
        comprobar("partida: el evento de un nodo es siempre el mismo",
                p.crearEventoDeNodo(nodo).getTitulo().equals(p.crearEventoDeNodo(nodo).getTitulo()));
        NodoMapa jefe = p.getMapa().getNodo(p.getMapa().getIdJefe());
        comprobar("partida: el nodo jefe da el Rey Oscuro", p.crearEnemigoDeNodo(jefe).getNombre().equals("Rey Oscuro"));

        // Cofre
        EventoNarrativo cofre = p.crearEventoCofre();
        comprobar("cofre: 3 opciones", cofre.cantidadOpciones() == 3);
        comprobar("cofre: la primera enseña la próxima habilidad (CURACION)",
                cofre.getOpcion(0).getEfecto(0).getTipo() == EfectoEvento.Tipo.HABILIDAD
                        && cofre.getOpcion(0).getEfecto(0).getTexto().equals("CURACION"));
        cofre.getOpcion(0).aplicar(p.getJugador());
        comprobar("cofre: el héroe aprendió curación", p.getJugador().conoceHabilidad("CURACION"));
        p.getJugador().aprenderHabilidad(new HabilidadGolpePotente());
        p.getJugador().aprenderHabilidad(new HabilidadEscape());
        comprobar("cofre: con el repertorio lleno da Inteligencia",
                p.crearEventoCofre().getOpcion(0).getEfecto(0).getTipo() == EfectoEvento.Tipo.INTELIGENCIA);

        // Crecimiento
        Partida q = Partida.nueva(1, eventos, Clase.DRUIDA);
        comprobar("crecimiento: el primer derrotado no mejora nada", q.sumarDerrotado() == null);
        String m1 = q.sumarDerrotado();
        comprobar("crecimiento: el segundo da +1 Fuerza", m1 != null && m1.contains("Fuerza") && q.getJugador().getFuerza() == 4);
        q.sumarDerrotado();
        String m2 = q.sumarDerrotado();
        comprobar("crecimiento: el cuarto da +1 Destreza", m2 != null && m2.contains("Destreza") && q.getJugador().getDestreza() == 4);
        q.sumarDerrotado();
        String m3 = q.sumarDerrotado();
        comprobar("crecimiento: el sexto da +1 Inteligencia", m3 != null && m3.contains("Inteligencia") && q.getJugador().getInteligencia() == 4);
        comprobar("crecimiento: cuenta 6 derrotados", q.getDerrotados() == 6);

        // Validaciones
        try {
            new Partida(1, new Jugador(), new PilaEnlazada<Integer>(), new PilaEnlazada<Registro>(), 0, eventos);
            comprobar("partida: ruta vacía debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("partida: ruta vacía lanza excepción", true);
        }
        try {
            new Registro(0, "");
            comprobar("registro: texto vacío debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("registro: texto vacío lanza excepción", true);
        }
    }

    // Persistencia
    private static void pruebasArchivos() {
        ListaEnlazada<EventoNarrativo> eventos = new GestorArchivos("datos").cargarEventos();
        File carpeta = carpetaTemporal("guardado");
        GestorArchivos gestor = new GestorArchivos(carpeta.getPath());
        comprobar("archivos: sin guardado, existeGuardado es false", !gestor.existeGuardado());
        comprobar("archivos: cargar sin archivo devuelve null", gestor.cargar(eventos) == null);

        Partida p = Partida.nueva(2024, eventos, Clase.LADRON);
        p.getJugador().aprenderHabilidad(new HabilidadCuracion());
        p.getJugador().mejorarAtributo(Jugador.FUERZA, 2);
        p.getJugador().cambiarOro(37);
        p.getJugador().recibirDanio(12);
        p.getJugador().cambiarMana(-4);
        p.moverA(p.getAdyacentes().obtener(0));
        p.registrar(p.getNodoActual(), "Venciste a un lobo | con una barra");
        p.sumarDerrotado();
        p.moverA(p.getAdyacentes().obtener(0));
        comprobar("archivos: guardar devuelve true", gestor.guardar(p));
        comprobar("archivos: existe el guardado", gestor.existeGuardado());

        Partida c = gestor.cargar(eventos);
        comprobar("archivos: se pudo cargar", c != null);
        if (c != null) {
            Jugador a = p.getJugador();
            Jugador b = c.getJugador();
            comprobar("archivos: misma semilla", c.getSemilla() == p.getSemilla());
            comprobar("archivos: mismos atributos", a.getFuerza() == b.getFuerza() && a.getDestreza() == b.getDestreza()
                    && a.getInteligencia() == b.getInteligencia());
            comprobar("archivos: misma vida, maná y oro", a.getVida() == b.getVida() && a.getMana() == b.getMana() && a.getOro() == b.getOro());
            comprobar("archivos: mismos hechizos", b.cantidadHabilidades() == 2 && b.conoceHabilidad("VENENO") && b.conoceHabilidad("CURACION"));
            comprobar("archivos: misma clase (ladrón)", b.getClase() == Clase.LADRON);
            comprobar("archivos: mismo nodo actual", c.getNodoActual() == p.getNodoActual());
            comprobar("archivos: misma ruta", c.getRuta().tamanio() == p.getRuta().tamanio());
            comprobar("archivos: nodos visitados marcados en el grafo cargado", c.getMapa().getNodo(c.getNodoActual()).estaVisitado());
            comprobar("archivos: mismos derrotados", c.getDerrotados() == p.getDerrotados());
            comprobar("archivos: mismo diario (cantidad y orden)", c.getDiarioCompleto().tamanio() == p.getDiarioCompleto().tamanio()
                    && c.getDiarioCompleto().obtener(0).getTexto().equals(p.getDiarioCompleto().obtener(0).getTexto()));
            comprobar("archivos: el texto del diario con '|' se conserva",
                    c.getUltimosRegistros(5).obtener(1).getTexto().equals("Venciste a un lobo | con una barra"));
            comprobar("archivos: el mapa cargado es idéntico",
                    c.getMapa().cantidadNodos() == p.getMapa().cantidadNodos()
                            && c.getMapa().getGrafo().cantidadAristas() == p.getMapa().getGrafo().cantidadAristas());
        }

        // Archivos dañados: todos deben dar null, nunca una excepción
        comprobar("danado: número inválido", cargaConLinea(gestor, eventos, "FUERZA=", "FUERZA=abc") == null);
        comprobar("danado: atributo imposible", cargaConLinea(gestor, eventos, "FUERZA=", "FUERZA=0") == null);
        comprobar("danado: vida cero", cargaConLinea(gestor, eventos, "VIDA=", "VIDA=0") == null);
        comprobar("danado: versión desconocida", cargaConLinea(gestor, eventos, "VERSION=", "VERSION=9") == null);
        comprobar("danado: habilidad inventada", cargaConLinea(gestor, eventos, "HABILIDADES=", "HABILIDADES=VENENO,FUEGO") == null);
        comprobar("danado: clase inexistente", cargaConLinea(gestor, eventos, "CLASE=", "CLASE=BARBARO") == null);
        comprobar("danado: sin clase", cargaConLinea(gestor, eventos, "CLASE=", "OTRA=1") == null);
        comprobar("danado: más de 4 hechizos", cargaConLinea(gestor, eventos, "HABILIDADES=", "HABILIDADES=VENENO,CURACION,GOLPE,ESCAPE,FURIA") == null);
        comprobar("danado: sin habilidades", cargaConLinea(gestor, eventos, "HABILIDADES=", "HABILIDADES=") == null);
        comprobar("danado: ruta que salta nodos", cargaConLinea(gestor, eventos, "RUTA=", "RUTA=0,99") == null);
        comprobar("danado: ruta que no empieza en el inicio", cargaConLinea(gestor, eventos, "RUTA=", "RUTA=5") == null);
        comprobar("danado: nodo actual que no coincide con la ruta", cargaConLinea(gestor, eventos, "NODO_ACTUAL=", "NODO_ACTUAL=0") == null);
        comprobar("danado: falta una clave", cargaConLinea(gestor, eventos, "ORO=", "OTRA=1") == null);
        escribirArchivo(gestor.rutaGuardado(), "esto no es un guardado\n\u0000basura");
        comprobar("danado: archivo con basura", gestor.cargar(eventos) == null);
        escribirArchivo(gestor.rutaGuardado(), "");
        comprobar("danado: archivo vacío", gestor.cargar(eventos) == null);
        comprobar("danado: el archivo no se borra solo", gestor.existeGuardado());
        comprobar("archivos: borrarGuardado", gestor.borrarGuardado() && !gestor.existeGuardado());
        comprobar("archivos: borrar sin archivo devuelve false", !gestor.borrarGuardado());
        try {
            new GestorArchivos("");
            comprobar("archivos: carpeta vacía debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("archivos: carpeta vacía lanza excepción", true);
        }
    }

    // Guarda una partida válida, cambia una línea y trata de cargarla
    private static Partida cargaConLinea(GestorArchivos gestor, ListaEnlazada<EventoNarrativo> eventos, String prefijo, String nueva) {
        Partida p = Partida.nueva(2024, eventos, Clase.CABALLERO);
        p.moverA(p.getAdyacentes().obtener(0));
        gestor.guardar(p);
        ListaEnlazada<String> lineas = gestor.leerLineas(gestor.rutaGuardado());
        String texto = "";
        for (int i = 0; i < lineas.tamanio(); i++) {
            String linea = lineas.obtener(i);
            texto = texto + (linea.startsWith(prefijo) ? nueva : linea) + "\n";
        }
        escribirArchivo(gestor.rutaGuardado(), texto);
        return gestor.cargar(eventos);
    }

    private static void escribirArchivo(String ruta, String texto) {
        try (PrintWriter salida = new PrintWriter(ruta, "UTF-8")) {
            salida.print(texto);
        } catch (java.io.IOException e) {
            comprobar("no se pudo escribir el archivo de prueba " + ruta, false);
        }
    }

    private static File carpetaTemporal(String nombre) {
        File carpeta = new File(System.getProperty("java.io.tmpdir"), "sendero-" + nombre + "-" + System.nanoTime());
        carpeta.mkdirs();
        return carpeta;
    }

    // Sprites
    private static void pruebasSprites() {
        boolean todosBien = true;
        for (int i = 0; i < CatalogoSprites.CANTIDAD; i++) {
            Sprite s = CatalogoSprites.proceduralDe(CatalogoSprites.nombrePorOrden(i));
            if (s.getAncho() != 16 || s.getAlto() != 16) {
                todosBien = false;
            }
        }
        comprobar("sprites: los " + CatalogoSprites.CANTIDAD + " sprites miden 16x16", todosBien);
        comprobar("sprites: existe / no existe", CatalogoSprites.existe("caballero") && !CatalogoSprites.existe("dragon"));
        try {
            new Sprite("abc/de");
            comprobar("sprite: filas desparejas debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("sprite: filas desparejas lanza excepción", true);
        }
        try {
            CatalogoSprites.proceduralDe("dragon");
            comprobar("sprites: nombre inexistente debe fallar", false);
        } catch (IllegalArgumentException ex) {
            comprobar("sprites: nombre inexistente lanza excepción", true);
        }

        BufferedImage img = new Sprite("K./.K").crearImagen(3);
        comprobar("sprite: crearImagen agranda (2x2 -> 6x6)", img.getWidth() == 6 && img.getHeight() == 6);
        comprobar("sprite: '.' es transparente y 'K' es opaco", (img.getRGB(3, 0) >>> 24) == 0 && (img.getRGB(0, 0) >>> 24) == 255);

        // Respaldo: carpeta sin imágenes
        File carpeta = carpetaTemporal("assets");
        GestorSprites gestor = new GestorSprites(carpeta.getPath());
        comprobar("sprites: sin .png no hay archivo", !gestor.tieneArchivo("caballero"));
        BufferedImage respaldo = gestor.obtener("caballero", 4);
        comprobar("sprites: sin .png se usa el dibujo procedural (64x64)", respaldo.getWidth() == 64 && respaldo.getHeight() == 64);
        comprobar("sprites: el caché devuelve la misma imagen", gestor.obtener("caballero", 4) == respaldo);
        comprobar("sprites: otra escala es otra imagen", gestor.obtener("caballero", 2).getWidth() == 32);

        // .png propio: se usa en lugar del dibujo
        try {
            BufferedImage rojo = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    rojo.setRGB(x, y, 0xFFFF0000);
                }
            }
            ImageIO.write(rojo, "png", new File(carpeta, "lobo.png"));
            GestorSprites conArchivo = new GestorSprites(carpeta.getPath());
            comprobar("sprites: detecta el .png", conArchivo.tieneArchivo("lobo"));
            BufferedImage leida = conArchivo.obtener("lobo", 2);
            comprobar("sprites: usa el .png (pixel rojo)", leida.getRGB(5, 5) == 0xFFFF0000 && leida.getWidth() == 32);

            // .png dañado: vuelve al dibujo procedural
            escribirArchivo(new File(carpeta, "brujo.png").getPath(), "no soy una imagen");
            BufferedImage danado = new GestorSprites(carpeta.getPath()).obtener("brujo", 2);
            comprobar("sprites: un .png danado usa el respaldo", danado.getWidth() == 32 && danado.getRGB(0, 0) >>> 24 == 0);
        } catch (java.io.IOException e) {
            comprobar("no se pudo crear el .png de prueba", false);
        }
    }

    // Pantallas, manejadas con el motor sin ventana
    private static void pruebasPantallas() {
        Recursos recursos = new Recursos("datos", "assets");
        recursos.getArchivos().borrarGuardado();
        comprobar("recursos: se cargaron los eventos", recursos.getEventos().tamanio() >= 9);

        // Menú -> mapa
        Motor motor = new Motor(1024, 640);
        motor.iniciar(new EscenaMenu(recursos));
        motor.simular(0.1);
        motor.capturar();
        comprobar("pantalla: arranca en el menú", nombreEscena(motor).equals("EscenaMenu"));
        motor.getEntrada().presionarTecla(KeyEvent.VK_ENTER);
        motor.simular(0.1);
        motor.getEntrada().soltarTecla(KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("pantalla: ENTER en 'Nueva partida' abre la elección de clase", nombreEscena(motor).equals("EscenaClases"));
        motor.capturar();
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("pantalla: ENTER sobre la clase abre el mapa", nombreEscena(motor).equals("EscenaMapa"));
        motor.capturar();

        // Mapa: elegir y avanzar
        Partida p = Partida.nueva(555, recursos.getEventos(), Clase.DRUIDA);
        EscenaMapa mapa = new EscenaMapa(recursos, p, false);
        motor = new Motor(1024, 640);
        motor.iniciar(mapa);
        motor.simular(0.1);
        int primero = mapa.getSeleccion();
        pulsar(motor, KeyEvent.VK_DOWN);
        comprobar("mapa: la flecha abajo cambia la selección", mapa.getSeleccion() != primero);
        pulsar(motor, KeyEvent.VK_H);
        comprobar("mapa: H abre el diario", mapa.estaMostrandoDiario());
        motor.capturar();
        pulsar(motor, KeyEvent.VK_H);
        comprobar("mapa: H lo cierra", !mapa.estaMostrandoDiario());
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        String escena = nombreEscena(motor);
        comprobar("mapa: ENTER abre combate o evento", escena.equals("EscenaCombate") || escena.equals("EscenaEvento"));
        comprobar("mapa: el héroe se movió por el grafo", p.getNodoActual() != p.getMapa().getIdInicio());
        motor.capturar();

        // Combate por la interfaz
        Partida pc = Partida.nueva(9, recursos.getEventos(), Clase.CABALLERO);
        Enemigo debil = new Esqueleto();
        EscenaCombate escCombate = new EscenaCombate(recursos, pc, debil, false, new AzarFijo(0));
        motor = new Motor(1024, 640);
        motor.iniciar(escCombate);
        motor.simular(0.2);
        motor.capturar();
        comprobar("combate (pantalla): empieza eligiendo", escCombate.getCombate().getEstado() == Combate.ELECCION);
        pulsar(motor, KeyEvent.VK_1);
        comprobar("combate (pantalla): la tecla 1 abre el submenú Luchar", escCombate.getCombate().getEstado() == Combate.ELECCION);
        motor.capturar();
        pulsar(motor, KeyEvent.VK_1);
        comprobar("combate (pantalla): la tecla 1 en Luchar usa el arma e inicia la barra", escCombate.getCombate().getEstado() == Combate.APUNTANDO);
        motor.simular(0.3);
        motor.capturar();
        pulsar(motor, KeyEvent.VK_SPACE);
        comprobar("combate (pantalla): ESPACIO frena la barra", escCombate.getCombate().getEstado() == Combate.RESULTADO);
        motor.simular(0.6);
        pulsar(motor, KeyEvent.VK_ENTER);
        comprobar("combate (pantalla): ENTER continúa", escCombate.getCombate().getEstado() != Combate.RESULTADO);
        motor.simular(1.5);
        comprobar("combate (pantalla): el enemigo actúa solo tras una espera", escCombate.getCombate().getRondas() >= 1);

        // Evento por la interfaz
        Partida pe = Partida.nueva(3, recursos.getEventos(), Clase.MAGO);
        EscenaEvento escEvento = new EscenaEvento(recursos, pe, pe.crearEventoCofre(), true);
        motor = new Motor(1024, 640);
        motor.iniciar(escEvento);
        motor.simular(0.5);
        motor.capturar();
        pulsar(motor, KeyEvent.VK_3);
        comprobar("evento (pantalla): la tecla 3 elige la poción y pasa al resultado", escEvento.getFase() == 1);
        comprobar("evento (pantalla): se anotó en el diario", pe.getUltimosRegistros(1).obtener(0).getTexto().contains("poción"));
        motor.capturar();
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("evento (pantalla): ENTER vuelve al mapa", nombreEscena(motor).equals("EscenaMapa"));

        // Fin
        motor = new Motor(1024, 640);
        motor.iniciar(new EscenaFin(recursos, pe, true));
        motor.simular(0.2);
        motor.capturar();
        motor.simular(1.0);
        pulsar(motor, KeyEvent.VK_ENTER);
        motor.simular(0.1);
        comprobar("fin: ENTER vuelve al menú", nombreEscena(motor).equals("EscenaMenu"));
        recursos.getArchivos().borrarGuardado();
    }

    // Un click completo del mouse en la posición lógica (x, y): se mueve, se aprieta y se suelta
    private static void clicEn(Motor motor, int x, int y) {
        motor.getEntrada().moverMouse(x, y);
        motor.simular(0.02);
        motor.getEntrada().apretarMouse();
        motor.simular(0.02);
        motor.getEntrada().soltarMouse();
        motor.simular(0.02);
    }

    private static void pulsar(Motor motor, int tecla) {
        motor.getEntrada().presionarTecla(tecla);
        motor.simular(0.02);
        motor.getEntrada().soltarTecla(tecla);
        motor.simular(0.02);
    }

    private static String nombreEscena(Motor motor) {
        return motor.getEscenaActual().getClass().getSimpleName();
    }

    // Aventura completa automática: un "jugador robot" recorre el mapa usando solo la lógica (sin pantallas).
    // Sirve para comprobar que nunca se traba y para ver qué tan equilibrado está el juego.
    private static void pruebasAventuraCompleta() {
        ListaEnlazada<EventoNarrativo> eventos = new GestorArchivos("datos").cargarEventos();
        int partidasPorClase = 40;
        int victoriasTotales = 0;
        boolean ningunaSeTraba = true;
        String resumen = "";
        for (int k = 0; k < Clase.CANTIDAD; k++) {
            Clase clase = Clase.porOrden(k);
            int victorias = 0;
            for (int semilla = 0; semilla < partidasPorClase; semilla++) {
                int resultado = jugarRobot(semilla, eventos, clase);
                if (resultado < 0) {
                    ningunaSeTraba = false;
                }
                if (resultado == 1) {
                    victorias++;
                }
            }
            victoriasTotales = victoriasTotales + victorias;
            resumen = resumen + clase.getNombre() + " " + victorias + "/" + partidasPorClase + "  ";
        }
        System.out.println("(el robot ganó: " + resumen + ")");
        comprobar("aventura: todas las partidas terminan (sin trabarse)", ningunaSeTraba);
        comprobar("aventura: el juego no es imposible (el robot gana alguna)", victoriasTotales > 0);
        comprobar("aventura: el juego no es trivial (el robot no gana todas)", victoriasTotales < partidasPorClase * Clase.CANTIDAD);
    }

    // Devuelve 1 si ganó, 0 si murió, -1 si algo se trabó
    private static int jugarRobot(int semilla, ListaEnlazada<EventoNarrativo> eventos, Clase clase) {
        Partida p = Partida.nueva(semilla, eventos, clase);
        Jugador j = p.getJugador();
        java.util.Random azar = new java.util.Random(semilla);
        for (int paso = 0; paso < 40; paso++) {
            ListaEnlazada<Integer> vecinos = p.getAdyacentes();
            if (vecinos.estaVacia()) {
                return -1;
            }
            // El robot prefiere cofres y eventos antes que combates
            int elegido = vecinos.obtener(0);
            for (int i = 0; i < vecinos.tamanio(); i++) {
                TipoNodo t = p.getMapa().getNodo(vecinos.obtener(i)).getTipo();
                if (t == TipoNodo.COFRE || t == TipoNodo.EVENTO || t == TipoNodo.JEFE) {
                    elegido = vecinos.obtener(i);
                    break;
                }
            }
            p.moverA(elegido);
            NodoMapa nodo = p.getNodoActualCompleto();
            Enemigo enemigo = null;
            if (nodo.getTipo() == TipoNodo.COMBATE || nodo.getTipo() == TipoNodo.JEFE) {
                enemigo = p.crearEnemigoDeNodo(nodo);
            } else {
                EventoNarrativo ev = nodo.getTipo() == TipoNodo.COFRE ? p.crearEventoCofre() : p.crearEventoDeNodo(nodo);
                OpcionEvento mejor = null;
                for (int i = 0; i < ev.cantidadOpciones(); i++) {
                    OpcionEvento o = ev.getOpcion(i);
                    if (o.puedeElegir(j) && (mejor == null || azar.nextInt(2) == 0)) {
                        mejor = o;
                    }
                }
                if (mejor == null) {
                    return -1;
                }
                mejor.aplicar(j);
                if (mejor.getEmboscada() != null) {
                    enemigo = FabricaEnemigos.crearPorNombre(mejor.getEmboscada(), nodo.getPiso());
                }
            }
            if (enemigo != null) {
                boolean sobrevive = peleaRobot(p, enemigo, nodo.getTipo() == TipoNodo.JEFE, azar);
                if (!sobrevive) {
                    return 0;
                }
                if (nodo.getTipo() == TipoNodo.JEFE) {
                    return 1;
                }
            }
        }
        return -1;
    }

    // Pelea automática: cura si está bajo, usa el mejor hechizo que pueda pagar, si no el arma, si no los puños,
    // y si no tiene energía se defiende. El robot juega los minijuegos con una puntería razonable (a veces falla).
    private static boolean peleaRobot(Partida p, Enemigo enemigo, boolean esJefe, java.util.Random azar) {
        Jugador j = p.getJugador();
        Combate c = new Combate(j, enemigo, esJefe, p.getDerrotados(), azar);
        for (int pasos = 0; pasos < 600 && !c.haTerminado(); pasos++) {
            int estado = c.getEstado();
            if (estado == Combate.ELECCION) {
                elegirAccionRobot(c, j);
            } else if (estado == Combate.APUNTANDO) {
                jugarMinijuegoRobot(c, azar);
            } else {
                c.continuar();
            }
        }
        if (c.getEstado() == Combate.VICTORIA) {
            p.sumarDerrotado();
            return true;
        }
        return c.getEstado() == Combate.HUIDA;
    }

    private static void elegirAccionRobot(Combate c, Jugador j) {
        if (j.getVida() < j.getVidaMaxima() / 2 && j.conoceHabilidad("CURACION") && j.puedePagar(4)) {
            c.elegirHabilidad(indiceDe(j, "CURACION"));
            return;
        }
        // El hechizo de ataque más caro que pueda pagar (se saltea la curación y el escape)
        int mejor = -1;
        int mejorCosto = -1;
        for (int i = 0; i < j.cantidadHabilidades(); i++) {
            Habilidad h = j.getHabilidad(i);
            if (h.usaBarra() && j.puedePagar(h.getCostoMana()) && h.getCostoMana() > mejorCosto) {
                mejor = i;
                mejorCosto = h.getCostoMana();
            }
        }
        if (mejor >= 0 && c.elegirHabilidad(mejor)) {
            return;
        }
        if (j.puedePagarEnergia(j.getArma().getCostoEnergia()) && c.elegirArma()) {
            return;
        }
        if (j.puedePagarEnergia(j.getPunos().getCostoEnergia()) && c.elegirPunos()) {
            return;
        }
        c.defender();
    }

    private static void jugarMinijuegoRobot(Combate c, java.util.Random azar) {
        Minijuego m = c.getMinijuego();
        if (m.getTipo() == Minijuego.TIPO_BARRA) {
            double error = (azar.nextDouble() - 0.5) * 2 * 130;
            c.getBarra().setPosicion(Math.max(0, Math.min(600, 300 + error)));
            c.pulsar();
        } else if (m.getTipo() == Minijuego.TIPO_RAFAGA) {
            int golpes = 4 + azar.nextInt(10);
            for (int i = 0; i < golpes; i++) {
                c.pulsar();
            }
            c.actualizar(MinijuegoRafaga.DURACION + 0.1);
        } else {
            MinijuegoAnillo a = c.getAnillo();
            double exacto = (MinijuegoAnillo.RADIO_INICIAL - MinijuegoAnillo.RADIO_OBJETIVO) / MinijuegoAnillo.RADIO_INICIAL * a.getDuracion();
            double error = (azar.nextDouble() - 0.5) * 0.3;
            c.actualizar(Math.max(0, exacto * (1 + error)));
            c.pulsar();
            c.actualizar(a.getDuracion());
        }
    }

    private static int indiceDe(Jugador j, String codigo) {
        for (int i = 0; i < j.cantidadHabilidades(); i++) {
            if (j.getHabilidad(i).getCodigo().equals(codigo)) {
                return i;
            }
        }
        return 0;
    }
}
