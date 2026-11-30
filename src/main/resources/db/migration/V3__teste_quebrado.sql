-- Migração propositalmente inválida para testar o bloqueio do CI
CREATE TABLE tabela_quebrada (
    id BIGINT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL
    coluna_sem_virgula INT
);
