package com.pagoflex.roles_service.service;

import com.pagoflex.roles_service.model.Rol;
import com.pagoflex.roles_service.repository.RolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RolServiceTest {
    private RolRepository repository;
    private RolService service;

    @BeforeEach void setUp() { repository = mock(RolRepository.class); service = new RolService(repository); }

    @Test void listaRoles() {
        List<Rol> roles = List.of(Rol.builder().nombre("Agente").build());
        when(repository.findAll()).thenReturn(roles);
        assertSame(roles, service.listar());
    }

    @Test void obtieneRolExistente() {
        Rol rol = Rol.builder().nombre("Agente").build();
        when(repository.findById(1L)).thenReturn(Optional.of(rol));
        assertSame(rol, service.obtener(1L));
    }

    @Test void rolInexistenteDevuelve404() {
        when(repository.findById(8L)).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.obtener(8L)).getStatusCode().value());
    }
}
