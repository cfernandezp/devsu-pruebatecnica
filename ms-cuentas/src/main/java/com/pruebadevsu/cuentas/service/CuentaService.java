package com.pruebadevsu.cuentas.service;

import com.pruebadevsu.cuentas.dto.CuentaDTO;

import java.util.List;

public interface CuentaService {

    List<CuentaDTO> listarTodas();

    CuentaDTO obtenerPorId(Long id);

    CuentaDTO crear(CuentaDTO dto);

    CuentaDTO actualizar(Long id, CuentaDTO dto);
}
