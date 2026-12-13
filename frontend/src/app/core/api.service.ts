import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Advisory, ClientProposal, CommercialSummary, InternalNote, Proposal, QuoteRequest, QuoteRequestInput, RequestStatus, WhatsAppInquiry } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  login(username: string, password: string) { return this.http.post<{token:string;username:string}>('/api/auth/login', {username,password}); }
  publicContact() { return this.http.get<{whatsappNumber: string}>('/api/public/contact'); }
  submitRequest(form: QuoteRequestInput, key: string) {
    return this.http.post<QuoteRequest>('/api/public/requests', form, {headers: {'Idempotency-Key': key}});
  }
  listRequests(status?: RequestStatus | ''): Observable<QuoteRequest[]> {
    const params = status ? new HttpParams().set('status',status) : undefined;
    return this.http.get<QuoteRequest[]>('/api/admin/requests', {params});
  }
  registerWhatsApp(form: WhatsAppInquiry, key: string) {
    return this.http.post<QuoteRequest>('/api/admin/requests/whatsapp', form, {headers: {'Idempotency-Key': key}});
  }
  dashboard() { return this.http.get<CommercialSummary>('/api/admin/dashboard'); }
  proposalPdf(id: string, access: 'admin' | 'public') {
    return this.http.get(`/api/${access}/proposals/${encodeURIComponent(id)}/pdf`, {responseType: 'blob'});
  }
  setStatus(id: string, status: RequestStatus, previousStatus: RequestStatus) { return this.http.put<QuoteRequest>(`/api/admin/requests/${id}/status`,{status, previousStatus}); }
  notes(id:string) { return this.http.get<InternalNote[]>(`/api/admin/requests/${id}/notes`); }
  addNote(id:string,body:string) { return this.http.post<InternalNote>(`/api/admin/requests/${id}/notes`,{body}); }
  proposals(id:string) { return this.http.get<Proposal[]>(`/api/admin/requests/${id}/proposals`); }
  createProposal(id:string,data:Pick<Proposal,'scope'|'deliverables'|'timeline'|'price'|'currency'|'validUntil'>) { return this.http.post<Proposal>(`/api/admin/requests/${id}/proposals`,data); }
  shareProposal(id:string) { return this.http.post<Proposal>(`/api/admin/proposals/${id}/share`,{}); }
  clientProposal(token:string) { return this.http.get<ClientProposal>(`/api/public/proposals/${token}`); }
  accept(token:string) { return this.http.post<Advisory>(`/api/public/proposals/${token}/accept`,{}); }
  requestChanges(token:string,message:string) { return this.http.post<{message:string}>(`/api/public/proposals/${token}/changes`,{message}); }
  advisories() { return this.http.get<Advisory[]>('/api/admin/advisories'); }
}
