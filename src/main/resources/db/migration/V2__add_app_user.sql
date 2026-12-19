DROP TABLE IF EXISTS app_user;

CREATE TABLE app_user (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    client_id     BIGINT,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT fk_app_user_client FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT ck_app_user_role CHECK (role IN ('TECHNICIAN', 'CLIENT', 'ADMIN')),
    CONSTRAINT ck_app_user_client CHECK (
        (role = 'CLIENT' AND client_id IS NOT NULL)
        OR (role <> 'CLIENT' AND client_id IS NULL))
);

CREATE INDEX idx_app_user_client ON app_user (client_id);