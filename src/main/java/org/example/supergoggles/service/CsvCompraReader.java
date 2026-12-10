package org.example.supergoggles.service;

import org.example.supergoggles.exception.RecursoNoEncontradoException;
import org.example.supergoggles.model.CompraCsv;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CsvCompraReader {

    private final Path csvPath;

    public CsvCompraReader(@Value("${app.csv-path}") String csvPathStr) {
        // Toma la ruta definida en CSV_PATH (ej. /app/data/compras.csv o compras.csv)
        this.csvPath = Path.of(csvPathStr);
    }

    public List<CompraCsv> leerCompras() {
        if (!Files.exists(csvPath)) {
            throw new RecursoNoEncontradoException(
                    "No se encontró el archivo CSV en la ruta: " + csvPath.toAbsolutePath());
        }

        List<CompraCsv> compras = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }

                // Salta la cabecera si la primera fila empieza con "id,"
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().startsWith("id,")) {
                        continue;
                    }
                }

                // Divide por coma: id,producto,monto,unidad,fecha
                String[] partes = linea.split(",", -1);
                if (partes.length < 5) {
                    throw new IllegalArgumentException("Fila CSV inválida: " + linea);
                }

                int id = Integer.parseInt(partes[0].trim());
                String producto = partes[1].trim();
                BigDecimal monto = new BigDecimal(partes[2].trim());
                String unidad = partes[3].trim();
                LocalDate fecha = LocalDate.parse(partes[4].trim()); // formato yyyy-mm-dd

                compras.add(new CompraCsv(id, producto, monto, unidad, fecha));
            }
        } catch (IOException e) {
            throw new RecursoNoEncontradoException("Error al leer el archivo CSV: " + e.getMessage());
        }

        // Conserva exactamente el orden de aparición en el CSV
        return compras;
    }
}