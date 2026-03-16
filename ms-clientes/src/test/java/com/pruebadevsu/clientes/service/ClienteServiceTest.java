package com.pruebadevsu.clientes.service;

import com.pruebadevsu.clientes.config.RabbitMQConfig;
import com.pruebadevsu.clientes.dto.ClienteDTO;
import com.pruebadevsu.clientes.exception.RecursoNoEncontradoException;
import com.pruebadevsu.clientes.model.Cliente;
import com.pruebadevsu.clientes.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    void crearCliente_deberiaRetornarClienteCreado() {
        ClienteDTO dto = ClienteDTO.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .clienteid("joselema")
                .contrasena("1234")
                .estado(true)
                .build();

        Cliente clienteGuardado = new Cliente();
        clienteGuardado.setId(1L);
        clienteGuardado.setNombre("Jose Lema");
        clienteGuardado.setGenero("Masculino");
        clienteGuardado.setEdad(30);
        clienteGuardado.setIdentificacion("1234567890");
        clienteGuardado.setDireccion("Otavalo sn y principal");
        clienteGuardado.setTelefono("098254785");
        clienteGuardado.setClienteid("joselema");
        clienteGuardado.setContrasena("1234");
        clienteGuardado.setEstado(true);

        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteGuardado);

        ClienteDTO resultado = clienteService.crear(dto);

        assertNotNull(resultado);
        assertEquals("Jose Lema", resultado.getNombre());
        assertEquals("joselema", resultado.getClienteid());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void obtenerPorId_clienteNoExiste_deberiaLanzarExcepcion() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> {
            clienteService.obtenerPorId(99L);
        });
    }

    @Test
    void eliminarCliente_deberiaEliminarYPublicarEvento() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setClienteid("joselema");
        cliente.setNombre("Jose Lema");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        clienteService.eliminar(1L);

        verify(clienteRepository).deleteById(1L);
        verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                "1"
        );
    }

}
