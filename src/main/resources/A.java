
INSERT INTO perfil (nome) VALUES ('ADMIN');
INSERT INTO perfil (nome) VALUES ('GERENTE');
INSERT INTO perfil (nome) VALUES ('MEDICO');
INSERT INTO perfil (nome) VALUES ('PACIENTE');


INSERT INTO usuario (usuario, senha, ativo) VALUES ('admin', '$2a$10$EblZqNptyYvcLm/VwDCVAuAw5QomaWJCqw.Xcz0s3o7t2Oio87Z0O', true);


INSERT INTO usuario_perfil (usuario_id, perfil_id) VALUES (1, 1);