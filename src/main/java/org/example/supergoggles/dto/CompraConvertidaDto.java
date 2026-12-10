package org.example.supergoggles.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraConvertidaDto(
        int id,
        String producto,
        BigDecimal monto,
        String unidad, // Se incluye en detalle; en /compras/{unidad} puede omitirse o mantenerse según se requiera
        LocalDate fecha,
        @JsonProperty("valor_unidad") BigDecimal valorUnidad,
        @JsonProperty("monto_pesos") long montoPesos
) {
    // Constructor auxiliar sin "unidad" para el listado por unidad
    public static CompraConvertidaDto paraListado(
            int id,
            String producto,
            BigDecimal monto,
            LocalDate fecha,
            BigDecimal valorUnidad,
            long montoPesos
    ) {
        return new CompraConvertidaDto(id, producto, monto, null, fecha, valorUnidad, montoPesos);
    }
}