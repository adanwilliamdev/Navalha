# 💈 Seu Barbeiro

<p align="center">
  <img src="frontend/public/logo-mark.svg" alt="Seu Barbeiro" width="90">
</p>

<h1 align="center">Seu Barbeiro</h1>

<p align="center">
  <strong>Gestão inteligente para barbearias.</strong>
  <br>
  Agenda, clientes, profissionais, estoque e financeiro em uma única plataforma.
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

O **Seu Barbeiro** é uma plataforma Full Stack desenvolvida para modernizar a administração de barbearias e o gerenciamento de barbeiros autônomos.

A aplicação centraliza toda a operação do negócio, oferecendo controle de agendamentos, gestão de clientes e profissionais, acompanhamento de estoque, fichas de clientes (estilos de corte, tipos de cabelo e barba), receitas, despesas e comissões.

Sua arquitetura desacoplada permite que o backend e o frontend sejam desenvolvidos, executados e implantados independentemente, integrados por meio de uma API REST.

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
│   ├── public/            # Logo e favicon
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
- Gerenciamento de dependências e processos de build separados.
- Dockerfile e `.gitignore` próprios para cada aplicação.
- Comunicação por meio de API HTTP, utilizando o prefixo `/api`.
- Nginx responsável por servir o Angular e encaminhar as requisições ao backend.

### 🔀 Proxy reverso com Nginx

O arquivo `frontend/nginx.conf` configura o encaminhamento das requisições do frontend para o backend, sem expor a porta `8080` diretamente ao host.

```nginx
location /api/ {
    proxy_pass http://backend:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

Dessa forma, o navegador acessa apenas `http://localhost:8081`, enquanto o Nginx encaminha internamente as requisições para `backend:8080` pela rede Docker.

O prefixo `/api` é preservado durante o encaminhamento.

## ⚙️ Como executar

### 🐳 Opção 1: Docker Compose (recomendado)

A maneira mais simples de executar toda a aplicação.

**Requisito:** Docker Desktop com Docker Compose v2.

**1. Clone o repositório**

```bash
git clone https://github.com/adanwilliamdev/seu-barbeiro.git

cd seu-barbeiro
```

**2. Configure o arquivo `.env`**

Linux/macOS:

```bash
cp .env.example .env
```

Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

Abra o arquivo `.env` e configure, pelo menos:

- `SEUBARBEIRO_JWT_SECRET`: segredo forte para assinatura dos tokens JWT.
- `DB_PASSWORD`: senha do banco de dados.
- `SEUBARBEIRO_ADMIN_SENHA`: senha do administrador inicial.

**3. Inicie os serviços**

```bash
docker compose up --build
```

**4. Acesse a aplicação**

```text
http://localhost:8081
```

O Nginx disponibiliza o frontend Angular e encaminha as requisições `/api` ao backend.

<text>ℹ️</text> **Informações sobre as portas:**

O backend e o banco de dados não publicam portas no host por padrão.

- Backend: `8080` (acesso interno pela rede Docker).
- PostgreSQL: `5432` (acesso interno pela rede Docker).
- Frontend: `8081` (único serviço exposto).

Caso precise acessar a API diretamente, por exemplo, para testar endpoints com Insomnia ou Postman, adicione ao serviço `backend` no `docker-compose.yml`:

```yaml
ports:
  - "8080:8080"
```

Depois, recrie o serviço:

```bash
docker compose up -d backend
```

### 💻 Opção 2: Desenvolvimento local

**Requisitos:**

- Java 17+
- Maven
- Node.js e npm
- PostgreSQL

#### Backend

**1. Crie o banco de dados**

```bash
psql -c "CREATE DATABASE seu_barbeiro;"
```

**2. Acesse a pasta do backend**

```bash
cd backend
```

**3. Execute a aplicação**

```bash
mvn spring-boot:run
```

API disponível em:

```text
http://localhost:8080
```

**Credenciais padrão do banco de dados** (utilizadas no `docker-compose.yml`):

```text
Database: seu_barbeiro
Usuário:  seubarbeiro
Senha:    seubarbeiro
```

#### Frontend

**1. Acesse a pasta do frontend**

```bash
cd frontend
```

**2. Instale as dependências**

```bash
npm install
```

**3. Inicie o servidor de desenvolvimento**

```bash
npm start
```

Frontend disponível em:

```text
http://localhost:4200
```

O servidor de desenvolvimento utiliza um proxy para encaminhar as requisições `/api` ao backend em `localhost:8080`.

## 🔐 Configuração e variáveis de ambiente

O backend utiliza as seguintes variáveis de ambiente. Os valores de exemplo correspondem aos padrões do `.env.example` e do `docker-compose.yml`.

| Variável | Descrição | Exemplo |
|---|---|---|
| `DB_URL` | URL de conexão com o PostgreSQL | `jdbc:postgresql://db:5432/seu_barbeiro` |
| `DB_USER` | Usuário do banco de dados | `seubarbeiro` |
| `DB_PASSWORD` | Senha do banco de dados | `seubarbeiro` |
| `SEUBARBEIRO_JWT_SECRET` | Segredo utilizado para assinar os tokens JWT | String longa e aleatória |
| `SEUBARBEIRO_ADMIN_EMAIL` | E-mail do administrador inicial | `admin@seubarbeiro.com` |
| `SEUBARBEIRO_ADMIN_SENHA` | Senha do administrador inicial | `admin123` (altere em produção) |
| `SEUBARBEIRO_CORS_ORIGINS` | Origens permitidas pelo CORS | `http://localhost:8081,http://localhost:4200` |
| `GOOGLE_CLIENT_ID` | Client ID OAuth do Google | Consulte a seção Google Calendar |
| `GOOGLE_CLIENT_SECRET` | Client Secret OAuth do Google | Consulte a seção Google Calendar |
| `GOOGLE_REDIRECT_URI` | URL pública do callback cadastrada no Google Cloud | `http://localhost:8081/api/google/callback` |
| `SEUBARBEIRO_FRONTEND_URL` | URL do frontend após a autorização | `http://localhost:8081` |
| `SEUBARBEIRO_TOKEN_KEY` | Chave para criptografar os tokens do Google no banco. Quando vazia, utiliza `SEUBARBEIRO_JWT_SECRET` | Opcional |
| `SEUBARBEIRO_TIMEZONE` | Fuso horário da barbearia | `America/Sao_Paulo` |
| `WHATSAPP_TOKEN` | Token de acesso à WhatsApp Cloud API | Opcional |
| `WHATSAPP_PHONE_ID` | Identificador do número de WhatsApp | Opcional |

### Credenciais iniciais do administrador

```text
E-mail: admin@seubarbeiro.com
Senha:  admin123
```

A senha padrão `admin123` é utilizada somente quando `SEUBARBEIRO_ADMIN_SENHA` não está definida no arquivo `.env`. Quando configurada, prevalece a senha informada nessa variável.

> ⚠️ **Atenção:** altere as credenciais padrão e configure um segredo JWT forte antes de utilizar o sistema em produção.

## 🌐 Frontend e API em domínios diferentes

No Docker Compose, essa configuração não é necessária. O Nginx do frontend já encaminha as requisições `/api` para `backend:8080` pela rede Docker.

As instruções abaixo se aplicam somente quando o frontend e o backend estão hospedados separadamente, por exemplo, com o frontend na Vercel e a API em outro servidor.

Altere a propriedade `apiUrl` no arquivo `frontend/src/environments/environment.production.ts`:

```typescript
apiUrl: 'https://api.seudominio.com/api'
```

Configure também a variável `SEUBARBEIRO_CORS_ORIGINS` no backend com a origem pública do frontend.

## 💎 Funcionalidades

| Módulo | Recursos |
|---|---|
| 🔐 Autenticação | Login com JWT e controle de acesso |
| 👥 Clientes | Cadastro, consulta, edição e exclusão |
| 💈 Barbeiros | Gerenciamento de profissionais e comissões |
| ✂️ Serviços | Cadastro de cortes, barbas, combos e outros serviços, com definição de insumos por serviço |
| 📅 Agendamentos | Controle de horários, conflitos e encaixes simultâneos |
| 🧾 Atendimentos | Conclusão de serviços e processamento automático |
| 📦 Estoque | Controle de produtos e registro de entradas |
| 📋 Fichas de clientes | Estilos preferidos, tipos de cabelo, barba, alergias e histórico de cortes |
| 💰 Financeiro | Controle de receitas, despesas e comissões |
| 📊 Dashboard | Visão geral da operação da barbearia |
| 📲 WhatsApp | Envio automático de lembretes de agendamentos |
| 📆 Google Calendar | Integração individual por barbeiro, sincronização de agendamentos e bloqueio de horários ocupados |
| 🛡️ Usuários e perfis | Cadastro, edição, ativação, desativação, redefinição de senhas e gerenciamento de permissões |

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

Ao concluir um atendimento, o sistema executa automaticamente:

- Baixa dos insumos utilizados.
- Registro da receita.
- Cálculo e registro da comissão do profissional.

### 📦 Movimentação de estoque

```http
POST /api/produtos/{id}/entrada
```

Registra a entrada de produtos no estoque e a respectiva despesa de compra.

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

### Perfis de acesso

- **ADMINISTRADOR:** possui acesso administrativo e financeiro, incluindo operações de exclusão e escrita nos módulos de barbeiros, serviços e estoque.
- **PROFISSIONAL (exibido como Barbeiro):** possui acesso às telas internas de agenda, clientes, fichas e estoque, além da integração com o próprio Google Calendar.
- **CLIENTE:** perfil previsto para o futuro portal do cliente. Atualmente, possui acesso apenas à área "Minha conta".

As operações de exclusão e as operações de escrita nos módulos de barbeiros, serviços, estoque e financeiro são restritas ao administrador.

## 📲 Integração com WhatsApp

O Seu Barbeiro integra-se à **WhatsApp Cloud API** para realizar o envio automático de lembretes de agendamentos.

O processamento é realizado por uma tarefa agendada (job), executada diariamente, com horário configurável por cron e utilização das credenciais de integração.

## 📆 Integração com o Google Calendar

A integração utiliza o fluxo **OAuth 2.0**, permitindo que cada barbeiro autorize individualmente sua própria conta do Google Calendar pelo menu lateral da aplicação.

### Configuração inicial

1. Acesse o [Google Cloud Console](https://console.cloud.google.com/), crie um projeto e habilite a **Google Calendar API**.
2. Em **APIs e serviços → Tela de consentimento OAuth**, configure a aplicação. Enquanto estiver no modo "Teste", adicione os e-mails dos barbeiros como usuários de teste. O escopo `calendar.events` é sensível e exige verificação do Google para utilização pública.
3. Em **Credenciais**, crie um **ID do cliente OAuth** do tipo **Aplicativo da Web** e cadastre as seguintes URIs de redirecionamento autorizadas:

   - Docker: `http://localhost:8081/api/google/callback`
   - Desenvolvimento local: `http://localhost:4200/api/google/callback`

4. Configure `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `GOOGLE_REDIRECT_URI` e `SEUBARBEIRO_FRONTEND_URL` no arquivo `.env` e reinicie os serviços.

### Comportamento da integração

- Criar, remarcar, trocar o barbeiro responsável, cancelar, registrar falta ou excluir um agendamento atualiza o evento correspondente no Google Calendar.
- Compromissos existentes no Google Calendar bloqueiam os horários ocupados, exceto em situações de encaixe.
- Eventos criados pelo próprio Seu Barbeiro, marcados como livres, cancelados ou de dia inteiro são ignorados na verificação de disponibilidade.
- Falhas na comunicação com o Google não impedem a realização do agendamento. A sincronização fica pendente e pode ser executada posteriormente pela opção **Sincronizar agora**.
- O refresh token é armazenado de forma criptografada com **AES-GCM**. Caso o acesso seja revogado, a interface informa que é necessária uma reconexão.
- O campo "Agenda do Google" no cadastro do barbeiro é opcional. Quando não informado, a agenda principal da conta é utilizada.

## 👥 Usuários e perfis

O administrador gerencia os acessos pelo módulo **Usuários**, podendo:

- Criar usuários e definir seus respectivos perfis (`ADMINISTRADOR`, `PROFISSIONAL` ou `CLIENTE`).
- Vincular usuários a barbeiros ou clientes.
- Redefinir senhas.
- Ativar ou desativar contas.
- Gerenciar permissões de acesso.

Todos os usuários podem alterar a própria senha pela seção **Minha conta**.

### Regras de segurança

- O perfil e a situação da conta são consultados diretamente no banco de dados a cada requisição. Dessa forma, alterações de perfil ou desativações têm efeito imediato.
- Não é permitido desativar a própria conta.
- Não é permitido remover o próprio perfil de administrador.
- O sistema não permite ficar sem pelo menos um administrador ativo.
- O perfil `CLIENTE` ainda não possui um portal exclusivo. Atualmente, permite acesso apenas à seção "Minha conta".
- A API interna exige autenticação com perfil `ADMINISTRADOR` ou `PROFISSIONAL`.

## 🎨 Identidade visual

A interface utiliza um tema escuro inspirado em carvão e couro, com **latão** como cor principal de destaque e interação.

As cores vermelha e azul do tradicional poste de barbeiro aparecem no logotipo, na tela de login e nos indicadores de status.

A identidade visual também utiliza as fontes **Barlow Condensed** para títulos e **Hanken Grotesk** para textos.

### Paleta de cores

| Token | Cor | Aplicação |
|---|---|---|
| `--piche` | `#0e0d0c` | Fundo principal da aplicação |
| `--grafite` | `#171513` | Cartões e painéis |
| `--couro` | `#241f1b` | Linhas de tabelas e campos agrupados |
| `--creme` | `#efe4cf` | Textos principais |
| `--latao` | `#c9a05f` | Botões, itens ativos e destaques |
| `--bordo` | `#b23a30` | Elementos do poste de barbeiro e alertas de estoque baixo |
| `--azul` | `#4f86aa` | Elementos do poste de barbeiro e status de agendamento |

As variáveis de estilo estão definidas em `frontend/src/styles.css`.

Os arquivos de identidade visual estão disponíveis em `frontend/public/`:

- `logo.svg`
- `logo-mark.svg`
- `favicon.svg`

## 🛠️ Melhorias futuras

- [x] Integração com o Google Calendar.
- [ ] Galeria de fotos de cortes e barbas (antes e depois).
- [ ] Upload e gerenciamento de imagens.
- [x] Cadastro de usuários e gerenciamento de perfis pela interface.
- [ ] Portal exclusivo para clientes.
- [ ] Evolução do perfil `CLIENTE` e de suas permissões.

## 🎯 Objetivo do projeto

O **Seu Barbeiro** foi desenvolvido para demonstrar a construção de uma aplicação Full Stack utilizando Java, Spring Boot e Angular, aplicando conceitos de arquitetura desacoplada, segurança, regras de negócio, persistência de dados e conteinerização.

O projeto também demonstra a integração entre serviços externos, automação de processos e desenvolvimento de uma solução voltada a necessidades reais de negócio.

---

<p align="center">
  Desenvolvido com ☕ e tecnologia.
  <br><br>
  <strong>Seu Barbeiro</strong>
  <br>
  <sub>Gestão inteligente para barbearias.</sub>
  <br><br>
  <a href="https://github.com/adanwilliamdev/seu-barbeiro">
    <img src="https://img.shields.io/badge/Ver%20repositório-GitHub-181717?style=flat-square&logo=github&logoColor=white" />
  </a>
</p>
