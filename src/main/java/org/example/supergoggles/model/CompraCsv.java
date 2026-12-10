package org.example.supergoggles.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraCsv(
        int id,
        String producto,
        BigDecimal monto,
        String unidad,
        LocalDate fecha
) {}