# Lumina ERP

ERP Full Stack para saloes de beleza, cabeleireiras, manicures e nail designers.

## Stack
- Java 17 + Spring Boot 3.3.5
- Spring Security + JWT
- Spring Data JPA / Hibernate + PostgreSQL
- Thymeleaf + HTMX + Tailwind CSS
- Flyway

## Como executar
1. Crie o banco: CREATE DATABASE lumina_erp;
2. Ajuste src/main/resources/application.properties
3. mvnw.cmd spring-boot:run
4. Acesse http://localhost:8080/login

## Modulos a implementar
- CRUD de Clientes/Profissionais/Servicos
- Agendamento com encaixe simultaneo
- Ficha tecnica e galeria antes/depois
- Estoque com baixa automatica
- Comissoes e financeiro
- Integracao Google Calendar e WhatsApp