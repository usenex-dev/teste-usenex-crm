USE usenex_crm;

-- 5. Configuracao PIX do Admin-Master (salva uma vez e reutilizada nas cobrancas)
CREATE TABLE IF NOT EXISTS configuracao_pix_master (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chave_pix VARCHAR(150) NOT NULL,
    nome_recebedor VARCHAR(25) NOT NULL,
    cidade_recebedor VARCHAR(15) NOT NULL,
    atualizado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 6. Cobrancas PIX geradas pelo Admin-Master (RF04)
CREATE TABLE IF NOT EXISTS cobranca_pix (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_publico VARCHAR(36) NOT NULL UNIQUE,
    conta_id BIGINT NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    chave_pix VARCHAR(150) NOT NULL,
    qr_code_payload TEXT NOT NULL,
    link_pagamento VARCHAR(255) NOT NULL,
    status ENUM('PENDENTE', 'PAGO', 'CANCELADO') NOT NULL DEFAULT 'PENDENTE',
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cobranca_pix_conta FOREIGN KEY (conta_id) REFERENCES conta(id),
    INDEX idx_cobranca_conta (conta_id),
    INDEX idx_cobranca_codigo (codigo_publico)
);
