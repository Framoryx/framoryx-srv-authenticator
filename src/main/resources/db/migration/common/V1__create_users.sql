CREATE TABLE users (
    id                  UUID                     NOT NULL,
    name                VARCHAR(120)             NOT NULL,
    email_ciphertext    VARCHAR(512)             NOT NULL,
    email_hash          VARCHAR(64)              NOT NULL,
    document_ciphertext VARCHAR(512)             NOT NULL,
    document_hash       VARCHAR(64)              NOT NULL,
    phone_ciphertext    VARCHAR(512)             NOT NULL,
    password_hash       VARCHAR(255)             NOT NULL,
    status              VARCHAR(20)              NOT NULL,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    version             BIGINT                   NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email_hash UNIQUE (email_hash),
    CONSTRAINT uk_users_document_hash UNIQUE (document_hash),
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
