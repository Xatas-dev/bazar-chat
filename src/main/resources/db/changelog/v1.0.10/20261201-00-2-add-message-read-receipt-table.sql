CREATE TABLE IF NOT EXISTS message_read_receipt
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    UUID                     NOT NULL,
    message_id BIGINT                   NOT NULL REFERENCES message (id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_message_read_receipt_message_user UNIQUE (message_id, user_id)
);