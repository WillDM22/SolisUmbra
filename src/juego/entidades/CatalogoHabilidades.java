package juego.entidades;

// Utilidad: fábrica de HECHIZOS a partir de su código.
// Cada clase tiene sus propios hechizos (ver Clase): este catálogo los junta a todos para poder crearlos por código
// (al cargar una partida o al leer un evento) y para saber si un código es válido.
// Las armas y los puños no están acá: no cuentan en el límite de 4 hechizos.
public final class CatalogoHabilidades {

    // Constantes
    public static final int CANTIDAD = 15;

    // Sin instancias
    private CatalogoHabilidades() {
    }

    // Código del hechizo que ocupa esa posición del catálogo (0..14)
    public static String codigoPorOrden(int orden) {
        if (orden == 0) {
            return HabilidadCuracion.CODIGO;
        }
        if (orden == 1) {
            return HabilidadGolpePotente.CODIGO;
        }
        if (orden == 2) {
            return HabilidadEscape.CODIGO;
        }
        if (orden == 3) {
            return HabilidadFuria.CODIGO;
        }
        if (orden == 4) {
            return HabilidadSavia.CODIGO;
        }
        if (orden == 5) {
            return HabilidadVeneno.CODIGO;
        }
        if (orden == 6) {
            return HabilidadEscudazo.CODIGO;
        }
        if (orden == 7) {
            return HabilidadGrito.CODIGO;
        }
        if (orden == 8) {
            return HabilidadAliento.CODIGO;
        }
        if (orden == 9) {
            return HabilidadCanalizar.CODIGO;
        }
        if (orden == 10) {
            return HabilidadMaldicion.CODIGO;
        }
        if (orden == 11) {
            return HabilidadZarzas.CODIGO;
        }
        if (orden == 12) {
            return HabilidadCorteza.CODIGO;
        }
        if (orden == 13) {
            return HabilidadPunalada.CODIGO;
        }
        if (orden == 14) {
            return HabilidadRobo.CODIGO;
        }
        throw new IllegalArgumentException("orden inválido: " + orden);
    }

    public static boolean esValido(String codigo) {
        for (int i = 0; i < CANTIDAD; i++) {
            if (codigoPorOrden(i).equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    public static Habilidad crear(String codigo) {
        if (HabilidadCuracion.CODIGO.equals(codigo)) {
            return new HabilidadCuracion();
        }
        if (HabilidadGolpePotente.CODIGO.equals(codigo)) {
            return new HabilidadGolpePotente();
        }
        if (HabilidadEscape.CODIGO.equals(codigo)) {
            return new HabilidadEscape();
        }
        if (HabilidadFuria.CODIGO.equals(codigo)) {
            return new HabilidadFuria();
        }
        if (HabilidadSavia.CODIGO.equals(codigo)) {
            return new HabilidadSavia();
        }
        if (HabilidadVeneno.CODIGO.equals(codigo)) {
            return new HabilidadVeneno();
        }
        if (HabilidadEscudazo.CODIGO.equals(codigo)) {
            return new HabilidadEscudazo();
        }
        if (HabilidadGrito.CODIGO.equals(codigo)) {
            return new HabilidadGrito();
        }
        if (HabilidadAliento.CODIGO.equals(codigo)) {
            return new HabilidadAliento();
        }
        if (HabilidadCanalizar.CODIGO.equals(codigo)) {
            return new HabilidadCanalizar();
        }
        if (HabilidadMaldicion.CODIGO.equals(codigo)) {
            return new HabilidadMaldicion();
        }
        if (HabilidadZarzas.CODIGO.equals(codigo)) {
            return new HabilidadZarzas();
        }
        if (HabilidadCorteza.CODIGO.equals(codigo)) {
            return new HabilidadCorteza();
        }
        if (HabilidadPunalada.CODIGO.equals(codigo)) {
            return new HabilidadPunalada();
        }
        if (HabilidadRobo.CODIGO.equals(codigo)) {
            return new HabilidadRobo();
        }
        throw new IllegalArgumentException("habilidad desconocida: " + codigo);
    }
}
