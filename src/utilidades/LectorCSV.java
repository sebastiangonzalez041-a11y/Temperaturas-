package utilidades;

import entidades.Temperatura;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

public class LectorCSV {

    public static List<Temperatura> cargarDatos(String ruta) {
        try {
            return Files.lines(Paths.get(ruta))
                    .skip(1) // saltar encabezado
                    .map(linea -> linea.split(","))
                    .map(valores -> new Temperatura(
                            valores[0],
                            valores[1],
                            Double.parseDouble(valores[2])
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Error leyendo archivo: " + e.getMessage());
            return List.of();
        }
    }
}
