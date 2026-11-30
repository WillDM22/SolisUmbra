package juego.entidades;

// Hechizo del mago: debilita al enemigo y le baja el daño durante todo el combate (hasta la mitad del original).
public class HabilidadMaldicion extends Habilidad {

    // Constantes
    public static final String CODIGO = "MALDICION";

    // Constructor
    public HabilidadMaldicion() {
        super(CODIGO, "Maldición", 4);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        int bajada = enemigo.debilitar(2 + jugador.getInteligencia() / 3);
        if (bajada == 0) {
            return enemigo.getNombre() + " ya no puede debilitarse más.";
        }
        return "Una maldición cae sobre " + enemigo.getNombre() + ": su daño baja en " + bajada + ".";
    }

    @Override
    public boolean usaBarra() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Baja el daño del enemigo (Inteligencia), hasta la mitad. No usa la barra.";
    }
}
