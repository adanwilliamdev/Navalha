# ✨ Lumina ERP

<p align="center">
  <strong>Gestão inteligente para salões de beleza e profissionais da estética.</strong>
  <br>
  Uma plataforma completa para administrar clientes, profissionais, agendamentos, serviços, estoque e finanças em um só lugar.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-ED8B00?style=flat&logo=openjdk&logoColor=white">
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=flat&logo=springboot&logoColor=white">
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white">
  <img src="https://img.shields.io/badge/Thymeleaf-005F0F?style=flat&logo=thymeleaf&logoColor=white">
  <img src="https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=flat&logo=tailwindcss&logoColor=white">
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white">
</p>

---

## 💎 Sobre o projeto

O **Lumina ERP** é um sistema Full Stack de gestão desenvolvido para salões de beleza, cabeleireiras, manicures e nail designers.

A plataforma centraliza a operação do negócio, automatiza processos e simplifica a administração diária, oferecendo ferramentas para acompanhar atendimentos, controlar produtos, gerenciar comissões e organizar o financeiro.

O objetivo é transformar tarefas operacionais em processos mais simples, eficientes e organizados, permitindo que os profissionais tenham mais tempo para cuidar do que realmente importa: seus clientes.

## 🛠️ Stack tecnológica

**Backend**

<p>
  <img src="https://img.shields.io/badge/Java_17+-ED8B00?style=flat&logo=openjdk&logoColor=white">
  <img src="https://img.shields.io/badge/Spring_Boot_3.3.5-6DB33F?style=flat&logo=springboot&logoColor=white">
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F?style=flat&logo=springsecurity&logoColor=white">
  <img src="https://img.shields.io/badge/JWT-000000?style=flat&logo=jsonwebtokens&logoColor=white">
  <img src="https://img.shields.io/badge/Hibernate-59666C?style=flat&logo=hibernate&logoColor=white">
</p>

**Frontend**

<p>
  <img src="https://img.shields.io/badge/Thymeleaf-005F0F?style=flat&logo=thymeleaf&logoColor=white">
  <img src="https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=flat&logo=tailwindcss&logoColor=white">
  <img src="https://img.shields.io/badge/HTML5-E34F26?style=flat&logo=html5&logoColor=white">
</p>

**Banco de dados e persistência**

<p>
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white">
  <img src="https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white">
  <img src="https://img.shields.io/badge/Flyway-CC0200?style=flat&logo=flyway&logoColor=white">
</p>

**Ferramentas e integrações**

<p>
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat&logo=docker&logoColor=white">
  <img src="https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white">
  <img src="https://img.shields.io/badge/Git-F05032?style=flat&logo=git&logoColor=white">
  <img src="https://img.shields.io/badge/GitHub-181717?style=flat&logo=github&logoColor=white">
  <img src="https://img.shields.io/badge/WhatsApp_Cloud_API-25D366?style=flat&logo=whatsapp&logoColor=white">
  <img src="https://img.shields.io/badge/Google_Calendar-4285F4?style=flat&logo=googlecalendar&logoColor=white">
</p>

## 🚀 Funcionalidades

### 👥 Gestão de clientes e profissionais

- Cadastro, edição, consulta e exclusão de clientes.
- Gerenciamento de profissionais e usuários.
- Controle de permissões administrativas.
- Cadastro e gerenciamento de serviços.

### 📅 Agenda inteligente

- Visualização de agendamentos por dia.
- Controle de conflitos de horários por profissional.
- Possibilidade de realizar encaixes.
- Gerenciamento dos status dos atendimentos:
  - Confirmar.
  - Concluir.
  - Cancelar.

### 📝 Ficha técnica e histórico de clientes

- Ficha técnica individual para cada cliente.
- Registro de informações relevantes dos atendimentos.
- Galeria de fotos de antes e depois.
- Upload e armazenamento de imagens.

### 📦 Controle de estoque

- Cadastro e gerenciamento de produtos.
- Registro de entrada de mercadorias.
- Alertas de estoque mínimo.
- Associação de produtos aos serviços.
- Definição de consumo de insumos por serviço.
- Baixa automática de estoque após a conclusão do atendimento.

### 💰 Gestão financeira

- Controle administrativo de receitas e despesas.
- Registro automático de receitas após a conclusão dos atendimentos.
- Cálculo automático de comissões das profissionais.
- Percentual de comissão configurável por profissional.
- Lançamentos financeiros manuais.
- Resumo financeiro mensal.

### 📲 Integração com WhatsApp

- Envio automático de lembretes de agendamentos.
- Notificações diárias às 8h.
- Lembretes referentes aos atendimentos do dia seguinte.
- Integração com a WhatsApp Cloud API.

### 📆 Integração com Google Calendar

- Criação automática de eventos ao realizar agendamentos.
- Remoção de eventos ao cancelar atendimentos.
- Integração utilizando Google Service Account.
- Associação de agendas individuais por profissional.

## ⚙️ Como executar

### Pré-requisitos

- JDK 17 ou superior.
- Maven.
- Docker e Docker Compose.
- Git.

### 1. Clone o repositório

```bash
git clone https://github.com/adanwilliamdev/lumina-erp.git
cd lumina-erp
```

### 2. Inicie o banco de dados

A maneira mais simples é utilizar o Docker Compose:

```bash
docker compose up -d
```

Alternativamente, crie o banco manualmente no PostgreSQL:

```sql
CREATE DATABASE lumina_erp;
```

Credenciais padrão:

| Configuração | Valor |
|---|---|
| Banco de dados | `lumina_erp` |
| Usuário | `lumina` |
| Senha | `lumina` |
| Porta | `5432` |

### 3. Execute a aplicação

```bash
mvn spring-boot:run
```

Também é possível executar diretamente a classe `LuminaErpApplication` pelo IntelliJ IDEA.

### 4. Acesse o sistema

Abra o navegador:

```text
http://localhost:8080/login
```

### 🔐 Primeiro acesso

Na primeira execução, o sistema cria automaticamente uma conta administradora:

| Campo | Credencial |
|---|---|
| E-mail | `admin@lumina.com` |
| Senha | `admin123` |

> **Atenção:** altere as credenciais padrão antes de disponibilizar o sistema em produção. Utilize `ADMIN_EMAIL` e `ADMIN_PASSWORD` antes da primeira inicialização ou crie outra administradora e desative a conta inicial.

> A interface utiliza Tailwind CSS via CDN. Portanto, é necessário ter conexão com a internet para carregar os estilos.

## 🔧 Variáveis de ambiente

Todas as variáveis são opcionais e possuem valores padrão.

| Variável | Valor padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/lumina_erp` |
| `DB_USER` | `lumina` |
| `DB_PASSWORD` | `lumina` |
| `JWT_SECRET` | Chave de exemplo |
| `UPLOAD_DIR` | `uploads` |
| `WHATSAPP_ENABLED` | `false` |
| `WHATSAPP_TOKEN` | Não configurado |
| `WHATSAPP_PHONE_ID` | Não configurado |
| `GOOGLE_ENABLED` | `false` |
| `GOOGLE_CREDENTIALS_FILE` | `google-credentials.json` |

**Recomendações para produção:**

- Utilize uma chave JWT própria com pelo menos 32 caracteres.
- Configure credenciais seguras para o banco de dados.
- Não versione arquivos de credenciais ou tokens.
- Configure corretamente os serviços externos antes de habilitar as integrações.

## 🔌 API REST

O Lumina ERP disponibiliza endpoints REST protegidos por autenticação JWT, utilizando o prefixo `/api/**`.

### Autenticação

**Endpoint**

```http
POST /api/auth/login
Content-Type: application/json
```

**Requisição**

```json
{
  "email": "admin@lumina.com",
  "senha": "admin123"
}
```

**Resposta**

```json
{
  "token": "seu_token_jwt"
}
```

### Consulta de agendamentos

**Endpoint**

```http
GET /api/agendamentos?data=2026-11-03
Authorization: Bearer <token>
```

A API permite integrar o sistema com outras aplicações e serviços externos.

## 🗂️ Estrutura do projeto

```text
lumina-erp/
├── src/
│   └── main/
│       ├── java/
│       │   └── ...
│       └── resources/
│           ├── db/
│           │   └── migration/
│           ├── templates/
│           └── application.properties
├── uploads/
├── docker-compose.yml
└── pom.xml
```

## 🔐 Segurança e autenticação

- Spring Security para gerenciamento de autenticação.
- Login por formulário na interface web.
- Autenticação JWT para endpoints da API.
- Controle de acesso por permissões.
- Operações administrativas restritas.
- Configuração de credenciais por variáveis de ambiente.

## 👨‍💻 Desenvolvedor

<p align="center">
  <strong>Adan William</strong>
  <br>
  Desenvolvedor Backend Java | Spring Boot
  <br><br>
  <a href="https://github.com/adanwilliamdev">
    <img src="https://img.shields.io/badge/GitHub-adanwilliamdev-181717?style=flat&logo=github&logoColor=white">
  </a>
  <a href="https://www.linkedin.com/in/adan-william-9593163b7/">
    <img src="https://img.shields.io/badge/LinkedIn-Adan_William-0A66C2?style=flat&logo=linkedin&logoColor=white">
  </a>
  <a href="https://adanwilliamdev.github.io/">
    <img src="https://img.shields.io/badge/Portfolio-Visitar-6C63FF?style=flat&logo=googlechrome&logoColor=white">
  </a>
</p>

---

<p align="center">
  Desenvolvido com ☕ Java e Spring Boot.
  <br><br>
  <strong>Lumina ERP — Simplificando a gestão, valorizando cada atendimento. ✨</strong>
</p>
