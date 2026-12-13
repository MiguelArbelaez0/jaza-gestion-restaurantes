-- La aceptación y la versión compartida determinan las etapas reservadas.
UPDATE quote_requests r
SET status = 'ASESORIA_INICIADA'
WHERE status <> 'ASESORIA_INICIADA'
  AND EXISTS (SELECT 1 FROM advisories a WHERE a.request_id = r.id);

UPDATE quote_requests r
SET status = CASE WHEN (
    SELECT p.shared_at FROM proposals p
    WHERE p.request_id = r.id ORDER BY p.version DESC LIMIT 1
) IS NOT NULL THEN 'PROPUESTA_ENVIADA' ELSE 'EN_REVISION' END
WHERE status IN ('PROPUESTA_ENVIADA', 'ASESORIA_INICIADA')
  AND NOT EXISTS (SELECT 1 FROM advisories a WHERE a.request_id = r.id);
