package com.lumina.service;

import com.lumina.dto.AgendamentoForm;
import com.lumina.integration.google.GoogleCalendarService;
import com.lumina.model.*;
import com.lumina.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentos;
    private final ClienteRepository clientes;
    private final ProfissionalRepository profissionais;
    private final ServicoRepository servicos;
    private final ServicoInsumoRepository insumos;
    private final ProdutoRepository produtos;
    private final LancamentoRepository lancamentos;
    private final GoogleCalendarService google;

    @Transactional(readOnly = true)
    public List<Agendamento> listarDoDia(LocalDate dia) {
        return agendamentos.findByDataHoraInicioBetweenOrderByDataHoraInicio(
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay().minusNanos(1));
    }

    @Transactional
    public Agendamento criar(AgendamentoForm f) {
        Cliente cliente = clientes.findById(f.getClienteId())
                .orElseThrow(() -> new RegraNegocioException("Cliente nao encontrada."));
        Profissional prof = profissionais.findById(f.getProfissionalId())
                .orElseThrow(() -> new RegraNegocioException("Profissional nao encontrada."));
        Servico servico = servicos.findById(f.getServicoId())
                .orElseThrow(() -> new RegraNegocioException("Servico nao encontrado."));

        LocalDateTime inicio = f.getDataHoraInicio();
        LocalDateTime fim = inicio.plusMinutes(servico.getDuracaoMinutos());

        if (!f.isEncaixe() && agendamentos.contarConflitos(prof.getId(), inicio, fim, -1L) > 0) {
            throw new RegraNegocioException("A profissional ja tem atendimento nesse horario. "
                    + "Escolha outro horario ou marque como encaixe.");
        }

        Agendamento ag = Agendamento.builder()
                .cliente(cliente).profissional(prof).servico(servico)
                .dataHoraInicio(inicio).dataHoraFim(fim)
                .status(Agendamento.AGENDADO)
                .encaixe(f.isEncaixe())
                .valorCobrado(f.getValorCobrado() != null ? f.getValorCobrado() : servico.getPreco())
                .observacoes(f.getObservacoes())
                .build();
        ag = agendamentos.save(ag);

        String eventId = google.criarEvento(prof.getGoogleCalendarId(),
                servico.getNome() + " - " + cliente.getNome(),
                "Agendado pelo Lumina ERP", inicio, fim);
        if (eventId != null) {
            ag.setGoogleEventId(eventId);
        }
        return ag;
    }

    @Transactional
    public void confirmar(Long id) {
        Agendamento a = buscar(id);
        if (!Agendamento.AGENDADO.equals(a.getStatus())) {
            throw new RegraNegocioException("So e possivel confirmar agendamentos com status AGENDADO.");
        }
        a.setStatus(Agendamento.CONFIRMADO);
    }

    @Transactional
    public void cancelar(Long id) {
        Agendamento a = buscar(id);
        if (Agendamento.CONCLUIDO.equals(a.getStatus())) {
            throw new RegraNegocioException("Atendimento ja concluido nao pode ser cancelado.");
        }
        if (Agendamento.CANCELADO.equals(a.getStatus())) {
            return;
        }
        a.setStatus(Agendamento.CANCELADO);
        google.removerEvento(a.getProfissional().getGoogleCalendarId(), a.getGoogleEventId());
        a.setGoogleEventId(null);
    }

    /** Conclui o atendimento: baixa os insumos, lanca a receita e calcula a comissao. */
    @Transactional
    public void concluir(Long id) {
        Agendamento a = buscar(id);
        if (Agendamento.CONCLUIDO.equals(a.getStatus())) {
            return;
        }
        if (Agendamento.CANCELADO.equals(a.getStatus())) {
            throw new RegraNegocioException("Agendamento cancelado nao pode ser concluido.");
        }

        for (ServicoInsumo insumo : insumos.findByServicoId(a.getServico().getId())) {
            Produto p = insumo.getProduto();
            BigDecimal atual = p.getQuantidadeEstoque() != null ? p.getQuantidadeEstoque() : BigDecimal.ZERO;
            p.setQuantidadeEstoque(atual.subtract(insumo.getQuantidade()).max(BigDecimal.ZERO));
            produtos.save(p);
        }

        BigDecimal valor = a.getValorCobrado() != null ? a.getValorCobrado() : a.getServico().getPreco();
        BigDecimal pct = a.getProfissional().getComissaoPadrao() != null
                ? a.getProfissional().getComissaoPadrao() : BigDecimal.ZERO;
        a.setComissaoValor(valor.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        a.setStatus(Agendamento.CONCLUIDO);

        lancamentos.save(Lancamento.builder()
                .tipo(Lancamento.RECEITA)
                .categoria("Atendimento")
                .descricao(a.getServico().getNome() + " - " + a.getCliente().getNome())
                .valor(valor)
                .dataLancamento(LocalDate.now())
                .agendamento(a)
                .build());
    }

    private Agendamento buscar(Long id) {
        return agendamentos.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Agendamento nao encontrado."));
    }
}
