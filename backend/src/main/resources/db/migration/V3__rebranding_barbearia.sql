-- Rebranding para barbearia (Seu Barbeiro).
-- A ficha técnica deixa de falar de química/porosidade e passa a registrar estilo de corte, cabelo e barba.
ALTER TABLE fichas_tecnicas RENAME COLUMN tipo TO estilo_preferido;
ALTER TABLE fichas_tecnicas RENAME COLUMN porosidade TO tipo_cabelo;
ALTER TABLE fichas_tecnicas RENAME COLUMN historico_quimicas TO historico_cortes;
ALTER TABLE fichas_tecnicas ADD COLUMN barba VARCHAR(120);

-- O perfil passa a se chamar ADMINISTRADOR (bancos criados antes do rebranding guardavam ADMINISTRADORA).
UPDATE usuario_perfis SET perfil = 'ADMINISTRADOR' WHERE perfil = 'ADMINISTRADORA';
