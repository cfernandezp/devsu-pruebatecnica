package com.pruebadevsu.cuentas.controller;

import com.pruebadevsu.cuentas.dto.MovimientoDTO;
import com.pruebadevsu.cuentas.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    public ResponseEntity<List<MovimientoDTO>> listarPorCuenta(@RequestParam Long cuentaId) {
        return ResponseEntity.ok(movimientoService.listarPorCuenta(cuentaId));
    }

    @PostMapping
    public ResponseEntity<MovimientoDTO> registrar(@Valid @RequestBody MovimientoDTO movimientoDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(movimientoDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoDTO> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody MovimientoDTO movimientoDTO) {
        return ResponseEntity.ok(movimientoService.actualizar(id, movimientoDTO));
    }
}
