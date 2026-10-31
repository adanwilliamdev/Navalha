# Lumina ERP

ERP full stack para salões de beleza, cabeleireiras, manicures e nail designers.

## Stack
- **API:** Java 17 + Spring Boot 3.3.5, Spring Security + JWT (stateless), Spring Data JPA, PostgreSQL, Flyway
- **Frontend:** Angular 19 (standalone components, signals, rotas lazy) em `frontend/`

## Como executar

### 1. Backend
```bash
# crie o banco
psql -c "CREATE DATABASE lumina_erp;"      # usuário/senha padrão: lumina / lumina
mvn spring-boot:run                         # ou mvnw.cmd spring-boot:run
```
Variáveis úteis: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `LUMINA_JWT_SECRET`, `LUMINA_ADMIN_EMAIL`, `LUMINA_ADMIN_SENHA`,
`LUMINA_CORS_ORIGINS`, `WHATSAPP_TOKEN`, `WHATSAPP_PHONE_ID`.

Na primeira execução é criada a administradora **admin@lumina.com / admin123** (troque a senha e o segredo JWT em produção).

### 2. Frontend
```bash
cd frontend
npm install
npm start          # http://localhost:4200 (proxy de /api -> localhost:8080)
```

## O que existe
| Módulo | API | Tela |
|---|---|---|
| Login JWT | `POST /api/auth/login` | `/login` |
| Clientes, Profissionais, Serviços, Estoque, Fichas técnicas | `/api/{clientes,profissionais,servicos,produtos,fichas-tecnicas}` (CRUD) | telas de CRUD |
| Agendamento com **encaixe simultâneo** | `/api/agendamentos` (bloqueia conflito, a menos que `encaixe=true`) | `/agenda` |
| Conclusão do atendimento | `PATCH /api/agendamentos/{id}/status` → baixa de insumos + receita + comissão | botão "Concluir" |
| Estoque | `POST /api/produtos/{id}/entrada` (entrada + despesa de compra) | botão "Entrada" |
| Financeiro e comissões | `/api/financeiro/**` (somente ADMINISTRADORA) | `/financeiro` |
| Dashboard | `GET /api/dashboard` | `/dashboard` |
| Lembretes WhatsApp | job diário (cron configurável) via WhatsApp Cloud API | — |

Permissões: `DELETE` e escrita em profissionais/serviços/estoque/financeiro são só da ADMINISTRADORA.

## Pendências conhecidas
- Integração real com Google Calendar (hoje é stub que só registra log).
- Galeria antes/depois (upload de fotos).
- Cadastro de usuários/perfis pela interface (hoje só a administradora inicial é criada automaticamente).
- Portal da cliente (perfil `CLIENTE`).
