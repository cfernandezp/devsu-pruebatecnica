package com.pruebadevsu.cuentas;

import com.pruebadevsu.cuentas.dto.MovimientoDTO;
import com.pruebadevsu.cuentas.entity.Cuenta;
import com.pruebadevsu.cuentas.repository.CuentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration",
        "cliente.service.url=http://localhost:8081"
})
class MovimientoControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CuentaRepository cuentaRepository;

    @BeforeEach
    void setUp() {
        cuentaRepository.deleteAll();
    }

    @Test
    void registrarMovimiento_deposito_deberiaActualizarSaldo() {
        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta("478758")
                .tipoCuenta("Ahorros")
                .saldoInicial(2000.0)
                .saldoDisponible(2000.0)
                .estado(true)
                .clienteId(1L)
                .build();
        cuentaRepository.save(cuenta);

        MovimientoDTO movimiento = MovimientoDTO.builder()
                .tipoMovimiento("Deposito")
                .valor(500.0)
                .numeroCuenta("478758")
                .build();

        ResponseEntity<MovimientoDTO> response = restTemplate
                .postForEntity("/movimientos", movimiento, MovimientoDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Deposito", response.getBody().getTipoMovimiento());

        Cuenta cuentaActualizada = cuentaRepository.findByNumeroCuenta("478758").orElseThrow();
        assertEquals(2500.0, cuentaActualizada.getSaldoDisponible());
    }

    @Test
    void registrarMovimiento_retiroSinSaldo_deberiaRetornar400() {
        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta("585545")
                .tipoCuenta("Corriente")
                .saldoInicial(0.0)
                .saldoDisponible(0.0)
                .estado(true)
                .clienteId(1L)
                .build();
        cuentaRepository.save(cuenta);

        MovimientoDTO movimiento = MovimientoDTO.builder()
                .tipoMovimiento("Retiro")
                .valor(100.0)
                .numeroCuenta("585545")
                .build();

        @SuppressWarnings("rawtypes")
        ResponseEntity<Map> response = restTemplate
                .postForEntity("/movimientos", movimiento, Map.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Saldo no disponible", response.getBody().get("mensaje"));
    }
}
