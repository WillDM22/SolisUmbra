package juego.entidades;

// Hechizo del caballero: un golpe con el escudo que hace daño y deja la guardia alta el resto de la ronda.
public class HabilidadEscudazo extends Habilidad {

    // Constantes
    public static final String CODIGO = "ESCUDAZO";

    // Constructor
    public HabilidadEscudazo() {
        super(CODIGO, "Golpe de escudo", 3);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        if (calidad == Calidad.FALLO) {
            return textoCalidad(calidad) + "Tu escudo golpea el aire.";
        }
        int danio = Math.max(1, jugador.getDanioFisico() * 3 / 4);
        if (calidad == Calidad.CRITICO) {
            danio = danio * 2;
        }
        int real = enemigo.recibirDanio(danio);
        jugador.setGuardia(true);
        return textoCalidad(calidad) + "Embistes a " + enemigo.getNombre() + " con el escudo por " + real
                + " de daño y te cubres: recibirás la mitad de daño esta ronda.";
    }

    @Override
    public String getDescripcion() {
        return "Daño físico (Fuerza) y guardia: la mitad de daño esta ronda.";
    }
}
