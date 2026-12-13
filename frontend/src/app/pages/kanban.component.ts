import { DatePipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { stages, stageKeys } from '../core/crm';
import { QuoteRequest, RequestStatus } from '../core/models';

@Component({
  selector: 'app-kanban',
  standalone: true,
  imports: [DatePipe],
  template: `
    <p>
      Arrastra una tarjeta o elige su etapa. Comparte la propuesta desde la ficha. Solo el cliente puede
      aceptar e iniciar la asesoría.
    </p>
    <div class="board" role="region" tabindex="0" aria-label="Tablero comercial por etapa">
      @for (column of columns(); track column.key) {
        <section
          [attr.data-stage]="column.key"
          [class.target]="target === column.key"
          (dragover)="over($event, column.key)"
          (drop)="drop($event, column.key)"
          (dragleave)="leave($event)"
        >
          <h2>
            {{ stages[column.key] }} <span>{{ column.items.length }}</span>
          </h2>
          @for (r of column.items; track r.id) {
            <article
              [draggable]="!busy() && r.status !== 'ASESORIA_INICIADA'"
              (dragstart)="start($event, r)"
              (dragend)="resetDrag()"
            >
              <button type="button" (click)="openRequest.emit(r)">
                <small
                  >{{ r.source === 'WHATSAPP' ? 'WhatsApp' : 'Formulario' }}
                  <time>{{ r.createdAt | date: 'd MMM' : '-0500' }}</time></small
                >
                <b>{{ r.company }}</b>
                <span>{{ r.fullName }}</span>
                <p>{{ r.need }}</p>
              </button>
              @if (r.status === 'ASESORIA_INICIADA') {
                <strong>✓ Propuesta aceptada</strong>
              } @else {
                <select
                  [attr.aria-label]="'Mover ' + r.company"
                  [value]="r.status"
                  [disabled]="busy()"
                  (change)="choose($event, r)"
                >
                  <option value="NUEVA">Nueva</option>
                  <option value="EN_REVISION">En revisión</option>
                  <option value="PROPUESTA_ENVIADA">Propuesta enviada</option>
                  <option value="DESCARTADA">Descartada</option>
                </select>
              }
            </article>
          } @empty {
            <div class="blank">Sin solicitudes</div>
          }
        </section>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      p,
      .blank {
        font-size: 13px;
        color: #56675a;
        line-height: 1.5;
        margin: 0 0 18px;
      }
      .board {
        display: grid;
        grid-template-columns: repeat(5, minmax(185px, 1fr));
        gap: 12px;
        overflow-x: auto;
        scroll-snap-type: x proximity;
        padding-bottom: 12px;
      }
      section {
        background: #eaeee7;
        border-radius: 10px;
        padding: 10px;
        scroll-snap-align: start;
        border-top: 4px solid var(--accent);
        --accent: #d7a155;
        min-height: 300px;
      }
      [data-stage='EN_REVISION'] {
        --accent: #879db3;
      }
      [data-stage='PROPUESTA_ENVIADA'] {
        --accent: #91a676;
      }
      [data-stage='ASESORIA_INICIADA'] {
        --accent: #37775c;
      }
      [data-stage='DESCARTADA'] {
        --accent: #c48269;
      }
      .target {
        box-shadow: inset 0 0 0 2px var(--accent);
        background: #e1e9de;
      }
      h2,
      small {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 4px;
      }
      h2 {
        font: 700 13px var(--display);
        margin: 3px 0 14px;
      }
      h2 span {
        background: #fffefa;
        border-radius: 20px;
        padding: 3px 7px;
        font-size: 11px;
      }
      article {
        background: #fffefa;
        border: 1px solid #dce2d9;
        border-radius: 8px;
        padding: 14px 12px;
        margin-bottom: 10px;
        box-shadow: 0 2px 4px #17321b05;
      }
      article:hover {
        border-color: var(--accent);
      }
      button {
        display: block;
        width: 100%;
        text-align: left;
        border: none;
        padding: 0;
        background: none;
        cursor: pointer;
        font-size: 12px;
        overflow-wrap: anywhere;
        color: var(--ink);
      }
      small {
        font-size: 11px;
        color: #536458;
      }
      b {
        display: block;
        font-size: 14px;
        margin: 16px 0 5px;
      }
      button p {
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        font-size: 12px;
        margin: 10px 0 14px;
      }
      select,
      strong {
        display: block;
        width: 100%;
        background: #f1f5ee;
        border: 1px solid var(--line);
        border-radius: 5px;
        font-size: 11px;
        color: var(--dark);
        padding: 8px 4px;
      }
      strong {
        border-color: transparent;
        text-align: center;
      }
      .blank {
        text-align: center;
        padding: 20px 4px;
        border: 1px dashed #b8c6b7;
        border-radius: 8px;
      }
      @media (max-width: 700px) {
        .board {
          grid-template-columns: repeat(5, 78%);
        }
        select {
          font-size: 15px;
          min-height: 44px;
        }
      }
    `,
  ],
})
export class KanbanComponent {
  readonly requests = input.required<QuoteRequest[]>();
  readonly busy = input(false);
  readonly openRequest = output<QuoteRequest>();
  readonly move = output<{ request: QuoteRequest; status: RequestStatus }>();
  readonly stages = stages;
  readonly columns = computed(() =>
    stageKeys.map((key) => ({
      key,
      items: this.requests().filter((r) => r.status === key),
    })),
  );
  private dragging?: QuoteRequest;
  target?: RequestStatus;

  choose(event: Event, request: QuoteRequest) {
    const select = event.target as HTMLSelectElement;
    const status = select.value as RequestStatus;
    select.value = request.status;
    this.move.emit({ request, status });
  }
  start(event: DragEvent, request: QuoteRequest) {
    if (this.busy() || request.status === 'ASESORIA_INICIADA') return event.preventDefault();
    this.dragging = request;
    event.dataTransfer?.setData('text/plain', request.id);
  }
  over(event: DragEvent, status: RequestStatus) {
    if (!this.dragging || status === 'ASESORIA_INICIADA' || status === this.dragging.status) return;
    event.preventDefault();
    this.target = status;
  }
  leave(event: DragEvent) {
    if (!(event.currentTarget as HTMLElement).contains(event.relatedTarget as Node | null))
      this.target = undefined;
  }
  drop(event: DragEvent, status: RequestStatus) {
    event.preventDefault();
    if (this.dragging && status !== 'ASESORIA_INICIADA') this.move.emit({ request: this.dragging, status });
    this.resetDrag();
  }
  resetDrag() {
    this.dragging = undefined;
    this.target = undefined;
  }
}
