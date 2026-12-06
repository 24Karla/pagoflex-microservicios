package com.pagoflex.auditoria_service.service;

import com.pagoflex.auditoria_service.dto.EventoAuditoriaRequest;
import com.pagoflex.auditoria_service.model.EventoAuditoria;
import com.pagoflex.auditoria_service.repository.EventoAuditoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditoriaServiceTest {
    private EventoAuditoriaRepository repository;
    private AuditoriaService service;
    @BeforeEach void setUp() { repository = mock(EventoAuditoriaRepository.class); service = new AuditoriaService(repository); }

    @Test void listaTodosOFiltroPorActor() {
        when(repository.findAllByOrderByFechaMillisDesc()).thenReturn(List.of());
        when(repository.findByActorUsuarioIdOrderByFechaMillisDesc(4L)).thenReturn(List.of());
        service.listar(null); service.listar(4L);
        verify(repository).findAllByOrderByFechaMillisDesc();
        verify(repository).findByActorUsuarioIdOrderByFechaMillisDesc(4L);
    }
    @Test void obtieneEventoYDevuelve404SiNoExiste() {
        EventoAuditoria evento = EventoAuditoria.builder().build();
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertSame(evento, service.obtener(1L));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.obtener(2L)).getStatusCode().value());
    }
    @Test void registraNormalizandoTextoYBanderaDemo() {
        EventoAuditoriaRequest request = new EventoAuditoriaRequest(1L, " Pago ", 2L, " Crear ", " detalle ", 3L, true);
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        EventoAuditoria evento = service.registrar(request);
        assertEquals("Pago", evento.getEntidad()); assertEquals("Crear", evento.getAccion());
        assertEquals("detalle", evento.getDetalle()); assertTrue(evento.isEsDemo()); assertTrue(evento.getFechaMillis() > 0);
    }
    @Test void rechazaDatosObligatoriosAusentes() {
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> service.registrar(null)).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> service.registrar(new EventoAuditoriaRequest(null," ",null,"x","y",null,null))).getStatusCode().value());
    }
}
