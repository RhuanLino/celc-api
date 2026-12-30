-- Sessão de caixa (PDV), movimentos de sangria/suprimento e pagamentos múltiplos por venda.

CREATE TABLE caixas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    operador_id BIGINT NOT NULL,
    status ENUM ('ABERTO', 'FECHADO') NOT NULL,
    valor_abertura DECIMAL(10, 2) NOT NULL,
    aberto_em DATETIME(6) NOT NULL,
    fechado_em DATETIME(6) DEFAULT NULL,
    valor_esperado DECIMAL(10, 2) DEFAULT NULL,
    valor_contado DECIMAL(10, 2) DEFAULT NULL,
    diferenca DECIMAL(10, 2) DEFAULT NULL,
    observacao VARCHAR(255) DEFAULT NULL,
    criado_em DATETIME(6) NOT NULL,
    atualizado_em DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_caixas_operador FOREIGN KEY (operador_id) REFERENCES usuarios (id)
) ENGINE = InnoDB;

CREATE TABLE caixa_movimentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    caixa_id BIGINT NOT NULL,
    tipo ENUM ('SANGRIA', 'SUPRIMENTO') NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    motivo VARCHAR(255) DEFAULT NULL,
    usuario_id BIGINT NOT NULL,
    criado_em DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_caixa_movimentos_caixa FOREIGN KEY (caixa_id) REFERENCES caixas (id),
    CONSTRAINT fk_caixa_movimentos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE = InnoDB;

-- Ainda não há endpoint que crie vendas, então a tabela está vazia e caixa/operador podem ser NOT NULL.
ALTER TABLE vendas
    ADD COLUMN caixa_id BIGINT NOT NULL AFTER id,
    ADD COLUMN operador_id BIGINT NOT NULL AFTER caixa_id,
    ADD COLUMN status ENUM ('FINALIZADA', 'CANCELADA') NOT NULL DEFAULT 'FINALIZADA' AFTER data_venda,
    ADD COLUMN desconto DECIMAL(10, 2) NOT NULL DEFAULT 0 AFTER total,
    ADD COLUMN troco DECIMAL(10, 2) NOT NULL DEFAULT 0 AFTER desconto,
    DROP COLUMN forma_pagamento,
    ADD CONSTRAINT fk_vendas_caixa FOREIGN KEY (caixa_id) REFERENCES caixas (id),
    ADD CONSTRAINT fk_vendas_operador FOREIGN KEY (operador_id) REFERENCES usuarios (id);

CREATE TABLE venda_pagamentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    venda_id BIGINT NOT NULL,
    forma_pagamento ENUM ('A_PRAZO', 'CREDITO', 'DEBITO', 'DINHEIRO', 'PIX') NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_venda_pagamentos_venda FOREIGN KEY (venda_id) REFERENCES vendas (id)
) ENGINE = InnoDB;
