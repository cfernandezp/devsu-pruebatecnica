package com.pruebadevsu.cuentas.service;

import com.pruebadevsu.cuentas.dto.ReporteDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface ReporteService {

    List<ReporteDTO> generarEstadoCuenta(Long clienteId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
