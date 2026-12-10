package org.example.supergoggles.service;

import org.example.supergoggles.exception.RecursoNoEncontradoException;
import org.example.supergoggles.exception.UnidadInvalidaException;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MindicadorClient {

    // mindicador.cl usa formato dd-MM-yyyy en la consulta por fecha
    private static final DateTimeFormatter MINDICADOR_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final RestClient restClient;
    private final Map<String, BigDecimal> cacheValores = new ConcurrentHashMap<>();

    public MindicadorClient(RestClient mindicadorRestClient) {
        this.restClient = mindicadorRestClient;
    }

    /**
     * Traduce la unidad recibida en la URL ("uf" o "dolar") al código de mindicador.cl
     */
    public String normalizarIndicador(String unidadUrl) {
        if (unidadUrl == null) {
            throw new UnidadInvalidaException("Unidad no válida. Use 'uf' o 'dolar'.");
        }
        return switch (unidadUrl.trim().toLowerCase()) {
            case "uf" -> "uf";
            case "dolar", "usd" -> "dolar";
            default -> throw new UnidadInvalidaException(
                    "Unidad no soportada: '" + unidadUrl + "'. Use 'uf' o 'dolar'.");
        };
    }

    /**
     * Obtiene el valor en CLP del indicador ("uf" o "dolar") para una fecha dada.
     */
    public BigDecimal obtenerValorEnFecha(String indicador, LocalDate fecha) {
        String cacheKey = indicador + ":" + fecha;
        if (cacheValores.containsKey(cacheKey)) {
            return cacheValores.get(cacheKey);
        }

        String fechaFormateada = fecha.format(MINDICADOR_DATE_FORMAT);

        // 1. Intenta consultar directamente /{indicador}/{dd-MM-yyyy}
        JsonNode response = restClient.get()
                .uri("/{indicador}/{fecha}", indicador, fechaFormateada)
                .retrieve()
                .body(JsonNode.class);

        if (response != null && response.has("serie") && response.get("serie").isArray()
                && !response.get("serie").isEmpty()) {
            BigDecimal valor = new BigDecimal(
                    response.get("serie").get(0).get("valor").asText());
            cacheValores.put(cacheKey, valor);
            return valor;
        }

        // 2. Respaldo: consulta la serie anual /{indicador}/{año} y toma el valor más reciente <= fecha
        JsonNode serieAnual = restClient.get()
                .uri("/{indicador}/{anio}", indicador, fecha.getYear())
                .retrieve()
                .body(JsonNode.class);

        if (serieAnual != null && serieAnual.has("serie") && serieAnual.get("serie").isArray()) {
            for (JsonNode item : serieAnual.get("serie")) {
                if (!item.has("fecha") || !item.has("valor")) {
                    continue;
                }
                // La fecha en mindicador viene en ISO (ej. 2026-09-01T04:00:00.000Z)
                String fechaItemStr = item.get("fecha").asText().substring(0, 10);
                LocalDate fechaItem = LocalDate.parse(fechaItemStr);
                if (!fechaItem.isAfter(fecha)) {
                    BigDecimal valor = new BigDecimal(item.get("valor").asText());
                    cacheValores.put(cacheKey, valor);
                    return valor;
                }
            }
        }

        throw new RecursoNoEncontradoException(
                "No se encontró valor de " + indicador + " para la fecha " + fecha);
    }
}