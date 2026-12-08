CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email TEXT NOT NULL,
                       password_hash TEXT NOT NULL,
                       role VARCHAR(16) NOT NULL,
                       active BOOLEAN NOT NULL,
                       manager_id UUID,

                       CONSTRAINT uk_users_email
                           UNIQUE (email),

                       CONSTRAINT ck_users_email_normalized
                           CHECK (email <> '' AND email = lower(btrim(email))),

                       CONSTRAINT ck_users_role
                           CHECK (role IN ('SALES', 'MANAGER', 'ADMIN')),

                       CONSTRAINT fk_users_manager
                           FOREIGN KEY (manager_id) REFERENCES users (id),

                       CONSTRAINT ck_users_manager_assignment
                           CHECK (manager_id IS NULL OR (role = 'SALES' AND manager_id <> id))
);

CREATE INDEX idx_users_manager_id ON users (manager_id);