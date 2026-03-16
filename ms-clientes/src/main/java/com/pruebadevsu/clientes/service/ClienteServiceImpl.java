package com.pruebadevsu.clientes.service;

import com.pruebadevsu.clientes.config.RabbitMQConfig;
import com.pruebadevsu.clientes.dto.ClienteDTO;
import com.pruebadevsu.clientes.exception.RecursoNoEncontradoException;
import com.pruebadevsu.clientes.model.Cliente;
import com.pruebadevsu.clientes.repository.ClienteRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final RabbitTemplate rabbitTemplate;

    public ClienteServiceImpl(ClienteRepository clienteRepository, RabbitTemplate rabbitTemplate) {
        this.clienteRepository = clienteRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteDTO obtenerPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id: " + id));
        return mapToDTO(cliente);
    }

    @Override
    public ClienteDTO obtenerPorClienteid(String clienteid) {
        Cliente cliente = clienteRepository.findByClienteid(clienteid)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con clienteid: " + clienteid));
        return mapToDTO(cliente);
    }

    @Override
    public ClienteDTO crear(ClienteDTO dto) {
        Cliente cliente = mapToEntity(dto);
        Cliente guardado = clienteRepository.save(cliente);
        return mapToDTO(guardado);
    }

    @Override
    public ClienteDTO actualizar(Long id, ClienteDTO dto) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id: " + id));

        existente.setNombre(dto.getNombre());
        existente.setGenero(dto.getGenero());
        existente.setEdad(dto.getEdad());
        existente.setIdentificacion(dto.getIdentificacion());
        existente.setDireccion(dto.getDireccion());
        existente.setTelefono(dto.getTelefono());
        existente.setClienteid(dto.getClienteid());
        existente.setContrasena(dto.getContrasena());
        existente.setEstado(dto.getEstado());

        Cliente actualizado = clienteRepository.save(existente);
        return mapToDTO(actualizado);
    }

    @Override
    public void eliminar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id: " + id));

        clienteRepository.deleteById(id);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                String.valueOf(cliente.getId())
        );
    }

    private Cliente mapToEntity(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setClienteid(dto.getClienteid());
        cliente.setContrasena(dto.getContrasena());
        cliente.setEstado(dto.getEstado());
        return cliente;
    }

    private ClienteDTO mapToDTO(Cliente cliente) {
        return ClienteDTO.builder()
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .clienteid(cliente.getClienteid())
                .contrasena(cliente.getContrasena())
                .estado(cliente.getEstado())
                .build();
    }

}
