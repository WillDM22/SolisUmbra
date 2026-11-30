package juego.entidades;

// Hechizo del druida: la piel se endurece como corteza (guardia) y cura un poco. No usa la barra.
public class HabilidadCorteza extends Habilidad {

    // Constantes
    public static final String CODIGO = "CORTEZA";

    // Constructor
    public HabilidadCorteza() {
        super(CODIGO, "Piel de corteza", 3);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        jugador.setGuardia(true);
        int curado = jugador.curar(2 + jugador.getInteligencia());
        return "Tu piel se endurece como corteza: recibirás la mitad de daño esta ronda y recuperas " + curado
                + " de vida.";
    }

    @Override
    public boolean usaBarra() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Guardia (mitad de daño esta ronda) y cura un poco (Inteligencia). No usa la barra.";
    }
}
