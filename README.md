<p align="center"><img src="frontend/public/logo-mark.svg" alt="" width="80"></p>
<h1 align="center">Navalha</h1>
<p align="center">Gestão para barbearias: agenda, clientes, estoque e financeiro em um só lugar.</p>
<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring_Boot-4.2-6DB33F" alt="Spring Boot 4.2">
  <img src="https://img.shields.io/badge/Angular-19-DD0031" alt="Angular 19">
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1" alt="PostgreSQL 16">
</p>

## Telas

> Capturas feitas com dados fictícios.

![Painel](docs/screenshots/dashboard.png)

| Agenda | Financeiro |
|---|---|
| ![Agenda](docs/screenshots/agenda.png) | ![Financeiro](docs/screenshots/financeiro.png) |
| **Clientes** | **Serviços** |
| ![Clientes](docs/screenshots/clientes.png) | ![Serviços](docs/screenshots/servicos.png) |
| **Estoque** | **Login** |
| ![Estoque](docs/screenshots/estoque.png) | ![Login](docs/screenshots/login.png) |
| **Horários** | |
| ![Horários](docs/screenshots/horarios.png) | |

## Funcionalidades

- **Agenda:** grade por barbeiro, busca e cadastro rápido de cliente, estorno de atendimento, marcação, remarcação, encaixes e bloqueio de conflitos.
- **Horários:** expediente semanal, intervalo, folgas, feriados e sugestão de horários livres.
- **Atendimento:** a conclusão baixa o estoque e registra receita e comissão, com o preço combinado na marcação.
- **Cadastros:** clientes, fichas de corte e barba, barbeiros, serviços e produtos.
- **Financeiro:** receitas, despesas, saldo e comissões por período.
- **Interface:** tema claro e escuro, menu por grupos e confirmações no próprio app.
- **Backup:** cópia diária do banco em `./backups`, por 7 dias. Restauração: `pg_restore --clean -d seu_barbeiro arquivo.dump`. Guarde também uma cópia fora do servidor.
- **Integrações:** Google Calendar por barbeiro e lembretes por WhatsApp.
- **Acesso:** login com JWT, perfis de administrador, barbeiro e cliente, e bloqueio após 5 senhas erradas.

## Tecnologias

Java 17, Spring Boot, Spring Security, JPA, Flyway, PostgreSQL, Angular 19, Nginx e Docker.

## Como executar

Requisito: Docker com Compose v2.

```bash
git clone https://github.com/adanwilliamdev/seu-barbeiro.git
cd seu-barbeiro
cp .env.example .env   # preencha os campos obrigatórios
docker compose up --build
```

Acesse `http://localhost:8081` com o e-mail e a senha definidos no `.env`.

### Desenvolvimento local

Requisitos: Java 17, Maven, Node.js e PostgreSQL com o banco `seu_barbeiro` (usuário e senha `seubarbeiro`).

```bash
# backend (porta 8080)
export SEUBARBEIRO_JWT_SECRET="$(openssl rand -base64 48)"
export SEUBARBEIRO_ADMIN_SENHA="uma-senha-forte"
cd backend && mvn spring-boot:run

# frontend (porta 4200), em outro terminal
cd frontend && npm install && npm start
```

## Configuração

| Variável | Uso |
|---|---|
| `SEUBARBEIRO_JWT_SECRET` | **Obrigatória.** Mínimo de 32 caracteres |
| `SEUBARBEIRO_ADMIN_SENHA` | **Obrigatória** no Docker. Senha do primeiro administrador (mín. 8) |
| `SEUBARBEIRO_ADMIN_EMAIL` | E-mail do primeiro administrador |
| `DB_USER`, `DB_PASSWORD` | Credenciais do banco (troque em produção) |
| `SEUBARBEIRO_TIMEZONE` | Fuso da barbearia (padrão `America/Sao_Paulo`) |
| `SEUBARBEIRO_CORS_ORIGINS` | Origens permitidas, se o frontend estiver em outro domínio |
| `SEUBARBEIRO_FRONTEND_URL` | URL de retorno após autorizar o Google |
| `SEUBARBEIRO_TOKEN_KEY` | Chave opcional para cifrar os tokens do Google |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `GOOGLE_REDIRECT_URI` | Google Calendar |
| `WHATSAPP_TOKEN`, `WHATSAPP_PHONE_ID`, `WHATSAPP_TEMPLATE` | WhatsApp Cloud API |

### Google Calendar

1. No Google Cloud Console, habilite a Google Calendar API.
2. Configure a tela de consentimento (em modo de teste, adicione os barbeiros como usuários de teste).
3. Crie um ID de cliente OAuth do tipo Web com o redirect `http://localhost:8081/api/google/callback` (desenvolvimento: porta `4200`).
4. Preencha as variáveis e conecte cada barbeiro pelo menu **Google Agenda**.

### WhatsApp

Cadastre e aprove na Meta um modelo chamado `lembrete_horario`, idioma `pt_BR`, com quatro variáveis no corpo:

```text
Olá, {{1}}! Lembrete do seu horário amanhã às {{2}} ({{3}} com {{4}}). Até lá!
```

## Atualizando uma instalação existente

- O Spring Boot passou de 3.3 para 4.2. A migration `V6` cria o histórico de estornos (tabela `estornos`).
- Faça backup do banco. A migration `V4` adiciona o preço aos agendamentos.
- O `.env` agora precisa ter `SEUBARBEIRO_JWT_SECRET` e `SEUBARBEIRO_ADMIN_SENHA`.
- Se o administrador ainda usa `admin123`, troque em **Minha conta**.

## Testes

```bash
cd backend && mvn verify
```

O GitHub Actions (`.github/workflows/ci.yml`) roda os testes do backend e o build do frontend.

## Roadmap

- [ ] Agendamento online pelo cliente
- [x] Agenda em grade por barbeiro
- [x] Estorno de atendimento
- [ ] Forma de pagamento e fechamento de caixa
- [ ] Histórico do cliente e galeria de fotos
- [x] Backup automático
- [ ] HTTPS
