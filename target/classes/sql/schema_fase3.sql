USE usenex_crm;

-- 7. Fornecedores (RF11)
CREATE TABLE IF NOT EXISTS fornecedor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    cnpj_cpf VARCHAR(18) NOT NULL,
    email VARCHAR(150) NOT NULL,
    endereco_id BIGINT NOT NULL,
    conta_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_fornecedor_endereco FOREIGN KEY (endereco_id) REFERENCES endereco(id),
    CONSTRAINT fk_fornecedor_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_fornecedor_conta (conta_id)
);

-- 8. Produtos (RF09, RF12, RF13)
CREATE TABLE IF NOT EXISTS produto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    unidade_medida ENUM('KG', 'ML', 'UND', 'CM', 'M', 'G', 'L') NOT NULL,
    preco DECIMAL(10, 2) NOT NULL,
    quantidade DECIMAL(10, 3) NOT NULL DEFAULT 0.000,
    estoque_minimo DECIMAL(10, 3) NOT NULL DEFAULT 0.000,
    validade DATE,
    dias_alerta_validade INT DEFAULT 15,
    data_fabricacao DATE,
    data_entrada DATE DEFAULT (CURRENT_DATE),
    fornecedor_id BIGINT,
    conta_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_produto_fornecedor FOREIGN KEY (fornecedor_id) REFERENCES fornecedor(id),
    CONSTRAINT fk_produto_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_produto_conta (conta_id),
    INDEX idx_produto_validade (validade)
);

-- 9. Servicos (RF10)
CREATE TABLE IF NOT EXISTS servico (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    preco DECIMAL(10, 2) NOT NULL,
    unidade_medida ENUM('UND', 'POR_DIA', 'POR_HORA') NOT NULL,
    deslocamento DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    conta_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_servico_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_servico_conta (conta_id)
);

-- 10. Funcionarios (RF07)
CREATE TABLE IF NOT EXISTS funcionario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    funcao ENUM('GERENTE', 'VENDEDOR') NOT NULL,
    cpf VARCHAR(14) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefone_validado BOOLEAN NOT NULL DEFAULT FALSE,
    conta_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_funcionario_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    CONSTRAINT fk_funcionario_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    INDEX idx_funcionario_conta (conta_id)
);

-- 11. Permissoes Dinamicas dos Funcionarios (RF06)
CREATE TABLE IF NOT EXISTS permissao_funcionario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    funcionario_id BIGINT NOT NULL,
    codigo_funcionalidade VARCHAR(60) NOT NULL,
    habilitado BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_permissao_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario(id) ON DELETE CASCADE,
    UNIQUE KEY uk_funcionario_funcionalidade (funcionario_id, codigo_funcionalidade)
);

-- 12. Clientes (RF20)
CREATE TABLE IF NOT EXISTS cliente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    telefone_validado BOOLEAN NOT NULL DEFAULT FALSE,
    endereco_id BIGINT NOT NULL,
    receber_promocao BOOLEAN NOT NULL DEFAULT TRUE,
    conta_id BIGINT NOT NULL,
    usuario_id BIGINT UNIQUE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_cliente_endereco FOREIGN KEY (endereco_id) REFERENCES endereco(id),
    CONSTRAINT fk_cliente_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    INDEX idx_cliente_conta (conta_id),
    INDEX idx_cliente_telefone (telefone)
);

-- 13. Tabela Auxiliar OTP de SMS Simulado (RF07, RF20)
CREATE TABLE IF NOT EXISTS codigo_otp (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    telefone VARCHAR(20) NOT NULL,
    codigo VARCHAR(6) NOT NULL,
    expiracao DATETIME NOT NULL,
    validado BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_telefone (telefone)
);
