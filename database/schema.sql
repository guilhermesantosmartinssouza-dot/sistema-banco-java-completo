BEGIN;

CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    login VARCHAR(80) NOT NULL UNIQUE,
    senha VARCHAR(64) NOT NULL,
    nome VARCHAR(120) NOT NULL,
    perfil VARCHAR(20) NOT NULL CHECK (perfil IN ('ADMIN', 'OPERADOR'))
);

CREATE TABLE IF NOT EXISTS clientes (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    telefone VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS contas_correntes (
    id SERIAL PRIMARY KEY,
    numero_conta VARCHAR(30) NOT NULL UNIQUE,
    saldo NUMERIC(14,2) NOT NULL DEFAULT 0,
    limite_cheque NUMERIC(14,2) NOT NULL DEFAULT 0,
    cliente_id INTEGER NOT NULL REFERENCES clientes(id)
);

CREATE TABLE IF NOT EXISTS contas_poupanca (
    id SERIAL PRIMARY KEY,
    numero_conta VARCHAR(30) NOT NULL UNIQUE,
    saldo NUMERIC(14,2) NOT NULL DEFAULT 0,
    taxa_rendimento NUMERIC(8,4) NOT NULL DEFAULT 0,
    cliente_id INTEGER NOT NULL REFERENCES clientes(id)
);

CREATE TABLE IF NOT EXISTS transacoes (
    id SERIAL PRIMARY KEY,
    conta_id INTEGER NOT NULL,
    tipo_conta VARCHAR(20) NOT NULL CHECK (tipo_conta IN ('CORRENTE', 'POUPANCA')),
    descricao VARCHAR(180) NOT NULL,
    valor NUMERIC(14,2) NOT NULL,
    data_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO usuarios (login, senha, nome, perfil)
SELECT
    'aluno',
    'ed76bdf307e79e5fdb2d760dd604397f3ab35fc2c5438d2d414959e8f8ece3be',
    'Nome do Aluno',
    'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE perfil = 'ADMIN');

COMMIT;
