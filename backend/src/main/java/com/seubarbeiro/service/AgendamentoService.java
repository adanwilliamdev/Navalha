package com.seubarbeiro.service;

import com.seubarbeiro.dto.AgendamentoRequest;
import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.exception.RecursoNaoEncontradoException;
import com.seubarbeiro.integration.google.GoogleCalendarService;
import com.seubarbeiro.model.*;
import com.seubarbeiro.model.Agendamento.Status;
import com.seubarbeiro.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class AgendamentoService {

    private static final Set<Status> INATIVOS = Set.of(Status.CANCELADO, Status.FALTOU);

    private final AgendamentoRepository agendamentos;
    private final ClienteRepository clientes;
    private final ProfissionalRepository profissionais;
    private final ServicoRepository servicos;
    private final ProdutoRepository produtos;
    private final LancamentoRepository lancamentos;
    private final GoogleCalendarService calendar;
    private final HorarioService horarios;

    public AgendamentoService(AgendamentoRepository agendamentos, ClienteRepository clientes,
                              ProfissionalRepository profissionais, ServicoRepository servicos,
                              ProdutoRepository produtos, LancamentoRepository lancamentos,
                              GoogleCalendarService calendar, HorarioService horarios) {
        this.horarios = horarios;
        this.agendamentos = agendamentos;
        this.clientes = clientes;
        this.profissionais = profissionais;
        this.servicos = servicos;
        this.produtos = produtos;
        this.lancamentos = lancamentos;
        this.calendar = calendar;
    }

    @Transactional(readOnly = true)
    public List<Agendamento> listar(LocalDate de, LocalDate ate, Long profissionalId) {
        List<Agendamento> lista = agendamentos.findByDataHoraInicioBetweenOrderByDataHoraInicio(
                de.atStartOfDay(), ate.plusDays(1).atStartOfDay());
        if (profissionalId == null) return lista;
        return lista.stream().filter(a -> a.getProfissional().getId().equals(profissionalId)).toList();
    }

    @Transactional
    public Agendamento criar(AgendamentoRequest req) {
        Agendamento a = new Agendamento();
        preencher(a, req);
        Agendamento salvo = agendamentos.save(a);
        calendar.sincronizar(salvo);
        return salvo;
    }

    @Transactional
    public Agendamento atualizar(Long id, AgendamentoRequest req) {
        Agendamento a = travar(id);
        if (a.getStatus() == Status.CONCLUIDO) {
            throw new NegocioException("Atendimento concluído não pode ser alterado.");
        }
        Profissional anterior = a.getProfissional();
        String eventoAnterior = a.getGoogleEventId();
        preencher(a, req);
        Agendamento salvo = agendamentos.save(a);
        if (!anterior.getId().equals(salvo.getProfissional().getId())) {
            // o evento vivia na agenda da profissional anterior
            calendar.removerEvento(anterior, eventoAnterior);
            salvo.setGoogleEventId(null);
        }
        calendar.sincronizar(salvo);
        return salvo;
    }

    @Transactional
    public Agendamento mudarStatus(Long id, Status novo) {
        Agendamento a = travar(id);
        if (a.getStatus() == novo) return a;
        if (a.getStatus() == Status.CONCLUIDO) {
            throw new NegocioException("Atendimento concluído não pode mudar de status.");
        }
        if (INATIVOS.contains(a.getStatus())) {
            if (novo != Status.AGENDADO) {
                throw new NegocioException("Reative o agendamento antes de mudar o status.");
            }
            // ao reativar, o horário pode já ter sido ocupado
            Profissional prof = travarProfissional(a.getProfissional().getId());
            if (!Boolean.TRUE.equals(a.getEncaixe())) {
                validarHorario(a, prof, a.getDataHoraInicio(), a.getDataHoraFim());
            }
        }
        if (novo == Status.CONCLUIDO) {
            if (a.getDataHoraInicio().toLocalDate().isAfter(LocalDate.now())) {
                throw new NegocioException("Não é possível concluir um atendimento de data futura.");
            }
            concluir(a);
        }
        Status anterior = a.getStatus();
        a.setStatus(novo);
        Agendamento salvo = agendamentos.save(a);
        // o Google só muda quando o agendamento entra/sai de cancelado/faltou
        if (INATIVOS.contains(anterior) != INATIVOS.contains(novo)) {
            calendar.sincronizar(salvo);
        }
        return salvo;
    }

    /** Desfaz uma conclusão feita por engano: devolve os insumos e apaga receita e comissão. */
    @Transactional
    public Agendamento estornar(Long id) {
        Agendamento a = travar(id);
        if (a.getStatus() != Status.CONCLUIDO) {
            throw new NegocioException("Só atendimentos concluídos podem ser estornados.");
        }
        for (ServicoInsumo insumo : a.getServico().getInsumos()) {
            produtos.debitar(insumo.getProduto().getId(), insumo.getQuantidade().negate());
        }
        var login = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        lancamentos.arquivarEstorno(id, login == null ? "sistema" : login.getName());
        lancamentos.deleteByAgendamentoId(id);
        a.setStatus(Status.CONFIRMADO);
        return agendamentos.save(a);
    }

    @Transactional
    public void remover(Long id) {
        Agendamento a = buscar(id);
        if (a.getStatus() == Status.CONCLUIDO) {
            throw new NegocioException("Atendimento concluído não pode ser excluído.");
        }
        calendar.removerEvento(a.getProfissional(), a.getGoogleEventId());
        agendamentos.delete(a);
    }

    private Agendamento buscar(Long id) {
        return agendamentos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento", id));
    }

    private Agendamento travar(Long id) {
        return agendamentos.travar(id).orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento", id));
    }

    /** Trava o barbeiro até o fim da transação: duas marcações simultâneas passam uma de cada vez. */
    private Profissional travarProfissional(Long id) {
        return profissionais.travar(id).orElseThrow(() -> new RecursoNaoEncontradoException("Barbeiro", id));
    }

    private void validarHorario(Agendamento a, Profissional prof, LocalDateTime inicio, LocalDateTime fim) {
        horarios.validar(prof.getId(), inicio, fim);
        long conflitos = agendamentos.contarConflitos(prof.getId(), inicio, fim, INATIVOS,
                a.getId() == null ? -1L : a.getId());
        if (conflitos > 0) {
            throw new NegocioException(
                    "O barbeiro já tem atendimento nesse horário. Marque como encaixe para permitir simultâneo.",
                    HttpStatus.CONFLICT);
        }
        if (calendar.temCompromissoExterno(prof, inicio, fim, a.getGoogleEventId())) {
            throw new NegocioException(
                    "O barbeiro tem um compromisso no Google Calendar nesse horário. Marque como encaixe para ignorar.",
                    HttpStatus.CONFLICT);
        }
    }

    private void preencher(Agendamento a, AgendamentoRequest req) {
        Cliente cliente = clientes.findById(req.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", req.clienteId()));
        Profissional prof = travarProfissional(req.profissionalId());
        Servico servico = servicos.findById(req.servicoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço", req.servicoId()));

        LocalDateTime inicio = req.inicio();
        LocalDateTime fim = inicio.plusMinutes(servico.getDuracaoMinutos());
        boolean encaixe = Boolean.TRUE.equals(req.encaixe());

        if (!encaixe) validarHorario(a, prof, inicio, fim);

        // o preço fica congelado no momento da marcação; só muda se o serviço mudar
        if (a.getPreco() == null || !a.getServico().getId().equals(servico.getId())) {
            a.setPreco(servico.getPreco());
        }
        if (!inicio.equals(a.getDataHoraInicio())) a.setLembreteEnviado(false);
        a.setCliente(cliente);
        a.setProfissional(prof);
        a.setServico(servico);
        a.setDataHoraInicio(inicio);
        a.setDataHoraFim(fim);
        a.setEncaixe(encaixe);
    }

    /** Baixa de estoque dos insumos + receita do serviço + comissão da profissional. */
    private void concluir(Agendamento a) {
        Servico servico = a.getServico();
        for (ServicoInsumo insumo : servico.getInsumos()) {
            Produto p = insumo.getProduto();
            if (produtos.debitar(p.getId(), insumo.getQuantidade()) == 0) {
                throw new NegocioException("Estoque insuficiente de " + p.getNome() + ".");
            }
        }
        BigDecimal preco = a.getPreco() != null ? a.getPreco() : servico.getPreco();
        LocalDate dia = a.getDataHoraInicio().toLocalDate();
        String descricao = servico.getNome() + " - " + a.getCliente().getNome();
        lancamentos.save(Lancamento.builder()
                .tipo(Lancamento.Tipo.RECEITA).categoria("SERVICO").descricao(descricao)
                .valor(preco).data(dia).agendamentoId(a.getId())
                .profissional(a.getProfissional()).build());

        BigDecimal comissao = preco
                .multiply(a.getProfissional().getComissaoPadrao())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        if (comissao.signum() > 0) {
            lancamentos.save(Lancamento.builder()
                    .tipo(Lancamento.Tipo.DESPESA).categoria("COMISSAO")
                    .descricao("Comissão: " + descricao).valor(comissao).data(dia)
                    .agendamentoId(a.getId()).profissional(a.getProfissional()).build());
        }
    }
}
