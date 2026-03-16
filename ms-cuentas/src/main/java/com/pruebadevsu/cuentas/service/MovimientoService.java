package com.pruebadevsu.cuentas.service;

import com.pruebadevsu.cuentas.dto.MovimientoDTO;

import java.util.List;

public interface MovimientoService {

    List<MovimientoDTO> listarPorCuenta(Long cuentaId);

    MovimientoDTO registrar(MovimientoDTO dto);

    MovimientoDTO actualizar(Long id, MovimientoDTO dto);
}
