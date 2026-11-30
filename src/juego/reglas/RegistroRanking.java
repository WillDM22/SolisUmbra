package juego.reglas;

import juego.entidades.Clase;

// Una línea del ranking: cómo le fue al héroe en una partida terminada (por victoria o por derrota).
// Implementa Comparable: es lo que le permite al árbol binario de búsqueda saber qué registro va a la izquierda
// (peor) y cuál a la derecha (mejor). Se ordena por puntaje; si hay empate, por semilla y por clase, para que dos
// partidas distintas nunca se consideren "iguales".
public class RegistroRanking implements Comparable<RegistroRanking> {

    // Constantes del puntaje
    private static final int PUNTOS_POR_ENEMIGO = 100;
    private static final int PUNTOS_POR_LUGAR = 20;
    private static final int PUNTOS_POR_ORO = 2;
    private static final int PUNTOS_POR_VICTORIA = 1000;

    // Atributos
    private final int puntaje;
    private final Clase clase;
    private final int lugares;
    private final int derrotados;
    private final boolean victoria;
    private final long semilla;

    // Constructor
    public RegistroRanking(int puntaje, Clase clase, int lugares, int derrotados, boolean victoria, long semilla) {
        if (clase == null) {
            throw new IllegalArgumentException("el registro necesita una clase");
        }
        if (puntaje < 0 || lugares < 0 || derrotados < 0) {
            throw new IllegalArgumentException("los valores del registro no pueden ser negativos");
        }
        this.puntaje = puntaje;
        this.clase = clase;
        this.lugares = lugares;
        this.derrotados = derrotados;
        this.victoria = victoria;
        this.semilla = semilla;
    }

    // Arma el registro de una partida que acaba de terminar y calcula su puntaje:
    // 100 por enemigo, 20 por lugar recorrido, 2 por moneda de oro y 1000 extra si se venció al Rey Oscuro
    public static RegistroRanking desde(Partida partida, boolean victoria) {
        int lugares = partida.getRuta().tamanio() - 1;
        int derrotados = partida.getDerrotados();
        int oro = partida.getJugador().getOro();
        int puntaje = derrotados * PUNTOS_POR_ENEMIGO + lugares * PUNTOS_POR_LUGAR + oro * PUNTOS_POR_ORO;
        if (victoria) {
            puntaje = puntaje + PUNTOS_POR_VICTORIA;
        }
        return new RegistroRanking(puntaje, partida.getJugador().getClase(), lugares, derrotados, victoria,
                partida.getSemilla());
    }

    // Getters
    public int getPuntaje() {
        return puntaje;
    }

    public Clase getClase() {
        return clase;
    }

    public int getLugares() {
        return lugares;
    }

    public int getDerrotados() {
        return derrotados;
    }

    public boolean esVictoria() {
        return victoria;
    }

    public long getSemilla() {
        return semilla;
    }

    // Comparable: negativo si este registro es peor que el otro, positivo si es mejor, 0 si es el mismo
    @Override
    public int compareTo(RegistroRanking otro) {
        if (puntaje != otro.puntaje) {
            return Integer.compare(puntaje, otro.puntaje);
        }
        if (semilla != otro.semilla) {
            return Long.compare(semilla, otro.semilla);
        }
        if (clase != otro.clase) {
            return Integer.compare(clase.ordinal(), otro.clase.ordinal());
        }
        if (derrotados != otro.derrotados) {
            return Integer.compare(derrotados, otro.derrotados);
        }
        return Integer.compare(lugares, otro.lugares);
    }

    @Override
    public boolean equals(Object objeto) {
        return objeto instanceof RegistroRanking && compareTo((RegistroRanking) objeto) == 0;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(semilla) * 31 + puntaje;
    }
}
