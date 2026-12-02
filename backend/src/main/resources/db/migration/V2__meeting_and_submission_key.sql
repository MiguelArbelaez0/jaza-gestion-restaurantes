ALTER TABLE quote_requests
    ADD COLUMN meeting VARCHAR(12) NOT NULL DEFAULT 'Por definir'
        CHECK (meeting IN ('Por definir', 'Virtual', 'Presencial')),
    ADD COLUMN submission_key UUID UNIQUE;
