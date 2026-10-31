export type Perfil = 'ADMINISTRADOR' | 'PROFISSIONAL' | 'CLIENTE';
export type StatusAgendamento = 'AGENDADO' | 'CONFIRMADO' | 'CONCLUIDO' | 'CANCELADO' | 'FALTOU';

export interface Sessao { token: string; nome: string; email: string; perfis: Perfil[]; }

export interface Cliente { id?: number; nome: string; telefone?: string; email?: string; observacoes?: string; ativo?: boolean; }
export interface Profissional { id?: number; nome: string; especialidade?: string; comissaoPadrao: number; googleCalendarId?: string; ativo?: boolean; }
export interface Produto { id?: number; nome: string; tipo?: string; quantidadeEstoque: number; unidade?: string; custoUnitario: number; estoqueMinimo: number; }
export interface ServicoInsumo { id?: number; produto: { id: number; nome?: string; unidade?: string }; quantidade: number; }
export interface Servico { id?: number; nome: string; categoria?: string; duracaoMinutos: number; preco: number; ativo?: boolean; insumos: ServicoInsumo[]; }

export interface Agendamento {
  id: number; cliente: Cliente; profissional: Profissional; servico: Servico;
  dataHoraInicio: string; dataHoraFim: string; status: StatusAgendamento; encaixe: boolean; googleEventId?: string | null;
}
export interface AgendamentoRequest { clienteId: number; profissionalId: number; servicoId: number; inicio: string; encaixe: boolean; }

export interface Lancamento {
  id?: number; tipo: 'RECEITA' | 'DESPESA'; categoria: string; descricao: string; valor: number; data: string;
  profissional?: Profissional | null;
}
export interface ResumoFinanceiro { receitas: number; despesas: number; saldo: number; }
export interface ComissaoResumo { profissionalId: number; profissional: string; total: number; }

export interface Dashboard {
  agendamentosHoje: number; clientesAtivos: number; receitaMes: number | null; receitaSerie: number[] | null;
  proximos: Agendamento[]; estoqueBaixo: Produto[];
}

export interface Usuario {
  id: number; nome: string; email: string; telefone?: string | null; ativo: boolean; perfis: Perfil[];
  profissionalId?: number | null; profissionalNome?: string | null; clienteId?: number | null; clienteNome?: string | null;
}
export interface OpcaoVinculo { id: number; nome: string; usuarioId: number | null; }
export interface OpcoesVinculo { profissionais: OpcaoVinculo[]; clientes: OpcaoVinculo[]; }

export interface GoogleConexao {
  profissionalId: number; profissionalNome: string; conectado: boolean; reautorizar: boolean;
  email?: string | null; conectadoEm?: string | null; calendarId: string;
}
export interface GoogleStatus { configurado: boolean; redirectUri: string; profissionais: GoogleConexao[]; }
export interface Sincronizacao { sincronizados: number; falhas: number; restantes: number; }
