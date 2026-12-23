package com.seubarbeiro.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.seubarbeiro.model.Expediente;
import com.seubarbeiro.repository.*;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class HorarioServiceTest {
    private final ExpedienteRepository expedientes = mock(ExpedienteRepository.class);
    private final HorarioService service = new HorarioService(expedientes, mock(FolgaRepository.class));

    private String em(int hora) {
        LocalDateTime inicio = LocalDateTime.of(2027, 1, 4, hora, 0); // segunda-feira
        return service.impedimento(1L, inicio, inicio.plusHours(1));
    }

    @Test
    void respeitaExpedienteEIntervalo() {
        when(expedientes.findByProfissionalIdOrderByDiaSemana(1L)).thenReturn(List.of(Expediente.builder()
                .diaSemana(1).inicio(LocalTime.of(9, 0)).fim(LocalTime.of(18, 0))
                .pausaInicio(LocalTime.of(12, 0)).pausaFim(LocalTime.of(13, 0)).build()));
        assertNull(em(9));
        assertNull(em(13));
        assertNotNull(em(8));
        assertNotNull(em(12));
        assertNotNull(em(18));
    }
}
