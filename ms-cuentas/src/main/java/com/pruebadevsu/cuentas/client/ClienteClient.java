package com.pruebadevsu.cuentas.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
public class ClienteClient {

    private final RestTemplate restTemplate;
    private final String clienteServiceUrl;

    public ClienteClient(RestTemplate restTemplate,
                         @Value("${cliente.service.url}") String clienteServiceUrl) {
        this.restTemplate = restTemplate;
        this.clienteServiceUrl = clienteServiceUrl;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerCliente(Long clienteId) {
        try {
            String url = clienteServiceUrl + "/clientes/" + clienteId;
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception ex) {
            log.error("No se pudo conectar con el servicio de clientes: {}", ex.getMessage());
            return Map.of("nombre", "Cliente no disponible");
        }
    }
}
