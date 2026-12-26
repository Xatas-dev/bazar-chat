CREATE TABLE IF NOT EXISTS chat_read_state
(
    id                   BIGSERIAL PRIMARY KEY,
    chat_id              BIGINT                   NOT NULL REFERENCES chat (id),
    user_id              UUID                     NOT NULL,
    last_read_message_id BIGINT                   NOT NULL REFERENCES message (id),
    last_read_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_chat_read_state_chat_user UNIQUE (chat_id, user_id)
);