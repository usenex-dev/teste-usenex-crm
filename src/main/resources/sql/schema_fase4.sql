USE usenex_crm;

-- 14. Promocoes (RF14, RF15, RF16, RF17)
CREATE TABLE IF NOT EXISTS promocao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    desconto DECIMAL(5, 2) NOT NULL,
    prazo DATE NOT NULL,
    tipo_disparo ENUM('VALIDADE', 'SELECAO') NOT NULL,
    conta_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_promocao_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_promocao_conta (conta_id)
);

CREATE TABLE IF NOT EXISTS promocao_produto (
    promocao_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    PRIMARY KEY (promocao_id, produto_id),
    CONSTRAINT fk_pp_promocao FOREIGN KEY (promocao_id) REFERENCES promocao(id) ON DELETE CASCADE,
    CONSTRAINT fk_pp_produto FOREIGN KEY (produto_id) REFERENCES produto(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS promocao_servico (
    promocao_id BIGINT NOT NULL,
    servico_id BIGINT NOT NULL,
    PRIMARY KEY (promocao_id, servico_id),
    CONSTRAINT fk_ps_promocao FOREIGN KEY (promocao_id) REFERENCES promocao(id) ON DELETE CASCADE,
    CONSTRAINT fk_ps_servico FOREIGN KEY (servico_id) REFERENCES servico(id) ON DELETE CASCADE
);

-- 15. Vendas (PDV) e Itens de Venda (RF18, RF19)
CREATE TABLE IF NOT EXISTS venda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10, 2) NOT NULL,
    desconto DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    valor_total DECIMAL(10, 2) NOT NULL,
    forma_pagamento ENUM('DINHEIRO', 'PIX', 'CARTAO_DEBITO', 'CARTAO_CREDITO') NOT NULL DEFAULT 'PIX',
    autorizado_por_id BIGINT NULL,
    funcionario_id BIGINT NULL,
    cliente_id BIGINT NULL,
    conta_id BIGINT NOT NULL,
    CONSTRAINT fk_venda_autorizado FOREIGN KEY (autorizado_por_id) REFERENCES usuario(id),
    CONSTRAINT fk_venda_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
    CONSTRAINT fk_venda_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    CONSTRAINT fk_venda_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_venda_conta (conta_id)
);

CREATE TABLE IF NOT EXISTS item_venda (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    venda_id BIGINT NOT NULL,
    tipo_item ENUM('PRODUTO', 'SERVICO') NOT NULL,
    produto_id BIGINT NULL,
    servico_id BIGINT NULL,
    quantidade DECIMAL(10, 3) NOT NULL,
    preco_unitario DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_item_venda FOREIGN KEY (venda_id) REFERENCES venda(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto(id),
    CONSTRAINT fk_item_servico FOREIGN KEY (servico_id) REFERENCES servico(id)
);

-- 16. Logs de Exclusao (RF08)
CREATE TABLE IF NOT EXISTS log_exclusao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entidade VARCHAR(50) NOT NULL,
    item_nome VARCHAR(150) NOT NULL,
    usuario_id BIGINT NOT NULL,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lido_subadmin BOOLEAN NOT NULL DEFAULT FALSE,
    conta_id BIGINT NOT NULL,
    CONSTRAINT fk_log_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_log_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_log_conta (conta_id)
);
