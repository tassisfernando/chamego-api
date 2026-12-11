-- Composição N:N de kits (itens obrigatórios/opcionais) e data de pagamento do pedido.

CREATE TABLE kit_itens (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    kit_id              UUID NOT NULL REFERENCES produto (id) ON DELETE CASCADE,
    item_produto_id     UUID REFERENCES produto (id),
    item_insumo_id      UUID REFERENCES insumo (id),
    quantidade          NUMERIC(14, 3) NOT NULL,
    obrigatorio         BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_kit_itens_quantidade CHECK (quantidade > 0),
    CONSTRAINT ck_kit_itens_referencia CHECK (
        (item_produto_id IS NOT NULL AND item_insumo_id IS NULL)
        OR (item_produto_id IS NULL AND item_insumo_id IS NOT NULL)
    )
);

CREATE INDEX ix_kit_itens_kit ON kit_itens (kit_id);
CREATE INDEX ix_kit_itens_produto ON kit_itens (item_produto_id);
CREATE INDEX ix_kit_itens_insumo ON kit_itens (item_insumo_id);

CREATE UNIQUE INDEX uq_kit_itens_produto
    ON kit_itens (kit_id, item_produto_id)
    WHERE item_produto_id IS NOT NULL;

CREATE UNIQUE INDEX uq_kit_itens_insumo
    ON kit_itens (kit_id, item_insumo_id)
    WHERE item_insumo_id IS NOT NULL;

CREATE TABLE item_pedido_kit_opcional (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_pedido_id      UUID NOT NULL REFERENCES item_pedido (id) ON DELETE CASCADE,
    item_produto_id     UUID REFERENCES produto (id),
    item_insumo_id      UUID REFERENCES insumo (id),
    CONSTRAINT ck_item_pedido_kit_opcional_ref CHECK (
        (item_produto_id IS NOT NULL AND item_insumo_id IS NULL)
        OR (item_produto_id IS NULL AND item_insumo_id IS NOT NULL)
    )
);

CREATE INDEX ix_item_pedido_kit_opcional_item ON item_pedido_kit_opcional (item_pedido_id);

ALTER TABLE pedido
    ADD COLUMN data_pagamento DATE;