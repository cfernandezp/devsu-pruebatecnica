package com.pruebadevsu.cuentas.service.impl;

import com.pruebadevsu.cuentas.dto.CuentaDTO;
import com.pruebadevsu.cuentas.entity.Cuenta;
import com.pruebadevsu.cuentas.exception.RecursoNoEncontradoException;
import com.pruebadevsu.cuentas.repository.CuentaRepository;
import com.pruebadevsu.cuentas.service.CuentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;

    public CuentaServiceImpl(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaDTO> listarTodas() {
        return cuentaRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaDTO obtenerPorId(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada con id: " + id));
        return mapToDTO(cuenta);
    }

    @Override
    @Transactional
    public CuentaDTO crear(CuentaDTO dto) {
        Cuenta cuenta = mapToEntity(dto);
        // saldo disponible arranca igual al inicial
        cuenta.setSaldoDisponible(dto.getSaldoInicial());
        cuenta = cuentaRepository.save(cuenta);
        return mapToDTO(cuenta);
    }

    @Override
    @Transactional
    public CuentaDTO actualizar(Long id, CuentaDTO dto) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada con id: " + id));

        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setEstado(dto.getEstado());
        cuenta.setClienteId(dto.getClienteId());

        cuenta = cuentaRepository.save(cuenta);
        return mapToDTO(cuenta);
    }

    private Cuenta mapToEntity(CuentaDTO dto) {
        return Cuenta.builder()
                .numeroCuenta(dto.getNumeroCuenta())
                .tipoCuenta(dto.getTipoCuenta())
                .saldoInicial(dto.getSaldoInicial())
                .estado(dto.getEstado())
                .clienteId(dto.getClienteId())
                .build();
    }

    private CuentaDTO mapToDTO(Cuenta cuenta) {
        return CuentaDTO.builder()
                .numeroCuenta(cuenta.getNumeroCuenta())
                .tipoCuenta(cuenta.getTipoCuenta())
                .saldoInicial(cuenta.getSaldoInicial())
                .estado(cuenta.getEstado())
                .clienteId(cuenta.getClienteId())
                .build();
    }
}
