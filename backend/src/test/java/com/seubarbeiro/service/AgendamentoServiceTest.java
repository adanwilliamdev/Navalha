package com.seubarbeiro.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.seubarbeiro.dto.AgendamentoRequest;
import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.integration.google.GoogleCalendarService;
import com.seubarbeiro.model.*;
import com.seubarbeiro.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

class AgendamentoServiceTest {

    private final AgendamentoRepository agendamentos = mock(AgendamentoRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final ProfissionalRepository profissionais = mock(ProfissionalRepository.class);
    private final ServicoRepository servicos = mock(ServicoRepository.class);
    private final ProdutoRepository produtos = mock(ProdutoRepository.class);
    private final LancamentoRepository lancamentos = mock(LancamentoRepository.class);

    private final GoogleCalendarService calendar = mock(GoogleCalendarService.class);

    private final AgendamentoService service = new AgendamentoService(agendamentos, clientes, profissionais,
            servicos, produtos, lancamentos, calendar, mock(HorarioService.class));

    private AgendamentoRequest prepararCenario(boolean encaixe, long conflitos) {
        when(clientes.findById(1L)).thenReturn(Optional.of(Cliente.builder().id(1L).nome("Ana").build()));
        when(profissionais.travar(2L)).thenReturn(Optional.of(
                Profissional.builder().id(2L).nome("Bia").comissaoPadrao(BigDecimal.valueOf(40)).build()));
        when(servicos.findById(3L)).thenReturn(Optional.of(
                Servico.builder().id(3L).nome("Corte + barba").duracaoMinutos(60).preco(BigDecimal.valueOf(50)).build()));
        when(agendamentos.contarConflitos(anyLong(), any(), any(), any(), anyLong())).thenReturn(conflitos);
        when(agendamentos.save(any())).thenAnswer(i -> i.getArgument(0));
        return new AgendamentoRequest(1L, 2L, 3L, LocalDateTime.of(2026, 11, 2, 10, 0), encaixe);
    }

    @Test
    void bloqueiaConflitoDeHorario() {
        AgendamentoRequest req = prepararCenario(false, 1);
        assertThrows(NegocioException.class, () -> service.criar(req));
    }

    @Test
    void permiteEncaixeSimultaneo() {
        AgendamentoRequest req = prepararCenario(true, 1);
        Agendamento a = service.criar(req);
        assertEquals(LocalDateTime.of(2026, 11, 2, 11, 0), a.getDataHoraFim());
        assertTrue(a.getEncaixe());
    }

    @Test
    void concluirGeraReceitaEComissao() {
        prepararCenario(false, 0);
        Agendamento a = service.criar(new AgendamentoRequest(1L, 2L, 3L, LocalDateTime.of(2026, 11, 2, 10, 0), false));
        a.setId(9L);
        when(agendamentos.travar(9L)).thenReturn(Optional.of(a));

        service.mudarStatus(9L, Agendamento.Status.CONCLUIDO);

        verify(lancamentos, times(2)).save(any(Lancamento.class)); // receita + comissão (R$ 20,00)
        assertThrows(NegocioException.class, () -> service.mudarStatus(9L, Agendamento.Status.CANCELADO));
    }

    @Test
    void estornoArquivaAntesDeApagar() {
        Agendamento a = service.criar(prepararCenario(false, 0));
        a.setId(9L);
        a.setStatus(Agendamento.Status.CONCLUIDO);
        when(agendamentos.travar(9L)).thenReturn(Optional.of(a));

        service.estornar(9L);

        var ordem = inOrder(lancamentos);
        ordem.verify(lancamentos).arquivarEstorno(9L, "sistema");
        ordem.verify(lancamentos).deleteByAgendamentoId(9L);
        assertEquals(Agendamento.Status.CONFIRMADO, a.getStatus());
    }

    @Test
    void naoEstornaOQueNaoFoiConcluido() {
        Agendamento a = service.criar(prepararCenario(false, 0));
        when(agendamentos.travar(9L)).thenReturn(Optional.of(a));

        assertThrows(NegocioException.class, () -> service.estornar(9L));
        verify(lancamentos, never()).deleteByAgendamentoId(any());
    }

    @Test
    void canceladoNaoPodeSerConcluido() {
        Agendamento a = service.criar(prepararCenario(false, 0));
        a.setId(9L);
        a.setStatus(Agendamento.Status.CANCELADO);
        when(agendamentos.travar(9L)).thenReturn(Optional.of(a));

        assertThrows(NegocioException.class, () -> service.mudarStatus(9L, Agendamento.Status.CONCLUIDO));
        verify(lancamentos, never()).save(any());
    }

    @Test
    void bloqueiaQuandoHaCompromissoNoGoogleCalendar() {
        AgendamentoRequest req = prepararCenario(false, 0);
        when(calendar.temCompromissoExterno(any(), any(), any(), any())).thenReturn(true);

        assertThrows(NegocioException.class, () -> service.criar(req));
    }

    @Test
    void encaixeIgnoraOGoogleCalendar() {
        AgendamentoRequest req = prepararCenario(true, 0);
        when(calendar.temCompromissoExterno(any(), any(), any(), any())).thenReturn(true);

        assertDoesNotThrow(() -> service.criar(req));
    }

    @Test
    void criarSincronizaComOGoogleCalendar() {
        AgendamentoRequest req = prepararCenario(false, 0);

        Agendamento a = service.criar(req);

        verify(calendar).sincronizar(a);
    }

    @Test
    void cancelarRemoveDoGoogleMasConfirmarNao() {
        prepararCenario(false, 0);
        Agendamento a = service.criar(new AgendamentoRequest(1L, 2L, 3L, LocalDateTime.of(2026, 11, 2, 10, 0), false));
        a.setId(9L);
        when(agendamentos.travar(9L)).thenReturn(Optional.of(a));
        reset(calendar);

        service.mudarStatus(9L, Agendamento.Status.CONFIRMADO);
        verify(calendar, never()).sincronizar(any());

        service.mudarStatus(9L, Agendamento.Status.CANCELADO);
        verify(calendar).sincronizar(a);
    }
}
