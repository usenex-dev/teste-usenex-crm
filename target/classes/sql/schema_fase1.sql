CREATE DATABASE IF NOT EXISTS usenex_crm
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE usenex_crm;

-- 1. Segmentos (Geridos pelo Admin-master)
CREATE TABLE IF NOT EXISTS segmento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(100) NOT NULL UNIQUE
);

-- 2. Enderecos (3FN - ViaCEP)
CREATE TABLE IF NOT EXISTS endereco (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cep VARCHAR(9) NOT NULL,
    logradouro VARCHAR(150) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    complemento VARCHAR(100),
    bairro VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    uf CHAR(2) NOT NULL
);

-- 3. Contas / Empresas (Tenants)
CREATE TABLE IF NOT EXISTS conta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    razao_social VARCHAR(150) NOT NULL,
    cpf_cnpj VARCHAR(18) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL,
    chave_pix VARCHAR(150),
    endereco_id BIGINT NOT NULL,
    segmento_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_conta_endereco FOREIGN KEY (endereco_id) REFERENCES endereco(id),
    CONSTRAINT fk_conta_segmento FOREIGN KEY (segmento_id) REFERENCES segmento(id),
    INDEX idx_conta_cpf_cnpj (cpf_cnpj)
);

-- 4. Usuarios (Autenticacao centralizada - Opcao A)
CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil ENUM('ADMIN_MASTER', 'SUB_ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE') NOT NULL,
    conta_id BIGINT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_usuario_conta (conta_id)
);
