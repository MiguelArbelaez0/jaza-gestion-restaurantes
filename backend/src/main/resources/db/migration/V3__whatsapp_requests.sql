ALTER TABLE quote_requests
    ADD COLUMN source VARCHAR(12) NOT NULL DEFAULT 'FORMULARIO'
        CHECK (source IN ('FORMULARIO', 'WHATSAPP')),
    ALTER COLUMN business_type DROP NOT NULL,
    ALTER COLUMN city DROP NOT NULL,
    ALTER COLUMN locations DROP NOT NULL,
    ALTER COLUMN email DROP NOT NULL,
    ADD CONSTRAINT form_requires_business_details CHECK (
        source <> 'FORMULARIO' OR
        (business_type IS NOT NULL AND city IS NOT NULL AND locations IS NOT NULL AND email IS NOT NULL)
    );
