package com.pruebadevsu.clientes.service;

import com.pruebadevsu.clientes.dto.ClienteDTO;

import java.util.List;

public interface ClienteService {

    List<ClienteDTO> listarTodos();

    ClienteDTO obtenerPorId(Long id);

    ClienteDTO obtenerPorClienteid(String clienteid);

    ClienteDTO crear(ClienteDTO dto);

    ClienteDTO actualizar(Long id, ClienteDTO dto);

    void eliminar(Long id);

}
