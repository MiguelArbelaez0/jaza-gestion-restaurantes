CREATE TABLE quote_requests (
  id UUID PRIMARY KEY, full_name VARCHAR(120) NOT NULL, company VARCHAR(160) NOT NULL,
  business_type VARCHAR(100) NOT NULL, city VARCHAR(100) NOT NULL, locations INTEGER NOT NULL CHECK (locations > 0),
  email VARCHAR(180) NOT NULL, phone VARCHAR(40) NOT NULL, need TEXT NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'NUEVA', created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE internal_notes (
  id UUID PRIMARY KEY, request_id UUID NOT NULL REFERENCES quote_requests(id) ON DELETE CASCADE,
  body TEXT NOT NULL, author VARCHAR(100) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE proposals (
  id UUID PRIMARY KEY, request_id UUID NOT NULL REFERENCES quote_requests(id) ON DELETE CASCADE,
  version INTEGER NOT NULL, scope TEXT NOT NULL, deliverables TEXT NOT NULL, timeline VARCHAR(180) NOT NULL,
  price NUMERIC(14,2) NOT NULL CHECK (price >= 0), currency VARCHAR(3) NOT NULL,
  valid_until DATE NOT NULL, share_token UUID NOT NULL UNIQUE, shared_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE(request_id, version)
);
CREATE TABLE advisories (
  id UUID PRIMARY KEY, request_id UUID NOT NULL UNIQUE REFERENCES quote_requests(id),
  proposal_id UUID NOT NULL REFERENCES proposals(id), accepted_at TIMESTAMPTZ NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'INICIADA', created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_requests_status_created ON quote_requests(status, created_at DESC);
CREATE INDEX idx_proposals_request_version ON proposals(request_id, version DESC);

-- Datos de demostración ficticios para el entorno local.
INSERT INTO quote_requests (id,full_name,company,business_type,city,locations,email,phone,need,status,created_at,updated_at) VALUES
 ('11111111-1111-4111-8111-111111111111','Valentina Demo','Mesa Verde Demo','Restaurante','Bogotá',1,'valentina@example.com','+57 300 000 0101','Queremos ordenar nuestros procesos de servicio y revisar la rentabilidad del menú. Estos datos son ficticios.','NUEVA',now()-interval '2 days',now()-interval '2 days'),
 ('22222222-2222-4222-8222-222222222222','Andrés Ejemplo','Café de Barrio Demo','Cafetería','Medellín',2,'andres@example.com','+57 300 000 0102','Buscamos acompañamiento para estandarizar la operación de nuestras dos sedes. Datos ficticios.','PROPUESTA_ENVIADA',now()-interval '1 day',now()-interval '1 day');
INSERT INTO internal_notes (id,request_id,body,author,created_at) VALUES
 ('33333333-3333-4333-8333-333333333333','11111111-1111-4111-8111-111111111111','Solicitud de demostración: validar costos de menú en la primera conversación.','Equipo JAZA',now()-interval '1 day');
INSERT INTO proposals (id,request_id,version,scope,deliverables,timeline,price,currency,valid_until,share_token,shared_at,created_at) VALUES
 ('44444444-4444-4444-8444-444444444444','22222222-2222-4222-8222-222222222222',1,'Acompañamiento de demostración para revisar procesos de servicio y operación de las dos sedes.','Diagnóstico operativo\nMapa de procesos prioritarios\nPlan de acción inicial','4 semanas',1800000,'COP',current_date+14,'55555555-5555-4555-8555-555555555555',now(),now());
