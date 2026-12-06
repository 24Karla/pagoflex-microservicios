package com.pagoflex.pagos_service.service;

import com.pagoflex.pagos_service.dto.RegistrarPagoRequest; import com.pagoflex.pagos_service.model.Pago;
import com.pagoflex.pagos_service.model.ComprobantePago; import com.pagoflex.pagos_service.repository.PagoRepository;
import com.pagoflex.pagos_service.repository.ComprobantePagoRepository; import org.junit.jupiter.api.BeforeEach; import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException; import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;

class PagoServiceTest {
    private PagoRepository pagos; private ComprobantePagoRepository comprobantes; private PagoService service;
    @BeforeEach void setUp(){pagos=mock(PagoRepository.class);comprobantes=mock(ComprobantePagoRepository.class);service=new PagoService(pagos,comprobantes);}
    @Test void listaPorUsuarioCompromisoOTodos(){when(pagos.findByUsuarioIdOrderByFechaMillisDesc(1L)).thenReturn(List.of());when(pagos.findByCompromisoIdOrderByFechaMillisDesc(2L)).thenReturn(List.of());when(pagos.findAll()).thenReturn(List.of());service.listar(1L,2L);service.listar(null,2L);service.listar(null,null);verify(pagos).findByUsuarioIdOrderByFechaMillisDesc(1L);verify(pagos).findByCompromisoIdOrderByFechaMillisDesc(2L);verify(pagos).findAll();}
    @Test void registraPagoYComprobante(){when(pagos.save(any())).thenAnswer(i->{Pago p=i.getArgument(0);p.setId(6L);return p;});when(comprobantes.save(any())).thenAnswer(i->i.getArgument(0));Pago pago=service.registrar(new RegistrarPagoRequest(4L,2L,3500L," Cuenta "," Tarjeta ",true));assertEquals("Registrado",pago.getEstado());assertEquals("Cuenta",pago.getConcepto());verify(comprobantes).save(argThat(c->c.getFolio().matches("PF-[A-F0-9]{12}")&&c.getCanal().equals("Tarjeta")&&c.getPagoId().equals(6L)));}
    @Test void rechazaPagoConDatosInvalidos(){assertEquals(400,assertThrows(ResponseStatusException.class,()->service.registrar(null)).getStatusCode().value());assertEquals(400,assertThrows(ResponseStatusException.class,()->service.registrar(new RegistrarPagoRequest(1L,null,0L,"x","y",null))).getStatusCode().value());}
    @Test void obtienePagoYComprobanteYDevuelve404CuandoFalta(){Pago pago=Pago.builder().id(1L).build();ComprobantePago comprobante=ComprobantePago.builder().pagoId(1L).build();when(pagos.findById(1L)).thenReturn(Optional.of(pago));when(pagos.findById(2L)).thenReturn(Optional.empty());when(comprobantes.findByPagoId(1L)).thenReturn(Optional.of(comprobante));assertSame(pago,service.obtener(1L));assertSame(comprobante,service.obtenerComprobante(1L));assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtener(2L)).getStatusCode().value());when(comprobantes.findByPagoId(1L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.obtenerComprobante(1L)).getStatusCode().value());}
    @Test void listaComprobantesPorUsuario(){when(comprobantes.findByUsuarioIdOrderByFechaMillisDesc(7L)).thenReturn(List.of());service.listarComprobantes(7L);verify(comprobantes).findByUsuarioIdOrderByFechaMillisDesc(7L);}
}
