-- =============================================================================
-- V30 — Internal chat: direct messages between any two logged-in accounts in
-- the same school (staff, teachers, students, parents). See ChatController.
-- =============================================================================
CREATE TABLE chat_messages (
    id             BIGSERIAL PRIMARY KEY,
    school_id      BIGINT NOT NULL,
    deleted        BOOLEAN NOT NULL DEFAULT false,
    sender_id      BIGINT NOT NULL,
    sender_name    VARCHAR(255) NOT NULL,
    recipient_id   BIGINT NOT NULL,
    recipient_name VARCHAR(255) NOT NULL,
    body           TEXT NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    read_at        TIMESTAMPTZ
);

ALTER TABLE chat_messages ADD CONSTRAINT fk_chat_messages_school
    FOREIGN KEY (school_id) REFERENCES schools(id);

-- Every read pattern is "this school's messages involving user X, newest first" (either as
-- sender or recipient) or "the conversation between X and Y" — both hit the same composite
-- shape, so one index on (school_id, sender_id) and one on (school_id, recipient_id) cover it.
CREATE INDEX idx_chat_messages_sender ON chat_messages (school_id, sender_id, created_at) WHERE deleted = false;
CREATE INDEX idx_chat_messages_recipient ON chat_messages (school_id, recipient_id, created_at) WHERE deleted = false;
