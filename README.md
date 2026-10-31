<p align="center">
  <img src="frontend/public/logo.svg" alt="Seu Barbeiro" width="360">
</p>

<p align="center">
  <strong>Sistema de gestão para barbearias: agenda, clientes, estoque e caixa em um só lugar.</strong>
  <br>
  Gerencie clientes, barbeiros, serviços, agendamentos, estoque, atendimentos e finanças em uma única plataforma.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/Angular-19-DD0031?style=flat-square&logo=angular&logoColor=white" />
  <img src="https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white" />
  <img src="https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" />
</p>

---

## 📌 Sobre o projeto

O **Seu Barbeiro** é uma plataforma Full Stack desenvolvida para modernizar a administração de barbearias e de barbeiros autônomos.

A aplicação centraliza a operação do negócio, oferecendo controle de agendamentos, gestão de clientes e barbeiros, acompanhamento de estoque, fichas de cliente (estilo de corte, tipo de cabelo e barba), receitas, despesas e comissões.

Sua arquitetura desacoplada permite que backend e frontend sejam desenvolvidos, executados e implantados independentemente, integrados por meio de uma API REST.

## 🚀 Tecnologias

**Backend**
- Java 17
- Spring Boot 3.3.5
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- Flyway
- PostgreSQL
- Maven

**Frontend**
- Angular 19
- TypeScript
- Standalone Components
- Angular Signals
- Lazy Loading
- Nginx

**Infraestrutura**
- Docker
- Docker Compose
- Nginx
- PostgreSQL

## 🏗️ Arquitetura do projeto

```text
seu-barbeiro/
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
├── frontend/
│   ├── package.json
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── public/            # logo e favicon
│   └── src/
│       ├── app/
│       │   ├── core/
│       │   ├── shared/
│       │   └── pages/
│       └── environments/
│
├── docker-compose.yml
└── .env.example
```

**Características arquiteturais:**
- Backend e frontend independentes.
- Build e gerenciamento de dependências separados.
- Dockerfile e `.gitignore` próprios para cada aplicação.
- Comunicação exclusivamente por API HTTP em `/api`.
- Nginx responsável por servir o Angular e encaminhar as requisições ao backend.

## ⚙️ Como executar

### 🐳 Opção 1: Docker Compose

A maneira mais simples de executar toda a aplicação.

```bash
# Clone o repositório
git clone https://github.com/adanwilliamdev/seu-barbeiro.git

# Entre na pasta
cd seu-barbeiro

# Configure as variáveis de ambiente
cp .env.example .env

# Ajuste as senhas e o segredo JWT
# Inicie os serviços
docker compose up --build
```

**Acesso à aplicação:**

```text
http://localhost:8081
```

O Nginx disponibiliza o frontend Angular e encaminha as requisições `/api` para o backend.

### 💻 Opção 2: Desenvolvimento local

**Requisitos:**
- Java 17+
- Maven
- Node.js e npm
- PostgreSQL

**Backend**

```bash
# Crie o banco de dados
psql -c "CREATE DATABASE seu_barbeiro;"

# Entre na pasta do backend
cd backend

# Execute a aplicação
mvn spring-boot:run
```

API disponível em:

```text
http://localhost:8080
```

**Credenciais padrão do banco:**

```text
Database: seu_barbeiro
Usuário:  seubarbeiro
Senha:    seubarbeiro
```

**Frontend**

```bash
# Entre na pasta
cd frontend

# Instale as dependências
npm install

# Inicie o servidor
npm start
```

Frontend disponível em:

```text
http://localhost:4200
```

O servidor de desenvolvimento utiliza proxy para encaminhar `/api` ao backend em `localhost:8080`.

## 🔐 Configuração e variáveis de ambiente

O backend utiliza as seguintes variáveis:

| Variável | Descrição |
|---|---|
| `DB_URL` | URL de conexão com PostgreSQL |
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |
| `SEUBARBEIRO_JWT_SECRET` | Segredo para assinatura dos tokens JWT |
| `SEUBARBEIRO_ADMIN_EMAIL` | E-mail do administrador inicial |
| `SEUBARBEIRO_ADMIN_SENHA` | Senha do administrador inicial |
| `SEUBARBEIRO_CORS_ORIGINS` | Origens permitidas pelo CORS |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Credenciais OAuth do Google (veja a seção do Google Calendar) |
| `GOOGLE_REDIRECT_URI` | URL pública do callback, igual à cadastrada no Google Cloud (`.../api/google/callback`) |
| `SEUBARBEIRO_FRONTEND_URL` | URL do frontend, para onde o navegador volta após autorizar |
| `SEUBARBEIRO_TOKEN_KEY` | Chave que cifra os tokens do Google no banco (vazia = usa `SEUBARBEIRO_JWT_SECRET`) |
| `SEUBARBEIRO_TIMEZONE` | Fuso da barbearia (padrão `America/Sao_Paulo`) |
| `WHATSAPP_TOKEN` | Token da WhatsApp Cloud API |
| `WHATSAPP_PHONE_ID` | Identificador do número de WhatsApp |

**Credenciais iniciais do administrador:**

```text
E-mail: admin@seubarbeiro.com
Senha:  admin123
```

> **Atenção:** altere as credenciais padrão e configure um segredo JWT forte antes de utilizar o sistema em produção.

## 🌐 Frontend e API em domínios diferentes

Caso frontend e backend estejam hospedados separadamente:

Altere `apiUrl` em `frontend/src/environments/environment.production.ts`.

```typescript
apiUrl: 'https://api.seudominio.com/api'
```

Configure também `SEUBARBEIRO_CORS_ORIGINS` no backend com a origem do frontend.

## 💎 Funcionalidades

| Módulo | Recursos |
|---|---|
| 🔐 Autenticação | Login JWT e controle de acesso |
| 👥 Clientes | Cadastro, consulta, edição e exclusão |
| 💈 Barbeiros | Gerenciamento de barbeiros e comissões |
| ✂️ Serviços | Cortes, barba, combos e outros serviços, com insumos por serviço |
| 📅 Agendamentos | Controle de horários, conflitos e encaixes simultâneos |
| 🧾 Atendimentos | Conclusão de serviços e processamento automático |
| 📦 Estoque | Controle de produtos e entradas |
| 📋 Fichas | Estilo preferido, tipo de cabelo, barba, alergias e histórico de cortes de cada cliente |
| 💰 Financeiro | Receitas, despesas e comissões |
| 📊 Dashboard | Visão geral da operação |
| 📲 WhatsApp | Lembretes automáticos de agendamentos |
| 📆 Google Calendar | Cada barbeiro conecta a própria conta; agendamentos viram eventos e compromissos externos bloqueiam horários |
| 🛡️ Usuários e perfis | Cadastro, edição, ativação/desativação, redefinição de senha e perfis pela interface; "Minha conta" para trocar a própria senha |

## ⚡ Regras de negócio e API

### 📅 Agendamentos

```http
POST /api/agendamentos
```

- Bloqueio automático de conflitos de horários.
- Permite encaixes simultâneos quando `encaixe=true`.

### 🧾 Conclusão de atendimento

```http
PATCH /api/agendamentos/{id}/status
```

Ao concluir um atendimento, o sistema realiza automaticamente:

- Baixa dos insumos utilizados.
- Registro da receita.
- Cálculo e registro da comissão.

### 📦 Movimentação de estoque

```http
POST /api/produtos/{id}/entrada
```

Registra a entrada de produtos e a respectiva despesa de compra.

### Principais endpoints

| Recurso | Endpoint |
|---|---|
| Autenticação | `POST /api/auth/login` |
| Clientes | `/api/clientes` |
| Barbeiros | `/api/profissionais` |
| Serviços | `/api/servicos` |
| Produtos | `/api/produtos` |
| Fichas técnicas | `/api/fichas-tecnicas` |
| Agendamentos | `/api/agendamentos` |
| Financeiro | `/api/financeiro/**` |
| Dashboard | `GET /api/dashboard` |

## 🛡️ Segurança e permissões

O sistema utiliza **Spring Security** e autenticação **JWT** para proteger os recursos da aplicação.

**Perfis de acesso:**

- **ADMINISTRADOR:** acesso administrativo e financeiro, incluindo operações de exclusão e escrita em barbeiros, serviços e estoque.
- **PROFISSIONAL (exibido como Barbeiro):** telas internas (agenda, clientes, fichas, estoque) e o próprio Google Agenda.
- **CLIENTE:** perfil previsto para o futuro portal do cliente; hoje só acessa "Minha conta".

As operações de exclusão e as operações de escrita em barbeiros, serviços, estoque e financeiro são restritas ao administrador.

## 📲 Integração com WhatsApp

O Seu Barbeiro integra com a **WhatsApp Cloud API** para envio automático de lembretes de agendamentos.

O processamento é realizado por um job diário, com cron configurável e utilização das credenciais de integração.

## 📆 Integração com o Google Calendar

Fluxo OAuth2 por barbeiro: cada um autoriza a própria conta em **Google Agenda** (menu lateral).

**Configuração (uma vez):**

1. No [Google Cloud Console](https://console.cloud.google.com/), crie um projeto e ative a **Google Calendar API**.
2. Em *APIs e serviços → Tela de consentimento OAuth*, configure o app. Enquanto ele estiver em modo "Teste", adicione os e-mails dos barbeiros como *usuários de teste* (o escopo `calendar.events` é sensível e exige verificação do Google para uso público).
3. Em *Credenciais*, crie um **ID do cliente OAuth** do tipo *Aplicativo da Web* e cadastre em *URIs de redirecionamento autorizados*:
   - Docker: `http://localhost:8081/api/google/callback`
   - Desenvolvimento local: `http://localhost:4200/api/google/callback`
4. Defina `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` e `GOOGLE_REDIRECT_URI` (e `SEUBARBEIRO_FRONTEND_URL`) no `.env` e reinicie.

**Comportamento:**

- Criar, remarcar, trocar de barbeiro, cancelar, marcar falta ou excluir um agendamento atualiza o evento correspondente.
- Compromissos com horário já marcados no Google bloqueiam o horário (exceto em **encaixe**). Eventos criados pelo Seu Barbeiro, "livres", cancelados ou de dia inteiro são ignorados.
- Falhas do Google nunca impedem o agendamento: ele fica pendente e é enviado em **Sincronizar agora**.
- O refresh token é guardado cifrado (AES-GCM). Se o acesso for revogado, a tela mostra "Reconexão necessária".
- O campo "Agenda do Google" do cadastro do barbeiro é opcional (vazio = agenda principal).

## 👥 Usuários e perfis

O administrador gerencia o acesso em **Usuários**: cria usuários, define perfis (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`), vincula a um barbeiro/cliente, redefine senhas e ativa/desativa contas. Todo usuário troca a própria senha em **Minha conta**.

- Perfil e situação são lidos do banco a cada requisição: desativar ou mudar perfil vale imediatamente.
- Proteções: não é possível desativar a si mesmo, remover o próprio perfil de administrador nem deixar o sistema sem administrador ativo.
- O perfil `CLIENTE` ainda não tem portal: acessa apenas "Minha conta"; a API interna exige `ADMINISTRADOR` ou `PROFISSIONAL`.

## 🎨 Identidade visual

Tema escuro em carvão e couro, com **latão** como cor de ação. O vermelho e o azul do poste de barbeiro aparecem no logo, na tela de login e nos estados. Títulos em *Barlow Condensed* e textos em *Hanken Grotesk*.

| Token | Cor | Uso |
|---|---|---|
| `--piche` | `#0e0d0c` | fundo da aplicação |
| `--grafite` | `#171513` | cartões e painéis |
| `--couro` | `#241f1b` | linhas de tabela, campos agrupados |
| `--creme` | `#efe4cf` | texto principal |
| `--latao` | `#c9a05f` | botões, item ativo, destaques |
| `--bordo` | `#b23a30` | poste de barbeiro, estoque baixo |
| `--azul` | `#4f86aa` | poste de barbeiro, status "agendado" |

As variáveis ficam em `frontend/src/styles.css`; o logo está em `frontend/public/` (`logo.svg`, `logo-mark.svg`, `favicon.svg`).

## 🛠️ Melhorias futuras

- [x] Integração real com Google Calendar.
- [ ] Galeria de fotos de cortes e barbas (antes e depois).
- [ ] Upload e gerenciamento de imagens.
- [x] Cadastro de usuários e gerenciamento de perfis pela interface.
- [ ] Portal exclusivo para clientes.
- [ ] Evolução do perfil `CLIENTE` e suas permissões.

## 🎯 Objetivo do projeto

O Seu Barbeiro foi desenvolvido para demonstrar a construção de uma aplicação Full Stack utilizando Java, Spring Boot e Angular, aplicando conceitos de arquitetura desacoplada, segurança, regras de negócio, persistência de dados e conteinerização.

---

<p align="center">
  Desenvolvido com ☕ e tecnologia.
  <br><br>
  <strong>Seu Barbeiro</strong>
  <br>
  <sub>Gestão para barbearias.</sub>
  <br><br>
  <a href="https://github.com/adanwilliamdev/seu-barbeiro">
    <img src="https://img.shields.io/badge/Ver%20repositório-GitHub-181717?style=flat-square&logo=github&logoColor=white" />
  </a>
</p>
