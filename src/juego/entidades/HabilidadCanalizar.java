package juego.entidades;

// Hechizo del mago: cambia un poco de vida por maná. No cuesta maná y nunca deja al héroe por debajo de 1 de vida.
public class HabilidadCanalizar extends Habilidad {

    // Constantes
    public static final String CODIGO = "CANALIZAR";
    public static final int COSTO_VIDA = 4;

    // Constructor
    public HabilidadCanalizar() {
        super(CODIGO, "Canalizar", 0);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        int sacrificio = Math.min(COSTO_VIDA, jugador.getVida() - 1);
        if (sacrificio <= 0) {
            return "Estás demasiado débil para canalizar.";
        }
        jugador.cambiarVida(-sacrificio);
        int antes = jugador.getMana();
        jugador.cambiarMana(4 + jugador.getInteligencia());
        int ganado = jugador.getMana() - antes;
        return "Das " + sacrificio + " de vida a las runas y recuperas " + ganado + " de maná.";
    }

    @Override
    public boolean usaBarra() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Pierdes " + COSTO_VIDA + " de vida y recuperas maná (Inteligencia). No usa la barra.";
    }
}
