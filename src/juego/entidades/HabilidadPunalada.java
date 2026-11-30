package juego.entidades;

// Hechizo del pícaro: una puñalada certera. Hace mucho daño y escala con la Destreza, pero la barra es muy exigente.
public class HabilidadPunalada extends Habilidad {

    // Constantes
    public static final String CODIGO = "PUNALADA";

    // Constructor
    public HabilidadPunalada() {
        super(CODIGO, "Puñalada", 4);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        if (calidad == Calidad.FALLO) {
            return textoCalidad(calidad) + "Tu puñalada no encuentra dónde clavarse.";
        }
        int danio = 2 + 2 * jugador.getDestreza() + jugador.getDanioFisico() / 2;
        if (calidad == Calidad.CRITICO) {
            danio = danio * 3;
        }
        int real = enemigo.recibirDanio(danio);
        return textoCalidad(calidad) + "Hundes la daga en " + enemigo.getNombre() + " por " + real + " de daño.";
    }

    @Override
    public double getDificultadBarra() {
        return 0.6;
    }

    @Override
    public String getDescripcion() {
        return "Gran daño con Destreza. Crítico x3. La barra es más difícil.";
    }
}
