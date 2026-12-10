package org.example.supergoggles.controller;

import org.example.supergoggles.dto.CompraConvertidaDto;
import org.example.supergoggles.dto.ComprasPorUnidadResponse;
import org.example.supergoggles.service.CompraService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compras")
public class CompraController {

    private final CompraService compraService;

    public CompraController(CompraService compraService) {
        this.compraService = compraService;
    }

    // Desafío 1: GET /compras/uf o GET /compras/dolar
    @GetMapping("/{unidad}")
    public ComprasPorUnidadResponse porUnidad(@PathVariable String unidad) {
        return compraService.obtenerComprasPorUnidad(unidad);
    }

    // Desafío 2: GET /compras/detalle/{id}
    @GetMapping("/detalle/{id}")
    public CompraConvertidaDto detalle(@PathVariable int id) {
        return compraService.obtenerDetalleCompra(id);
    }
}