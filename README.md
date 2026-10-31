# ✨ Lumina ERP

<p align="center">
  **Sistema de gestão completo para salões de beleza e profissionais da área estética.**
  <br>
  Gerencie clientes, profissionais, serviços, agendamentos, estoque, atendimentos e finanças em uma única plataforma.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat-square&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/Angular-19-DD0031?style=flat-square&logo=angular&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=flat-square&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Docker-Containerized-2496ED?style=flat-square&logo=docker&logoColor=white" />
  <img src="https://img.shields.io/badge/JWT-Authentication-black?style=flat-square&logo=jsonwebtokens&logoColor=white" />
</p>

---

## 📌 Sobre o projeto

O **Lumina ERP** é uma plataforma Full Stack desenvolvida para modernizar a administração de salões de beleza, cabeleireiras, manicures e nail designers.

A aplicação centraliza a operação do negócio, oferecendo controle de agendamentos, gestão de clientes e profissionais, acompanhamento de estoque, fichas técnicas, receitas, despesas e comissões.

O sistema utiliza uma arquitetura desacoplada, com backend e frontend independentes, integrados por meio de uma API REST.

## 🚀 Tecnologias

### Backend
- Java 17
- Spring Boot 3.3.5
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- Flyway
- PostgreSQL
- Maven

### Frontend
- Angular 19
- TypeScript
- Standalone Components
- Angular Signals
- Lazy Loading
- Nginx

### Infraestrutura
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

**Organização arquitetural:**
- Backend e frontend são projetos independentes.
- Cada aplicação possui seu próprio processo de build.
- Cada projeto mantém seu próprio `.gitignore` e Dockerfile.
- A comunicação acontece exclusivamente pela API HTTP em `/api`.
- O Nginx serve a aplicação Angular e encaminha as requisições da API para o backend.

## ⚙️ Como executar

### Opção 1: Docker Compose

A maneira mais simples de executar toda a aplicação.

```bash
# Clone o repositório
git clone <URL_DO_REPOSITORIO>

# Entre na pasta
cd lumina-erp

# Configure as variáveis de ambiente
cp .env.example .env

# Ajuste as senhas e o segredo JWT
# Inicie todos os serviços
docker compose up --build
```

**Acesso à aplicação:**

```text
http://localhost:8081
```

O Nginx disponibiliza o frontend Angular e encaminha as requisições `/api` para o backend.

### Opção 2: Desenvolvimento local

**Backend**

Requisitos: Java 17+, Maven e PostgreSQL.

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

Credenciais padrão do banco:

```text
Database: lumina_erp
Usuário:  lumina
Senha:    lumina
```

**Frontend**

Requisitos: Node.js e npm.

```bash
cd frontend

# Instale as dependências
npm install

# Inicie o servidor de desenvolvimento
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
| `WHATSAPP_TOKEN` | Token de acesso à API do WhatsApp |
| `WHATSAPP_PHONE_ID` | Identificador do número de WhatsApp |

Na primeira execução, o sistema cria automaticamente a administradora inicial:

```text
E-mail: admin@lumina.com
Senha:  admin123
```

> **Importante:** altere as credenciais padrão e configure um segredo JWT forte antes de utilizar o sistema em produção.

## 🌐 Frontend e API em domínios diferentes

Caso frontend e backend estejam hospedados separadamente:

1. Altere `apiUrl` em `frontend/src/environments/environment.production.ts`.

Exemplo:

```typescript
apiUrl: 'https://api.seudominio.com/api'
```

2. Configure `LUMINA_CORS_ORIGINS` no backend com a origem do frontend.

## 💎 Funcionalidades

| Módulo | Funcionalidades |
|---|---|
| 🔐 Autenticação | Login com JWT e controle de acesso |
| 👥 Clientes | Cadastro, consulta, edição e exclusão |
| 💇 Profissionais | Gerenciamento de profissionais |
| ✂️ Serviços | Cadastro e gerenciamento de serviços |
| 📅 Agendamentos | Agenda com controle de conflitos e encaixes simultâneos |
| 🧾 Atendimentos | Conclusão de serviços e processamento automático |
| 📦 Estoque | Controle de produtos e entradas de estoque |
| 🧪 Fichas técnicas | Controle de insumos utilizados nos serviços |
| 💰 Financeiro | Receitas, despesas e comissões |
| 📊 Dashboard | Visão geral da operação |
| 📲 WhatsApp | Lembretes automáticos de agendamentos |

## ⚡ Regras de negócio e API

### Agendamentos

```http
POST /api/agendamentos
```

- Bloqueio de conflitos de horários.
- Permite encaixes simultâneos quando `encaixe=true`.

### Conclusão de atendimento

```http
PATCH /api/agendamentos/{id}/status
```

Ao concluir um atendimento, o sistema realiza automaticamente:
- Baixa dos insumos utilizados.
- Registro da receita.
- Cálculo e registro da comissão.

### Movimentação de estoque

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

O sistema utiliza Spring Security e autenticação JWT para proteger os recursos da aplicação.

As permissões são divididas por perfil:

- **ADMINISTRADORA:** acesso administrativo e financeiro, incluindo operações de exclusão e escrita em profissionais, serviços e estoque.
- **CLIENTE:** perfil previsto para o portal da cliente, ainda em desenvolvimento.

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

## 🎯 Objetivo

O Lumina ERP foi desenvolvido para demonstrar a construção de uma aplicação Full Stack com Java, Spring Boot e Angular, aplicando conceitos de arquitetura desacoplada, segurança, regras de negócio, persistência de dados e conteinerização.

---

<p align="center">
  Desenvolvido com ☕ e tecnologia.
  <br>
  <strong>Lumina ERP</strong> | Gestão inteligente para profissionais da beleza.
</p>
