-- ========================================================================
-- Script de Inicialização do Banco de Dados
-- ========================================================================
-- Este arquivo é executado automaticamente pelo Quarkus na inicialização
-- da aplicação (apenas em modo desenvolvimento com banco H2 em memória).
--
-- Objetivo: Popular o banco de dados com usuários e roles de teste.
-- ========================================================================

-- ========================================================================
-- Usuário: admin
-- Senha (plain text): admin
-- Senha (BCrypt): $2a$10$ceaP0MtVNXTY..qTm2FMMevN6F.hoPhGNACzFnTGL4Bk8YcVAquf6
-- ========================================================================
-- Este usuário possui múltiplas roles: ADMIN e USUARIO
-- Isso demonstra que um usuário pode ter várias roles simultaneamente

-- Insere o usuário na tabela usuarios
INSERT INTO usuarios (nome, senha)
VALUES ('admin', '$2a$10$ceaP0MtVNXTY..qTm2FMMevN6F.hoPhGNACzFnTGL4Bk8YcVAquf6');

-- Atribui a role ADMIN ao usuário
INSERT INTO usuarios_roles (usuario_id, role)
VALUES ((SELECT id FROM usuarios WHERE nome = 'admin'), 'ADMIN');

-- Atribui também a role USUARIO ao mesmo usuário (múltiplas roles)
INSERT INTO usuarios_roles (usuario_id, role)
VALUES ((SELECT id FROM usuarios WHERE nome = 'admin'), 'USUARIO');
