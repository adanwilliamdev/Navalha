ALTER TABLE agendamentos ADD COLUMN preco NUMERIC(10,2);
UPDATE agendamentos a SET preco = s.preco FROM servicos s WHERE s.id = a.servico_id;
