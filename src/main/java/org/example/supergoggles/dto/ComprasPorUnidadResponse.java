package org.example.supergoggles.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ComprasPorUnidadResponse(
        String unidad,
        List<CompraConvertidaDto> compras,
        @JsonProperty("total_pesos") long totalPesos
) {}