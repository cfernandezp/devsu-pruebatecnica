package com.pruebadevsu.cuentas.service.impl;

import com.pruebadevsu.cuentas.client.ClienteClient;
import com.pruebadevsu.cuentas.dto.ReporteDTO;
import com.pruebadevsu.cuentas.entity.Movimiento;
import com.pruebadevsu.cuentas.repository.MovimientoRepository;
import com.pruebadevsu.cuentas.service.ReporteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReporteServiceImpl implements ReporteService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MovimientoRepository movimientoRepository;
    private final ClienteClient clienteClient;

    public ReporteServiceImpl(MovimientoRepository movimientoRepository,
                              ClienteClient clienteClient) {
        this.movimientoRepository = movimientoRepository;
        this.clienteClient = clienteClient;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> generarEstadoCuenta(Long clienteId,
                                                 LocalDateTime fechaInicio,
                                                 LocalDateTime fechaFin) {
        Map<String, Object> datosCliente = clienteClient.obtenerCliente(clienteId);
        String nombreCliente = datosCliente.getOrDefault("nombre", "Desconocido").toString();

        List<Movimiento> movimientos = movimientoRepository
                .findByCuentaClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);

        return movimientos.stream()
                .map(mov -> ReporteDTO.builder()
                        .fecha(mov.getFecha().format(FORMATTER))
                        .cliente(nombreCliente)
                        .numeroCuenta(mov.getCuenta().getNumeroCuenta())
                        .tipo(mov.getCuenta().getTipoCuenta())
                        .saldoInicial(mov.getCuenta().getSaldoInicial())
                        .estado(mov.getCuenta().getEstado())
                        .movimiento(mov.getValor())
                        .saldoDisponible(mov.getSaldo())
                        .build())
                .collect(Collectors.toList());
    }
}
