export type RequestStatus = 'NUEVA' | 'EN_REVISION' | 'PROPUESTA_ENVIADA' | 'ASESORIA_INICIADA' | 'DESCARTADA';
export interface WhatsAppInquiry { fullName: string; company: string; phone: string; need: string; }
export interface QuoteRequestInput extends WhatsAppInquiry { businessType: string; city: string; locations: number; email: string; meeting: string; }
export interface QuoteRequest extends WhatsAppInquiry { id: string; businessType: string | null; city: string | null; locations: number | null; email: string | null; meeting: string; source: 'FORMULARIO' | 'WHATSAPP'; status: RequestStatus; createdAt: string; }
export interface InternalNote { id: string; body: string; author: string; createdAt: string; }
export interface Proposal { id: string; requestId: string; version: number; scope: string; deliverables: string; timeline: string; price: number; currency: string; validUntil: string; shareToken: string; sharedAt: string | null; createdAt: string; clientName: string; company: string; }
export interface ClientProposal { id: string; version: number; scope: string; deliverables: string; timeline: string; price: number; currency: string; validUntil: string; clientName: string; company: string; current: boolean; expired: boolean; accepted: boolean; }
export interface Advisory { id: string; requestId: string; proposalId: string; proposalVersion: number; acceptedAt: string; status: string; clientName: string; company: string; deliverables: string; scope: string; timeline: string; }

export interface CommercialSummary {
  sharedRequests: number;
  acceptedRequests: number;
  acceptedTotals: Record<string, number>;
}
