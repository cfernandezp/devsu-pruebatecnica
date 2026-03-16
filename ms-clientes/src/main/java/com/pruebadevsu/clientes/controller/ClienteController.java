package com.pruebadevsu.clientes.controller;

import com.pruebadevsu.clientes.dto.ClienteDTO;
import com.pruebadevsu.clientes.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarTodos() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> crear(@Valid @RequestBody ClienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> actualizar(@PathVariable Long id, @Valid @RequestBody ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.actualizar(id, dto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDTO> actualizarParcial(@PathVariable Long id, @RequestBody ClienteDTO dto) {
        // TODO: se podria usar un mapper o reflection para no tener que hacer esto manual
        ClienteDTO actual = clienteService.obtenerPorId(id);

        if (dto.getNombre() != null) actual.setNombre(dto.getNombre());
        if (dto.getGenero() != null) actual.setGenero(dto.getGenero());
        if (dto.getEdad() != null) actual.setEdad(dto.getEdad());
        if (dto.getIdentificacion() != null) actual.setIdentificacion(dto.getIdentificacion());
        if (dto.getDireccion() != null) actual.setDireccion(dto.getDireccion());
        if (dto.getTelefono() != null) actual.setTelefono(dto.getTelefono());
        if (dto.getClienteid() != null) actual.setClienteid(dto.getClienteid());
        if (dto.getContrasena() != null) actual.setContrasena(dto.getContrasena());
        if (dto.getEstado() != null) actual.setEstado(dto.getEstado());

        return ResponseEntity.ok(clienteService.actualizar(id, actual));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
