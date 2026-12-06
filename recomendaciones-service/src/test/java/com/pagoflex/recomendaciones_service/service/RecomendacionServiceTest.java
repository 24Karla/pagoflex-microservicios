package com.pagoflex.recomendaciones_service.service;

import com.pagoflex.recomendaciones_service.dto.RecomendacionRequest;
import com.pagoflex.recomendaciones_service.model.RecomendacionOrganizacion;
import com.pagoflex.recomendaciones_service.repository.RecomendacionRepository;
import org.junit.jupiter.api.BeforeEach; import org.junit.jupiter.api.Test; import org.springframework.web.server.ResponseStatusException;
import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

class RecomendacionServiceTest {
    private RecomendacionRepository repository; private RecomendacionService service;
    @BeforeEach void setUp(){repository=mock(RecomendacionRepository.class);service=new RecomendacionService(repository);}
    private RecomendacionRequest request(String estado,Boolean permiso){return new RecomendacionRequest(2L," Org "," Persona ",permiso,estado,null,null);}
    @Test void listaConYSinFiltro(){when(repository.findAll()).thenReturn(List.of());when(repository.findByAgenteIdOrderByFechaCreacionMillisDesc(2L)).thenReturn(List.of());service.listar(null);service.listar(2L);verify(repository).findAll();verify(repository).findByAgenteIdOrderByFechaCreacionMillisDesc(2L);}
    @Test void creaNormalizandoYAsignandoEstadoInicial(){when(repository.save(any())).thenAnswer(i->i.getArgument(0));RecomendacionOrganizacion r=service.crear(request(null,true));assertEquals("Org",r.getOrganizacion());assertEquals("Persona",r.getContacto());assertEquals("Recibida",r.getEstado());assertTrue(r.getFechaCreacionMillis()>0);assertEquals(r.getFechaCreacionMillis(),r.getFechaActualizacionMillis());}
    @Test void exigeDatosAutorizacionYEstadoValido(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(null)).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(request(null,false))).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(request("No existe",true))).getStatusCode().value());}
    @Test void actualizaYEliminaRegistroExistente(){RecomendacionOrganizacion old=RecomendacionOrganizacion.builder().id(4L).fechaCreacionMillis(100L).build();when(repository.findById(4L)).thenReturn(Optional.of(old));when(repository.save(any())).thenAnswer(i->i.getArgument(0));RecomendacionOrganizacion updated=service.actualizar(4L,request("Contactada",true));assertEquals(100L,updated.getFechaCreacionMillis());assertEquals(4L,updated.getId());service.eliminar(4L);verify(repository).delete(old);when(repository.findById(5L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtener(5L)).getStatusCode().value());}
}
