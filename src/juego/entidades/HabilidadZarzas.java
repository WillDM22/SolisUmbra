package juego.entidades;

// Hechizo del druida: zarzas que hieren y siguen quitando vida unos turnos (usa el mismo veneno que la daga del pícaro).
public class HabilidadZarzas extends Habilidad {

    // Constantes
    public static final String CODIGO = "ZARZAS";
    private static final int TURNOS = 4;

    // Constructor
    public HabilidadZarzas() {
        super(CODIGO, "Zarzas", 4);
    }

    @Override
    public String aplicar(Jugador jugador, Enemigo enemigo, int calidad) {
        if (calidad == Calidad.FALLO) {
            return textoCalidad(calidad) + "Las zarzas no alcanzan a " + enemigo.getNombre() + ".";
        }
        int danio = Math.max(1, jugador.getPotenciaMagica() / 3);
        int turnos = TURNOS;
        if (calidad == Calidad.CRITICO) {
            turnos = TURNOS + 1;
        }
        int danioPorTurno = 2 + jugador.getInteligencia() / 2;
        int real = enemigo.recibirDanio(danio);
        enemigo.envenenar(turnos, danioPorTurno);
        return textoCalidad(calidad) + "Las zarzas aprisionan a " + enemigo.getNombre() + " por " + real + " ("
                + danioPorTurno + " por turno, " + turnos + " turnos).";
    }

    @Override
    public double getDificultadBarra() {
        return 0.9;
    }

    @Override
    public String getDescripcion() {
        return "Daño leve y zarzas que duran varios turnos (más Inteligencia, más daño).";
    }
}
