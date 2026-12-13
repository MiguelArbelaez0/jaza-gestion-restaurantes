import { Component, inject, input } from '@angular/core';
import { finalize } from 'rxjs';
import { ApiService } from '../core/api.service';

@Component({
  selector: 'app-proposal-pdf',
  standalone: true,
  template: `
    <button
      class="button button-outline"
      type="button"
      (click)="download()"
      [disabled]="busy"
      [attr.aria-label]="'Descargar PDF de la versión ' + version()"
    >
      <span aria-hidden="true">↓</span> {{ busy ? 'Preparando…' : 'Descargar PDF' }}
    </button>
    @if (failed) {
      <p role="alert">No se pudo descargar el PDF. Inténtalo de nuevo.</p>
    }
  `,
  styles: [
    `
      :host {
        display: block;
        margin-top: 14px;
      }
      .button {
        width: 100%;
        gap: 8px;
        padding: 0 12px;
        min-height: 42px;
        font-size: 13px;
      }
      p {
        font-size: 13px;
        color: #8e361a;
      }
    `,
  ],
})
export class ProposalPdfComponent {
  readonly identifier = input.required<string>();
  readonly access = input.required<'admin' | 'public'>();
  readonly version = input.required<number>();
  private readonly api = inject(ApiService);
  busy = false;
  failed = false;

  download() {
    if (this.busy) return;
    this.busy = true;
    this.failed = false;
    const version = this.version();
    this.api
      .proposalPdf(this.identifier(), this.access())
      .pipe(finalize(() => (this.busy = false)))
      .subscribe({
        next: (file) => {
          const url = URL.createObjectURL(file);
          const link = document.createElement('a');
          link.href = url;
          link.download = `JAZA-propuesta-v${version}.pdf`;
          link.click();
          setTimeout(() => URL.revokeObjectURL(url), 60000);
        },
        error: () => (this.failed = true),
      });
  }
}
