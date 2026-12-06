package com.pagoflex.compromisos_service.service;

import com.pagoflex.compromisos_service.dto.CompromisoRequest;
import com.pagoflex.compromisos_service.model.Compromiso;
import com.pagoflex.compromisos_service.repository.CompromisoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

class CompromisoServiceTest {
    private CompromisoRepository repository; private CompromisoService service;
    @BeforeEach void setUp(){repository=mock(CompromisoRepository.class);service=new CompromisoService(repository);}
    private CompromisoRequest request(String estado){return new CompromisoRequest(1L,2L,3L,"Empresa"," Ana "," Cuota ",1,3,1000L,5000L,estado,null,null,null);}
    @Test void aplicaFiltrosEnOrdenYListaTodos(){when(repository.findByUsuarioId(1L)).thenReturn(List.of());when(repository.findByAgenteId(2L)).thenReturn(List.of());when(repository.findByEmpresaId(3L)).thenReturn(List.of());when(repository.findAll()).thenReturn(List.of());service.listar(1L,2L,3L);service.listar(null,2L,3L);service.listar(null,null,3L);service.listar(null,null,null);verify(repository).findByUsuarioId(1L);verify(repository).findByAgenteId(2L);verify(repository).findByEmpresaId(3L);verify(repository).findAll();}
    @Test void creaConEstadoYRecargoPredeterminados(){when(repository.save(any())).thenAnswer(i->i.getArgument(0));Compromiso c=service.crear(request(null));assertEquals("Ana",c.getClienteNombre());assertEquals("Cuota",c.getConcepto());assertEquals("Pendiente",c.getEstado());assertEquals(0L,c.getRecargoClp());}
    @Test void rechazaCamposMontosYEstadoInvalidos(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(null)).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(request("invalido"))).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(new CompromisoRequest(1L,2L,3L,"E","A","C",4,2,10L,1L,null,null,null,null))).getStatusCode().value());}
    @Test void actualizaConservandoFechaYElimina(){Compromiso old=Compromiso.builder().id(9L).fechaCreacionMillis(123L).build();when(repository.findById(9L)).thenReturn(Optional.of(old));when(repository.save(any())).thenAnswer(i->i.getArgument(0));Compromiso update=service.actualizar(9L,request("Pagado"));assertEquals(9L,update.getId());assertEquals(123L,update.getFechaCreacionMillis());service.eliminar(9L);verify(repository).delete(old);when(repository.findById(8L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtener(8L)).getStatusCode().value());}
}
