-- Recebimentos de débitos a prazo (fiado). Cada recebimento entra no caixa aberto de quem recebeu.
-- O ENUM espelha FormaPagamento; A_PRAZO é recusado na aplicação.

CREATE TABLE debito_pagamentos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    debito_id BIGINT NOT NULL,
    caixa_id BIGINT NOT NULL,
    operador_id BIGINT NOT NULL,
    forma_pagamento ENUM ('A_PRAZO', 'CREDITO', 'DEBITO', 'DINHEIRO', 'PIX') NOT NULL,
    valor DECIMAL(10, 2) NOT NULL,
    observacao VARCHAR(255) DEFAULT NULL,
    criado_em DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_debito_pagamentos_debito FOREIGN KEY (debito_id) REFERENCES debitos_livraria (id),
    CONSTRAINT fk_debito_pagamentos_caixa FOREIGN KEY (caixa_id) REFERENCES caixas (id),
    CONSTRAINT fk_debito_pagamentos_operador FOREIGN KEY (operador_id) REFERENCES usuarios (id)
) ENGINE = InnoDB;
