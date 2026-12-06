package com.pagoflex.reportes_service.service;

import com.pagoflex.reportes_service.dto.ActualizarReporteRequest; import com.pagoflex.reportes_service.dto.CrearReporteRequest;
import com.pagoflex.reportes_service.model.ReporteIncidencia; import com.pagoflex.reportes_service.repository.ReporteRepository;
import org.junit.jupiter.api.BeforeEach; import org.junit.jupiter.api.Test; import org.springframework.web.server.ResponseStatusException;
import java.util.List; import java.util.Optional; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

class ReporteServiceTest {
    private ReporteRepository repository; private ReporteService service;
    @BeforeEach void setUp(){repository=mock(ReporteRepository.class);service=new ReporteService(repository);}
    @Test void listaFiltradaOPorDefecto(){when(repository.findByUsuarioIdOrderByFechaCreacionMillisDesc(1L)).thenReturn(List.of());when(repository.findByAgenteAsignadoIdOrderByFechaCreacionMillisDesc(2L)).thenReturn(List.of());when(repository.findAll()).thenReturn(List.of());service.listar(1L,2L);service.listar(null,2L);service.listar(null,null);verify(repository).findByUsuarioIdOrderByFechaCreacionMillisDesc(1L);verify(repository).findByAgenteAsignadoIdOrderByFechaCreacionMillisDesc(2L);verify(repository).findAll();}
    @Test void creaConEstadoAbierto(){when(repository.save(any())).thenAnswer(i->i.getArgument(0));ReporteIncidencia r=service.crear(new CrearReporteRequest(1L,null,null," Pago "," Error ",null,true));assertEquals("Pago",r.getTipo());assertEquals("Error",r.getDescripcion());assertEquals("Abierto",r.getEstado());assertNull(r.getRespuesta());}
    @Test void validaCreacionYEstadoDeActualizacion(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(null)).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.crear(new CrearReporteRequest(1L,null,null," ","texto",null,null))).getStatusCode().value());when(repository.findById(1L)).thenReturn(Optional.of(ReporteIncidencia.builder().id(1L).build()));assertEquals(400,assertThrows(ResponseStatusException.class,()->service.actualizar(1L,new ActualizarReporteRequest(null,"incorrecto",null))).getStatusCode().value());}
    @Test void actualizaYBuscaReporte(){ReporteIncidencia r=ReporteIncidencia.builder().id(1L).build();when(repository.findById(1L)).thenReturn(Optional.of(r));when(repository.save(any())).thenAnswer(i->i.getArgument(0));assertEquals("Resuelto",service.actualizar(1L,new ActualizarReporteRequest(3L,"Resuelto","Listo")).getEstado());assertEquals(1L,service.obtener(1L).getId());when(repository.findById(9L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtener(9L)).getStatusCode().value());}
}
