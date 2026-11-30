package juego.entidades;

// Hechizo del pícaro: un corte leve que además le roba oro al enemigo.
public class HabilidadRobo extends Habilidad {

    // Constantes
    public static final String CODIGO = "ROBO";

    // Constructor
    public HabilidadRobo() {
        super(CODIGO, "Bolsa cortada", 3);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        if (calidad == Calidad.FALLO) {
            return textoCalidad(calidad) + "Tus dedos no alcanzan la bolsa de " + enemigo.getNombre() + ".";
        }
        int danio = Math.max(1, jugador.getDanioFisico() / 2);
        int oro = 4 + jugador.getDestreza();
        if (calidad == Calidad.CRITICO) {
            danio = danio * 2;
            oro = oro * 2;
        }
        int real = enemigo.recibirDanio(danio);
        jugador.cambiarOro(oro);
        return textoCalidad(calidad) + "Cortas a " + enemigo.getNombre() + " por " + real + " y le robas " + oro
                + " de oro.";
    }

    @Override
    public double getDificultadBarra() {
        return 0.9;
    }

    @Override
    public String getDescripcion() {
        return "Corte leve y robas oro (más Destreza, más oro).";
    }
}
