import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

// Herramienta de la versión web: escribe ui/lista.txt con la ruta de cada imagen (.png) de la carpeta ui, para que el
// juego las precargue al arrancar. Uso: java web/ListarImagenes.java <carpeta ui>
public class ListarImagenes {
    public static void main(String[] args) throws IOException {
        Path ui = Paths.get(args[0]);
        List<String> rutas = new ArrayList<>();
        try (Stream<Path> archivos = Files.walk(ui)) {
            archivos.filter(p -> p.toString().toLowerCase().endsWith(".png")).forEach(p ->
                    rutas.add(ui.relativize(p).toString().replace('\\', '/')));
        }
        Collections.sort(rutas);
        Files.write(ui.resolve("lista.txt"), rutas, StandardCharsets.UTF_8);
        System.out.println(rutas.size() + " imagenes en la lista");
    }
}
