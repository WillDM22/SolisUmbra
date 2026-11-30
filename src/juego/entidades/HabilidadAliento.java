package juego.entidades;

// Hechizo del caballero: recupera un cuarto de su vida máxima. Escala con la Fuerza, no con la Inteligencia.
public class HabilidadAliento extends Habilidad {

    // Constantes
    public static final String CODIGO = "ALIENTO";

    // Constructor
    public HabilidadAliento() {
        super(CODIGO, "Segundo aliento", 5);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        int curado = jugador.curar(Math.max(1, jugador.getVidaMaxima() / 4));
        return "Respiras hondo y recuperas " + curado + " de vida.";
    }

    @Override
    public boolean usaBarra() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Recuperas un cuarto de tu vida máxima (Fuerza). No usa la barra.";
    }
}
