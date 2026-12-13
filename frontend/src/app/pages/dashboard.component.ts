import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, Subscription } from 'rxjs';
import { WhatsAppInquiryComponent } from './whatsapp-inquiry.component';
import { KanbanComponent } from './kanban.component';
import { OverviewComponent } from './overview.component';
import { ProposalPdfComponent } from './proposal-pdf.component';
import { ApiService } from '../core/api.service';
import {
  Advisory,
  CommercialSummary,
  InternalNote,
  Proposal,
  QuoteRequest,
  RequestStatus,
} from '../core/models';
import { stages, stageKeys, clientGroups, matchesRequest, normalize } from '../core/crm';

type Tab = 'overview' | 'requests' | 'board' | 'clients' | 'advisories';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    WhatsAppInquiryComponent,
    OverviewComponent,
    KanbanComponent,
    ProposalPdfComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  private fb = inject(FormBuilder);
  private refresh?: Subscription;
  private details?: Subscription;
  readonly stages = stages;
  readonly stageKeys = stageKeys;
  readonly sections: { key: Tab; label: string; path: string }[] = [
    { key: 'overview', label: 'Resumen', path: 'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z' },
    { key: 'board', label: 'Kanban', path: 'M3 3h18v18H3z M8 7v8 M12 7v5 M16 7v9' },
    {
      key: 'clients',
      label: 'Clientes',
      path: 'M12 21v-2a5 5 0 0 0-10 0v2 M11 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M16 4a4 4 0 0 1 0 8 M17 15q5 0 5 6',
    },
    { key: 'requests', label: 'Solicitudes', path: 'M4 3h16v18H4z M8 8h8 M8 12h8 M8 16h4' },
    { key: 'advisories', label: 'Asesorías', path: 'M21 12a9 9 0 1 1-9-9 M8 11l4 4 9-11' },
  ];
  readonly titles: Record<Tab, string> = {
    overview: 'Resumen comercial',
    board: 'Tablero Kanban',
    clients: 'Clientes',
    requests: 'Solicitudes',
    advisories: 'Asesorías iniciadas',
  };
  requests: QuoteRequest[] = [];
  filtered: QuoteRequest[] = [];
  advisories: Advisory[] = [];
  visibleAdvisories: Advisory[] = [];
  clients: QuoteRequest[][] = [];
  summary?: CommercialSummary;
  selected: QuoteRequest | null = null;
  notes: InternalNote[] = [];
  proposals: Proposal[] = [];
  tab: Tab = 'overview';
  filter: RequestStatus | '' = '';
  search = '';
  error = '';
  loading = false;
  showProposalForm = false;
  saving = false;
  toast = '';
  copied = '';
  proposalError = '';
  showInquiry = false;

  onInquiryRegistered(request: QuoteRequest) {
    this.showInquiry = false;
    this.requests = [request, ...this.requests.filter((row) => row.id !== request.id)];
    this.openRequest(request);
    this.toast = 'Consulta registrada. Ya puedes preparar la propuesta.';
    this.flash();
  }
  noteForm = this.fb.nonNullable.group({ body: ['', [Validators.required, Validators.maxLength(3000)]] });
  proposalForm = this.fb.nonNullable.group({
    scope: ['', [Validators.required]],
    deliverables: ['', [Validators.required]],
    timeline: ['', [Validators.required]],
    validUntil: ['', [Validators.required]],
    price: [null as number | null, [Validators.required, Validators.min(0.01)]],
    currency: ['COP', [Validators.required]],
  });

  ngOnInit() {
    if (!localStorage.getItem('jaza_token')) {
      this.logout();
      return;
    }
    this.reload();
  }
  reload() {
    this.refresh?.unsubscribe();
    this.loading = true;
    this.error = '';
    this.refresh = forkJoin({
      requests: this.api.listRequests(),
      summary: this.api.dashboard(),
      advisories: this.api.advisories(),
    }).subscribe({
      next: ({ requests, summary, advisories }) => {
        this.loading = false;
        this.requests = requests;
        this.summary = summary;
        this.advisories = advisories;
        this.applyFilter();
        if (this.selected && this.tab === 'requests') {
          this.selected = requests.find((r) => r.id === this.selected?.id) ?? null;
          this.loadDetails();
        }
      },
      error: (e) => {
        this.loading = false;
        if (e.status === 401 || e.status === 403) this.logout();
        else this.error = 'No se pudo actualizar el panel. Vuelve a intentarlo.';
      },
    });
  }
  applyFilter() {
    const term = normalize(this.search);
    const matches = this.requests.filter((r) => matchesRequest(r, term));
    this.filtered = this.filter ? matches.filter((r) => r.status === this.filter) : matches;
    const ids = new Set(matches.map((r) => r.id));
    this.visibleAdvisories = this.advisories.filter((a) => ids.has(a.requestId));
    this.clients = clientGroups(this.requests).filter((rows) => rows.some((r) => ids.has(r.id)));
  }
  find(value: string) {
    this.search = value;
    if (this.tab === 'overview' && value.trim()) this.tab = 'clients';
    this.applyFilter();
    if (this.tab === 'requests' && !this.filtered.some((r) => r.id === this.selected?.id))
      this.selected = null;
  }
  setFilter(value: RequestStatus | '') {
    this.filter = value;
    this.find(this.search);
  }
  setTab(tab: Tab) {
    this.tab = tab;
    this.search = '';
    this.setFilter('');
    this.reload();
    window.scrollTo({ top: 0, behavior: 'instant' });
  }
  openRequest(request: QuoteRequest) {
    this.tab = 'requests';
    this.search = '';
    this.setFilter('');
    this.select(request);
  }
  select(r: QuoteRequest) {
    this.selected = r;
    this.showProposalForm = false;
    this.proposalError = '';
    this.proposalForm.reset({ currency: 'COP' });
    this.noteForm.reset();
    this.notes = [];
    this.proposals = [];
    this.loadDetails();
    setTimeout(() =>
      document.querySelector('.request-detail')?.scrollIntoView({ block: 'nearest', behavior: 'instant' }),
    );
  }
  loadDetails() {
    this.details?.unsubscribe();
    const id = this.selected?.id;
    if (!id) return;
    this.details = forkJoin({ notes: this.api.notes(id), proposals: this.api.proposals(id) }).subscribe({
      next: (data) => {
        if (this.selected?.id === id) {
          this.notes = data.notes;
          this.proposals = data.proposals;
        }
      },
      error: () => {
        this.toast = 'No se pudo actualizar la ficha';
        this.flash();
      },
    });
  }
  changeStatus(r: QuoteRequest, select: HTMLSelectElement) {
    const status = select.value as RequestStatus;
    select.value = r.status;
    this.move(r, status);
  }
  move(request: QuoteRequest, status: RequestStatus) {
    if (
      this.saving ||
      this.loading ||
      status === request.status ||
      request.status === 'ASESORIA_INICIADA' ||
      status === 'ASESORIA_INICIADA'
    )
      return;
    this.saving = true;
    this.api.setStatus(request.id, status, request.status).subscribe({
      next: (r) => {
        this.saving = false;
        this.requests = this.requests.map((row) => (row.id === r.id ? r : row));
        if (this.selected?.id === r.id) this.selected = r;
        this.applyFilter();
        this.toast = 'Estado actualizado · ' + stages[r.status];
        this.flash();
      },
      error: (e) => {
        this.saving = false;
        this.toast = e.error?.message || 'No se pudo actualizar el estado';
        this.flash();
        this.reload();
      },
    });
  }
  addNote() {
    if (!this.selected || this.noteForm.invalid) return;
    this.saving = true;
    this.api.addNote(this.selected.id, this.noteForm.controls.body.value).subscribe({
      next: () => {
        this.noteForm.reset();
        this.saving = false;
        this.loadDetails();
      },
      error: (e) => {
        this.saving = false;
        this.toast = e.error?.message || 'No se pudo guardar la nota';
        this.flash();
      },
    });
  }
  createProposal() {
    if (!this.selected || this.proposalForm.invalid) return;
    this.saving = true;
    this.proposalError = '';
    const data = this.proposalForm.getRawValue();
    this.api
      .createProposal(this.selected.id, {
        ...data,
        price: data.price!,
        currency: data.currency as 'COP' | 'USD' | 'EUR',
      })
      .subscribe({
        next: () => {
          this.saving = false;
          this.showProposalForm = false;
          this.proposalForm.reset({ currency: 'COP' });
          this.reload();
        },
        error: (e) => {
          this.saving = false;
          this.proposalError = e.error?.message || 'No se pudo guardar la propuesta.';
        },
      });
  }
  share(p: Proposal) {
    if (this.saving) return;
    this.saving = true;
    this.api.shareProposal(p.id).subscribe({
      next: (updated) => {
        this.saving = false;
        this.proposals = this.proposals.map((x) => (x.id === p.id ? updated : x));
        this.copyLink(updated);
        this.reload();
      },
      error: (e) => {
        this.saving = false;
        this.toast = e.error?.message || 'No se pudo compartir la propuesta';
        this.flash();
      },
    });
  }
  shareUrl(p: Proposal) {
    return `${window.location.origin}/p/${p.shareToken}`;
  }
  async copyLink(p: Proposal) {
    try {
      await navigator.clipboard.writeText(this.shareUrl(p));
      this.copied = p.id;
      setTimeout(() => (this.copied = ''), 2500);
    } catch {
      this.toast = 'Selecciona y copia el enlace desde la ficha.';
      this.flash();
    }
  }
  statusLabel(v: RequestStatus) {
    return stages[v].toUpperCase();
  }
  initials(s: string) {
    return s
      .split(/\s+/)
      .slice(0, 2)
      .map((x) => x[0])
      .join('')
      .toUpperCase();
  }
  logout() {
    localStorage.removeItem('jaza_token');
    this.router.navigateByUrl('/equipo');
  }
  flash() {
    setTimeout(() => (this.toast = ''), 3500);
  }
}
