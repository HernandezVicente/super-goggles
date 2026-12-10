package org.example.supergoggles.service;

import org.example.supergoggles.dto.CompraConvertidaDto;
import org.example.supergoggles.dto.ComprasPorUnidadResponse;
import org.example.supergoggles.exception.RecursoNoEncontradoException;
import org.example.supergoggles.model.CompraCsv;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CompraService {

    private final CsvCompraReader csvReader;
    private final MindicadorClient mindicadorClient;

    public CompraService(CsvCompraReader csvReader, MindicadorClient mindicadorClient) {
        this.csvReader = csvReader;
        this.mindicadorClient = mindicadorClient;
    }

    public ComprasPorUnidadResponse obtenerComprasPorUnidad(String unidadParam) {
        String indicador = mindicadorClient.normalizarIndicador(unidadParam);
        // En el enunciado: GET /compras/uf -> "unidad": "UF", GET /compras/dolar -> "unidad": "USD"
        String unidadSalida = "uf".equals(indicador) ? "UF" : "USD";

        List<CompraCsv> todasLasCompras = csvReader.leerCompras();
        List<CompraConvertidaDto> convertidas = new ArrayList<>();
        long totalPesos = 0L;

        for (CompraCsv compra : todasLasCompras) {
            String unidadCsvNormalizada = compra.unidad().trim().toLowerCase();
            boolean coincide = ("uf".equals(indicador) && "uf".equals(unidadCsvNormalizada))
                    || ("dolar".equals(indicador)
                    && ("dolar".equals(unidadCsvNormalizada) || "usd".equals(unidadCsvNormalizada)));

            if (coincide) {
                BigDecimal valorUnidad = mindicadorClient.obtenerValorEnFecha(indicador, compra.fecha());
                long montoPesos = calcularMontoPesosRedondeado(compra.monto(), valorUnidad);
                totalPesos += montoPesos;

                convertidas.add(new CompraConvertidaDto(
                        compra.id(),
                        compra.producto(),
                        compra.monto(),
                        null,
                        compra.fecha(),
                        valorUnidad,
                        montoPesos
                ));
            }
        }

        return new ComprasPorUnidadResponse(unidadSalida, convertidas, totalPesos);
    }

    public CompraConvertidaDto obtenerDetalleCompra(int id) {
        CompraCsv compra = csvReader.leerCompras().stream()
                .filter(c -> c.id() == id)
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una compra con id " + id));

        String indicador = mindicadorClient.normalizarIndicador(compra.unidad());
        String unidadSalida = "uf".equals(indicador) ? "UF" : "USD";
        BigDecimal valorUnidad = mindicadorClient.obtenerValorEnFecha(indicador, compra.fecha());
        long montoPesos = calcularMontoPesosRedondeado(compra.monto(), valorUnidad);

        return new CompraConvertidaDto(
                compra.id(),
                compra.producto(),
                compra.monto(),
                unidadSalida,
                compra.fecha(),
                valorUnidad,
                montoPesos
        );
    }

    private long calcularMontoPesosRedondeado(BigDecimal monto, BigDecimal valorUnidad) {
        return monto.multiply(valorUnidad)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}