-- Formas de pagamento, condições (à vista, entrada + restante, parcelado) e status de entrega.

ALTER TABLE pedido
    ADD COLUMN forma_pagamento VARCHAR(30) NOT NULL DEFAULT 'PIX',
    ADD COLUMN condicao_pagamento VARCHAR(30) NOT NULL DEFAULT 'A_VISTA',
    ADD COLUMN valor_entrada NUMERIC(10, 2) NOT NULL DEFAULT 0,
    ADD COLUMN data_pagamento_restante DATE,
    ADD COLUMN numero_parcelas INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN status_pagamento VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    ADD COLUMN status_entrega VARCHAR(20) NOT NULL DEFAULT 'PENDENTE';

ALTER TABLE pedido
    ADD CONSTRAINT ck_pedido_forma_pagamento CHECK (
        forma_pagamento IN ('PIX', 'DINHEIRO', 'CARTAO_CREDITO')
    ),
    ADD CONSTRAINT ck_pedido_condicao_pagamento CHECK (
        condicao_pagamento IN ('A_VISTA', 'ENTRADA_E_RESTANTE', 'PARCELADO_CREDITO')
    ),
    ADD CONSTRAINT ck_pedido_status_pagamento CHECK (
        status_pagamento IN ('PENDENTE', 'PARCIAL', 'PAGO')
    ),
    ADD CONSTRAINT ck_pedido_status_entrega CHECK (
        status_entrega IN ('PENDENTE', 'ENTREGUE')
    ),
    ADD CONSTRAINT ck_pedido_valor_entrada CHECK (valor_entrada >= 0),
    ADD CONSTRAINT ck_pedido_numero_parcelas CHECK (numero_parcelas >= 1);

-- Vendas já confirmadas passam a constar como pagas (comportamento anterior implícito).
UPDATE pedido
SET status_pagamento = 'PAGO',
    valor_entrada = 0
WHERE status = 'CONFIRMADO';