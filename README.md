# Lumina ERP

ERP full stack para salões de beleza, cabeleireiras, manicures e nail designers.

## Estrutura

```
lumina-erp/
├── backend/             API REST (Java 17, Spring Boot 3.3, JPA, Flyway, JWT)
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── frontend/            SPA Angular 19 (standalone, signals, rotas lazy)
│   ├── package.json
│   ├── Dockerfile + nginx.conf
│   └── src/ (app/core, app/shared, app/pages, environments/)
├── docker-compose.yml   banco + backend + frontend
└── .env.example
```

Backend e frontend são projetos independentes: cada um tem seu build, `.gitignore` e Dockerfile.
O único contrato entre eles é a API HTTP em `/api`.

## Como executar

### Opção A — Docker (tudo de uma vez)
```bash
cp .env.example .env      # ajuste as senhas e o segredo JWT
docker compose up --build
# app em http://localhost:8081  (nginx serve o Angular e repassa /api para o backend)
```

### Opção B — desenvolvimento local

**Backend** (`http://localhost:8080`)
```bash
psql -c "CREATE DATABASE lumina_erp;"      # usuário/senha padrão: lumina / lumina
cd backend
mvn spring-boot:run
```
Variáveis: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `LUMINA_JWT_SECRET`, `LUMINA_ADMIN_EMAIL`, `LUMINA_ADMIN_SENHA`,
`LUMINA_CORS_ORIGINS`, `WHATSAPP_TOKEN`, `WHATSAPP_PHONE_ID`.
Na primeira execução é criada a administradora **admin@lumina.com / admin123** (troque a senha e o segredo JWT em produção).

**Frontend** (`http://localhost:4200`)
```bash
cd frontend
npm install
npm start          # proxy de /api -> localhost:8080
```

### Frontend e API em domínios diferentes
Altere `apiUrl` em `frontend/src/environments/environment.production.ts` (ex.: `https://api.seudominio.com/api`)
e inclua a origem do frontend em `LUMINA_CORS_ORIGINS` no backend.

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
