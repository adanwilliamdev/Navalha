# Lumina ERP

ERP Full Stack para saloes de beleza, cabeleireiras, manicures e nail designers.

## Stack
- Java 17+ e Spring Boot 3.3.5
- Spring Security (login por formulario na web + JWT na API `/api/**`)
- Spring Data JPA / Hibernate + PostgreSQL
- Thymeleaf + Tailwind CSS (via CDN)
- Flyway (migrations em `src/main/resources/db/migration`)

## Como executar

1. Suba o PostgreSQL (opcao mais simples, com Docker):
   ```
   docker compose up -d
   ```
   Ou crie manualmente: `CREATE DATABASE lumina_erp;` com usuario/senha `lumina`/`lumina`.
2. Rode a aplicacao (precisa de JDK 17+ e Maven):
   ```
   mvn spring-boot:run
   ```
   (ou execute `LuminaErpApplication` direto pelo IntelliJ).
3. Acesse http://localhost:8080/login

Na primeira execucao e criado o usuario administrador:
**admin@lumina.com / admin123** — troque definindo `ADMIN_EMAIL` e `ADMIN_PASSWORD`
antes de subir pela primeira vez, ou crie outra administradora em *Usuarios* e desative esta.

> A interface usa o Tailwind via CDN, entao o navegador precisa de internet.

## Variaveis de ambiente (todas opcionais)

| Variavel | Padrao |
|---|---|
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | `jdbc:postgresql://localhost:5432/lumina_erp` / `lumina` / `lumina` |
| `JWT_SECRET` | chave de exemplo (**troque em producao**, minimo 32 caracteres) |
| `UPLOAD_DIR` | `uploads` (fotos antes/depois) |
| `WHATSAPP_ENABLED`, `WHATSAPP_TOKEN`, `WHATSAPP_PHONE_ID` | desligado |
| `GOOGLE_ENABLED`, `GOOGLE_CREDENTIALS_FILE` | desligado / `google-credentials.json` |

## Modulos

- **Clientes, Profissionais, Servicos**: CRUD (profissionais e usuarios: somente administradora).
- **Agenda**: visao por dia; conflito de horario por profissional; **encaixe** permite sobrepor outro atendimento.
  Acoes: confirmar, concluir, cancelar.
- **Ficha tecnica** (botao *Ficha* na lista de clientes) com galeria **antes/depois** (upload de imagens).
- **Estoque**: produtos, entrada de mercadoria, alerta de estoque minimo. Em *Servicos > Insumos* voce define
  quanto de cada produto um servico consome; ao **concluir** o atendimento a baixa e automatica.
- **Financeiro** (administradora): concluir um atendimento lanca a receita e calcula a **comissao** da profissional
  (percentual padrao do cadastro). Lancamentos manuais de receita/despesa e resumo mensal.
- **WhatsApp**: lembrete automatico, todo dia as 8h, para os atendimentos do dia seguinte (WhatsApp Cloud API).
- **Google Calendar**: cria/remove o evento ao agendar/cancelar. Usa *Service Account*: gere o JSON de credenciais,
  compartilhe a agenda da profissional (permissao de edicao) com o e-mail da service account e informe o
  ID da agenda no cadastro da profissional.

## API REST (JWT)

```
POST /api/auth/login        {"email":"...","senha":"..."}  ->  {"token":"..."}
GET  /api/agendamentos?data=2026-11-03   (Authorization: Bearer <token>)
```
