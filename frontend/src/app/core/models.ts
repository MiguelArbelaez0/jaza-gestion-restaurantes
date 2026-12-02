export type RequestStatus = 'NUEVA' | 'EN_REVISION' | 'PROPUESTA_ENVIADA' | 'ASESORIA_INICIADA' | 'DESCARTADA';
export interface QuoteRequest { id: string; fullName: string; company: string; businessType: string; city: string; locations: number; email: string; phone: string; need: string; meeting: string; status: RequestStatus; createdAt: string; }
export type QuoteRequestInput = Omit<QuoteRequest, 'id' | 'status' | 'createdAt'>;
export interface InternalNote { id: string; body: string; author: string; createdAt: string; }
export interface Proposal { id: string; requestId: string; version: number; scope: string; deliverables: string; timeline: string; price: number; currency: string; validUntil: string; shareToken: string; sharedAt: string | null; createdAt: string; clientName: string; company: string; }
export interface ClientProposal { id: string; version: number; scope: string; deliverables: string; timeline: string; price: number; currency: string; validUntil: string; clientName: string; company: string; current: boolean; expired: boolean; accepted: boolean; }
export interface Advisory { id: string; requestId: string; proposalId: string; proposalVersion: number; acceptedAt: string; status: string; clientName: string; company: string; deliverables: string; scope: string; timeline: string; }
