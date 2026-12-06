package com.pagoflex.empresas_service.service;

import com.pagoflex.empresas_service.dto.EmpresaRequest;
import com.pagoflex.empresas_service.model.Empresa;
import com.pagoflex.empresas_service.repository.EmpresaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpresaServiceTest {
    private EmpresaRepository repository; private EmpresaService service;
    @BeforeEach void setUp() { repository=mock(EmpresaRepository.class); service=new EmpresaService(repository); }
    @Test void listaConFiltrosYListaCompleta() {
        when(repository.findByEjecutivoId(1L)).thenReturn(List.of()); when(repository.findByCuentaDemoId(2L)).thenReturn(List.of()); when(repository.findAll()).thenReturn(List.of());
        service.listar(1L,null); service.listar(null,2L); service.listar(null,null);
        verify(repository).findByEjecutivoId(1L); verify(repository).findByCuentaDemoId(2L); verify(repository).findAll();
    }
    @Test void creaConValoresPorDefecto() {
        when(repository.save(any())).thenAnswer(i->i.getArgument(0));
        Empresa e=service.crear(new EmpresaRequest(" Acme ",null,5L,null,null,null,null));
        assertEquals("Acme",e.getNombre()); assertEquals(0L,e.getRecargoFijoClp()); assertEquals("",e.getTelefonoContacto());
    }
    @Test void rechazaEntradaInvalida() {
        assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(null)).getStatusCode().value());
        assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(new EmpresaRequest("X",-1L,null,null,null,null,null))).getStatusCode().value());
    }
    @Test void actualizaYEliminaSoloSiExiste() {
        Empresa existente=Empresa.builder().id(7L).build(); when(repository.findById(7L)).thenReturn(Optional.of(existente)); when(repository.save(any())).thenAnswer(i->i.getArgument(0));
        assertEquals(7L,service.actualizar(7L,new EmpresaRequest(" Nueva ",0L,null,null,false," 1 ",null)).getId());
        service.eliminar(7L); verify(repository).delete(existente);
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtener(9L)).getStatusCode().value());
    }
}
