import { QuoteRequest, RequestStatus } from './models';

export const stages: Record<RequestStatus, string> = {
  NUEVA: 'Nueva',
  EN_REVISION: 'En revisión',
  PROPUESTA_ENVIADA: 'Propuesta enviada',
  ASESORIA_INICIADA: 'Asesoría iniciada',
  DESCARTADA: 'Descartada',
};

export const stageKeys = Object.keys(stages) as RequestStatus[];

export function normalize(value: string) {
  return value
    .trim()
    .toLocaleLowerCase('es')
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .replace(/\s+/g, ' ');
}

export function matchesRequest(request: QuoteRequest, term: string) {
  if (!term) return true;
  if (/^[+\d\s().-]+$/.test(term) && /\d/.test(term)) {
    if (request.phone.replace(/\D/g, '').includes(term.replace(/\D/g, ''))) return true;
  }
  return [request.company, request.fullName, request.email, request.city, request.phone].some(
    (field) => field && normalize(field).includes(term),
  );
}

export function clientGroups(requests: QuoteRequest[]) {
  const groups = new Map<string, QuoteRequest[]>();
  for (const request of requests) {
    const number = request.phone.replace(/\D/g, '') || normalize(request.phone);
    const key = normalize(request.company) + '|' + number;
    const history = groups.get(key) ?? [];
    history.push(request);
    groups.set(key, history);
  }
  return [...groups.values()];
}

export function monthlyRequests(requests: QuoteRequest[]) {
  const formatter = new Intl.DateTimeFormat('en-CA', {
    year: 'numeric',
    month: '2-digit',
    timeZone: 'America/Bogota',
  });
  const parts = formatter.formatToParts(new Date());
  const year = Number(parts.find((p) => p.type === 'year')?.value);
  const month = Number(parts.find((p) => p.type === 'month')?.value);
  const months = Array.from({ length: 6 }, (_, i) => {
    const date = new Date(Date.UTC(year, month - 6 + i, 15));
    return {
      key: formatter.format(date),
      label: date.toLocaleDateString('es-CO', { month: 'short', timeZone: 'America/Bogota' }),
      count: 0,
    };
  });
  for (const request of requests) {
    const key = formatter.format(new Date(request.createdAt));
    const bucket = months.find((m) => m.key === key);
    if (bucket) bucket.count++;
  }
  const max = Math.max(1, ...months.map((m) => m.count));
  return months.map((m) => ({ ...m, height: (m.count * 100) / max }));
}
