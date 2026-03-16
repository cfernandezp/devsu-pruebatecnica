package com.pruebadevsu.cuentas.event;

import com.pruebadevsu.cuentas.entity.Cuenta;
import com.pruebadevsu.cuentas.repository.CuentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClienteEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClienteEventListener.class);

    private final CuentaRepository cuentaRepository;

    public ClienteEventListener(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @RabbitListener(queues = "cliente.queue")
    public void procesarClienteEliminado(String mensaje) {
        try {
            Long clienteId = Long.parseLong(mensaje.trim());
            log.info("Evento recibido: cliente eliminado con id {}", clienteId);

            List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
            cuentas.forEach(cuenta -> cuenta.setEstado(false));
            cuentaRepository.saveAll(cuentas);

            log.info("Se desactivaron {} cuentas del cliente {}", cuentas.size(), clienteId);
        } catch (NumberFormatException ex) {
            log.error("Error al procesar mensaje de cliente eliminado: {}", mensaje);
        }
    }
}
