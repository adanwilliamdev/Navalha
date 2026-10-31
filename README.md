# ✨ Lumina ERP

<p align="center">
  <strong>Sistema de gestão inteligente para salões de beleza e profissionais da área estética.</strong>
  <br>
  Gerencie clientes, profissionais, serviços, agendamentos, estoque, atendimentos e finanças em uma única plataforma.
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

O **Lumina ERP** é uma plataforma Full Stack desenvolvida para modernizar a administração de salões de beleza, cabeleireiras, manicures e nail designers.

A aplicação centraliza a operação do negócio, oferecendo controle de agendamentos, gestão de clientes e profissionais, acompanhamento de estoque, fichas técnicas, receitas, despesas e comissões.

Sua arquitetura desacoplada permite que backend e frontend sejam desenvolvidos, executados e implantados independentemente, integrados por meio de uma API REST.

## 🖥️ Interface da aplicação

<p align="center">
  <strong>🔐 Tela de Login</strong>
  <br>
  <img src="frontend/public/login.png" alt="Tela de login do Lumina ERP" width="850">
</p>

<p align="center">
  <strong>📅 Agenda de Atendimentos</strong>
  <br>
  <img src="frontend/public/agenda.png" alt="Tela de agenda do Lumina ERP" width="850">
</p>

<p align="center">
  <strong>📊 Dashboard</strong>
  <br>
  <img src="frontend/public/dash.png" alt="Dashboard do Lumina ERP" width="850">
</p>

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
lumina-erp/
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
├── frontend/
│   ├── package.json
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── public/
│   │   ├── login.png
│   │   ├── agenda.png
│   │   └── dash.png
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
git clone https://github.com/adanwilliamdev/lumina_erp.git

# Entre na pasta
cd lumina_erp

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
psql -c "CREATE DATABASE lumina_erp;"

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
Database: lumina_erp
Usuário:  lumina
Senha:    lumina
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
| `LUMINA_JWT_SECRET` | Segredo para assinatura dos tokens JWT |
| `LUMINA_ADMIN_EMAIL` | E-mail da administradora inicial |
| `LUMINA_ADMIN_SENHA` | Senha da administradora inicial |
| `LUMINA_CORS_ORIGINS` | Origens permitidas pelo CORS |
| `WHATSAPP_TOKEN` | Token da WhatsApp Cloud API |
| `WHATSAPP_PHONE_ID` | Identificador do número de WhatsApp |

**Credenciais iniciais da administradora:**

```text
E-mail: admin@lumina.com
Senha:  admin123
```

> **Atenção:** altere as credenciais padrão e configure um segredo JWT forte antes de utilizar o sistema em produção.

## 🌐 Frontend e API em domínios diferentes

Caso frontend e backend estejam hospedados separadamente:

Altere `apiUrl` em `frontend/src/environments/environment.production.ts`.

```typescript
apiUrl: 'https://api.seudominio.com/api'
```

Configure também `LUMINA_CORS_ORIGINS` no backend com a origem do frontend.

## 💎 Funcionalidades

| Módulo | Recursos |
|---|---|
| 🔐 Autenticação | Login JWT e controle de acesso |
| 👥 Clientes | Cadastro, consulta, edição e exclusão |
| 💇 Profissionais | Gerenciamento de profissionais |
| ✂️ Serviços | Cadastro e gerenciamento de serviços |
| 📅 Agendamentos | Controle de horários, conflitos e encaixes simultâneos |
| 🧾 Atendimentos | Conclusão de serviços e processamento automático |
| 📦 Estoque | Controle de produtos e entradas |
| 🧪 Fichas técnicas | Controle de insumos utilizados nos serviços |
| 💰 Financeiro | Receitas, despesas e comissões |
| 📊 Dashboard | Visão geral da operação |
| 📲 WhatsApp | Lembretes automáticos de agendamentos |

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
| Profissionais | `/api/profissionais` |
| Serviços | `/api/servicos` |
| Produtos | `/api/produtos` |
| Fichas técnicas | `/api/fichas-tecnicas` |
| Agendamentos | `/api/agendamentos` |
| Financeiro | `/api/financeiro/**` |
| Dashboard | `GET /api/dashboard` |

## 🛡️ Segurança e permissões

O sistema utiliza **Spring Security** e autenticação **JWT** para proteger os recursos da aplicação.

**Perfis de acesso:**

- **ADMINISTRADORA:** acesso administrativo e financeiro, incluindo operações de exclusão e escrita em profissionais, serviços e estoque.
- **CLIENTE:** perfil previsto para o futuro portal da cliente.

As operações de exclusão e as operações de escrita em profissionais, serviços, estoque e financeiro são restritas à administradora.

## 📲 Integração com WhatsApp

O Lumina ERP possui integração com a **WhatsApp Cloud API** para envio automático de lembretes de agendamentos.

O processamento é realizado por um job diário, com cron configurável e utilização das credenciais de integração.

## 🛠️ Melhorias futuras

- [ ] Integração real com Google Calendar.
- [ ] Galeria de fotos antes e depois dos procedimentos.
- [ ] Upload e gerenciamento de imagens.
- [ ] Cadastro de usuários e gerenciamento de perfis pela interface.
- [ ] Portal exclusivo para clientes.
- [ ] Evolução do perfil `CLIENTE` e suas permissões.

## 🎯 Objetivo do projeto

O Lumina ERP foi desenvolvido para demonstrar a construção de uma aplicação Full Stack utilizando Java, Spring Boot e Angular, aplicando conceitos de arquitetura desacoplada, segurança, regras de negócio, persistência de dados e conteinerização.

---

<p align="center">
  Desenvolvido com ☕ e tecnologia.
  <br><br>
  <strong>Lumina ERP</strong>
  <br>
  <sub>Gestão inteligente para profissionais da beleza.</sub>
  <br><br>
  <a href="https://github.com/adanwilliamdev/lumina_erp">
    <img src="https://img.shields.io/badge/Ver%20repositório-GitHub-181717?style=flat-square&logo=github&logoColor=white" />
  </a>
</p>
