package com.pruebadevsu.cuentas.controller;

import com.pruebadevsu.cuentas.dto.ReporteDTO;
import com.pruebadevsu.cuentas.service.ReporteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping
    public ResponseEntity<List<ReporteDTO>> generarReporte(@RequestParam Long cliente,
                                                            @RequestParam String fecha) {
        // formato: dd/MM/yyyy-dd/MM/yyyy ej: 01/01/2022-31/12/2026
        String[] rango = fecha.split("-", 2);
        LocalDateTime fechaInicio = LocalDate.parse(rango[0].trim(), FORMATTER).atStartOfDay();
        LocalDateTime fechaFin = LocalDate.parse(rango[1].trim(), FORMATTER).atTime(23, 59, 59);

        List<ReporteDTO> reporte = reporteService.generarEstadoCuenta(cliente, fechaInicio, fechaFin);
        return ResponseEntity.ok(reporte);
    }
}
