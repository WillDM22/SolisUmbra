package juego.entidades;

// Hechizo del caballero: un grito que le devuelve energía para seguir golpeando con la espada. No usa la barra.
public class HabilidadGrito extends Habilidad {

    // Constantes
    public static final String CODIGO = "GRITO";
    public static final int ENERGIA = 6;

    // Constructor
    public HabilidadGrito() {
        super(CODIGO, "Grito de guerra", 3);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        int antes = jugador.getEnergia();
        jugador.recuperarEnergia(ENERGIA);
        int ganada = jugador.getEnergia() - antes;
        return "Lanzas un grito de guerra que retumba en la sala: recuperas " + ganada + " de energía.";
    }

    @Override
    public boolean usaBarra() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Recuperas " + ENERGIA + " de energía. No usa la barra.";
    }
}
