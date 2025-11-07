package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import entidades.TemperaturasCiudades;

public class TemperaturaServicio {
    public static List<TemperaturasCiudades> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("d/M/yyyy");
        try {
            Stream<String> lineas = Files.lines(Paths.get(nombreArchivo));

            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new TemperaturasCiudades(textos[0],
                            LocalDate.parse(textos[1], formatoFecha),
                            Double.parseDouble(textos[2])))
                    .collect(Collectors.toList());

        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    public static List<String> getCiudad(List<TemperaturasCiudades> ciudad) {
        return ciudad.stream()
                .map(TemperaturasCiudades::getCiudad) 
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public static List<TemperaturasCiudades> filtrar(String ciudad, LocalDate desde, LocalDate hasta,
            List<TemperaturasCiudades> ciudades) {
        return ciudades.stream()
                .filter(item -> item.getCiudad().equals(ciudad)
                        && !item.getFecha().isBefore(desde) &&
                        !item.getFecha().isAfter(hasta))
                .collect(Collectors.toList());

    }

    public static Map<LocalDate, Double> extraer(List<TemperaturasCiudades> ciudad) {
        return ciudad.stream()
                .collect(Collectors.toMap(TemperaturasCiudades::getFecha, TemperaturasCiudades::getTemperatura));
    }

    public static Map<String, Double> promedioPorCiudad(List<TemperaturasCiudades> registros, LocalDate desde,
            LocalDate hasta) {
        return registros.stream()
                .filter(r -> !r.getFecha().isBefore(desde) && !r.getFecha().isAfter(hasta))
                .collect(Collectors.groupingBy(
                        TemperaturasCiudades::getCiudad,
                        Collectors.averagingDouble(TemperaturasCiudades::getTemperatura)));
    }

    public static Map<String, TemperaturasCiudades> ciudadMasYMenosCalurosa(
        List<TemperaturasCiudades> registros, LocalDate fecha) {

    Map<String, Double> temperaturasPorCiudad = registros.stream()
            .filter(t -> t.getFecha().equals(fecha))
            .collect(Collectors.toMap(
                    TemperaturasCiudades::getCiudad,
                    TemperaturasCiudades::getTemperatura
            ));

    if (temperaturasPorCiudad.isEmpty()) {
        return Collections.emptyMap();
    }
    //encontrar ciudad mas y menos calurosa
    Map.Entry<String, Double> masCalurosa = Collections.max(
            temperaturasPorCiudad.entrySet(), Map.Entry.comparingByValue());
    Map.Entry<String, Double> menosCalurosa = Collections.min(
            temperaturasPorCiudad.entrySet(), Map.Entry.comparingByValue());

    Map<String, TemperaturasCiudades> resultado = new HashMap<>();
    resultado.put("masCalurosa", new TemperaturasCiudades(
            masCalurosa.getKey(), fecha, masCalurosa.getValue()));
    resultado.put("menosCalurosa", new TemperaturasCiudades(
            menosCalurosa.getKey(), fecha, menosCalurosa.getValue()));

    return resultado;
}

}
