package com.pruebadevsu.cuentas.service.impl;

import com.pruebadevsu.cuentas.dto.MovimientoDTO;
import com.pruebadevsu.cuentas.entity.Cuenta;
import com.pruebadevsu.cuentas.entity.Movimiento;
import com.pruebadevsu.cuentas.exception.RecursoNoEncontradoException;
import com.pruebadevsu.cuentas.exception.SaldoNoDisponibleException;
import com.pruebadevsu.cuentas.repository.CuentaRepository;
import com.pruebadevsu.cuentas.repository.MovimientoRepository;
import com.pruebadevsu.cuentas.service.MovimientoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    public MovimientoServiceImpl(MovimientoRepository movimientoRepository,
                                 CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDTO> listarPorCuenta(Long cuentaId) {
        return movimientoRepository.findByCuentaId(cuentaId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MovimientoDTO registrar(MovimientoDTO dto) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(dto.getNumeroCuenta())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cuenta no encontrada: " + dto.getNumeroCuenta()));

        double nuevoSaldo = cuenta.getSaldoDisponible();
        if ("Retiro".equalsIgnoreCase(dto.getTipoMovimiento())) {
            nuevoSaldo -= dto.getValor();
        } else {
            nuevoSaldo += dto.getValor();
        }

        if (nuevoSaldo < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = Movimiento.builder()
                .fecha(LocalDateTime.now())
                .tipoMovimiento(dto.getTipoMovimiento())
                .valor(dto.getValor())
                .saldo(nuevoSaldo)
                .cuenta(cuenta)
                .build();

        movimiento = movimientoRepository.save(movimiento);
        return mapToDTO(movimiento);
    }

    @Override
    @Transactional
    public MovimientoDTO actualizar(Long id, MovimientoDTO dto) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Movimiento no encontrado con id: " + id));

        Cuenta cuenta = movimiento.getCuenta();

        // revertir saldo del movimiento anterior antes de aplicar el nuevo
        double saldoRevertido = cuenta.getSaldoDisponible();
        if ("Retiro".equalsIgnoreCase(movimiento.getTipoMovimiento())) {
            saldoRevertido += movimiento.getValor();
        } else {
            saldoRevertido -= movimiento.getValor();
        }

        double nuevoSaldo;
        if ("Retiro".equalsIgnoreCase(dto.getTipoMovimiento())) {
            nuevoSaldo = saldoRevertido - dto.getValor();
        } else {
            nuevoSaldo = saldoRevertido + dto.getValor();
        }

        if (nuevoSaldo < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        movimiento.setTipoMovimiento(dto.getTipoMovimiento());
        movimiento.setValor(dto.getValor());
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setFecha(LocalDateTime.now());

        movimiento = movimientoRepository.save(movimiento);
        return mapToDTO(movimiento);
    }

    private MovimientoDTO mapToDTO(Movimiento movimiento) {
        return MovimientoDTO.builder()
                .fecha(movimiento.getFecha().toString())
                .tipoMovimiento(movimiento.getTipoMovimiento())
                .valor(movimiento.getValor())
                .numeroCuenta(movimiento.getCuenta().getNumeroCuenta())
                .build();
    }
}
