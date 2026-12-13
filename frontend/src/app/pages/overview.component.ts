import { CommonModule } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { clientGroups, monthlyRequests, stages } from '../core/crm';
import { CommercialSummary, QuoteRequest } from '../core/models';

@Component({
  selector: 'app-overview',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="metrics">
      <button (click)="view.emit('clients')">
        <span>Clientes</span><b>{{ clients() }}</b>
        <small>{{ requests().length }} solicitudes en total</small>
      </button>
      <button (click)="view.emit('board')">
        <span>Propuestas enviadas</span><b>{{ summary().sharedRequests }}</b>
        <small>Una por solicitud¹</small>
      </button>
      <button (click)="view.emit('advisories')">
        <span>Asesorías iniciadas</span><b>{{ summary().acceptedRequests }}</b>
        <small>Propuestas aceptadas</small>
      </button>
      <div class="featured">
        <span>Conversión</span><b>{{ conversion() | percent: '1.0-1' }}</b>
        <small>{{ summary().acceptedRequests }} de {{ summary().sharedRequests }} aceptadas</small>
      </div>
    </div>
    <div class="insights">
      <section>
        <header>
          <h2>Solicitudes por mes</h2>
          <small>Últimos 6 meses</small>
        </header>
        <div class="chart">
          @for (bar of months(); track bar.key) {
            <div>
              <b>{{ bar.count }}</b
              ><i [style.height.%]="bar.height * 0.7"></i><span>{{ bar.label }}</span>
            </div>
          }
        </div>
      </section>
      <section class="totals">
        <h2>Valor aceptado</h2>
        @for (amount of summary().acceptedTotals | keyvalue; track amount.key) {
          <strong>{{ amount.value | currency: amount.key : 'code' : '1.0-2' }}</strong>
        } @empty {
          <p>Sin propuestas aceptadas.</p>
        }
        <h3>Origen de las solicitudes</h3>
        <div class="split" [class.empty]="!requests().length">
          <i [style.width.%]="requests().length ? (100 * whatsapp()) / requests().length : 0"></i>
        </div>
        <div class="legend">
          <span
            >WhatsApp <b>{{ whatsapp() }}</b></span
          >
          <span
            >Formulario <b>{{ requests().length - whatsapp() }}</b></span
          >
        </div>
      </section>
    </div>
    <section class="latest">
      <header>
        <h2>Solicitudes recientes</h2>
        <button (click)="view.emit('requests')">Ver todas →</button>
      </header>
      @for (r of requests().slice(0, 5); track r.id) {
        <button class="recent" (click)="openRequest.emit(r)">
          <b>{{ r.company }}</b
          ><span>{{ r.fullName }}</span>
          <span>{{ r.source === 'WHATSAPP' ? 'WhatsApp' : 'Formulario' }}</span>
          <span class="status-pill" [attr.data-status]="r.status">{{ stages[r.status] }}</span>
          <time>{{ r.createdAt | date: 'd MMM' : '-0500' }}</time>
        </button>
      } @empty {
        <p>Registra la primera consulta de WhatsApp o espera una solicitud del formulario.</p>
      }
    </section>
    <p>
      ¹ La conversión se calcula sobre las solicitudes con al menos una propuesta compartida. Las nuevas
      versiones no se cuentan dos veces.
    </p>
  `,
  styles: [
    `
      :host {
        display: block;
        color: var(--ink);
        font-size: 13px;
      }
      .metrics,
      .insights {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 16px;
        margin-bottom: 16px;
      }
      section,
      .metrics > * {
        border: 1px solid var(--line);
        border-radius: 12px;
        background: #fffefa;
        padding: 22px;
        min-width: 0;
      }
      button {
        cursor: pointer;
        color: inherit;
        text-align: left;
        border: 0;
        background: transparent;
      }
      .metrics button:hover, .latest button:hover {
        background: #ecf1e9;
      }
      .metrics > * {
        display: grid;
        grid-template-rows: 1fr auto auto;
        gap: 8px;
        font-weight: 600;
        font-size: 14px;
      }
      .metrics b,
      strong {
        font: 700 34px var(--display);
        letter-spacing: -0.045em;
        color: var(--dark);
      }
      small,
      p {
        font-size: 12px;
        color: #606f64;
        font-weight: 400;
        line-height: 1.5;
      }
      .metrics .featured {
        background: var(--dark);
        color: white;
      }
      .featured b {
        color: white;
      }
      .featured small {
        color: #d1e3ce;
      }
      .insights {
        grid-template-columns: 1.55fr 1fr;
      }
      header,
      .legend {
        display: flex;
        gap: 10px;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
      }
      h2 {
        font: 700 17px var(--display);
        letter-spacing: -0.025em;
        margin: 0;
      }
      .chart {
        display: flex;
        height: 168px;
        gap: 6%;
        padding: 0 3%;
        margin-top: 10px;
        background: repeating-linear-gradient(to top, transparent 0 39px, #eaeee7 39px 40px) 0 21px;
      }
      .chart div {
        display: flex;
        flex: 1;
        align-items: center;
        justify-content: end;
        flex-direction: column;
        gap: 6px;
      }
      .chart i {
        width: 85%;
        max-width: 54px;
        background: #a9bea5;
        border-radius: 5px 5px 0 0;
      }
      .chart div:last-child i {
        background: var(--dark);
      }
      .chart span,
      .legend {
        font-size: 12px;
        color: #54665a;
      }
      .chart span {
        text-transform: capitalize;
      }
      strong {
        display: block;
        font-size: clamp(21px, 2.1vw, 32px);
        overflow-wrap: anywhere;
        margin-top: 10px;
      }
      h3 {
        font-size: 13px;
        padding-top: 18px;
        margin: 20px 0 12px;
        border-top: 1px solid var(--line);
      }
      .split {
        height: 8px;
        background: #e7a385;
        border-radius: 4px;
        overflow: hidden;
        margin-bottom: 12px;
      }
      .split.empty { background: var(--line); }
      .split i {
        display: block;
        height: 100%;
        background: #427359;
      }
      .legend span:before {
        content: '';
        display: inline-block;
        width: 8px;
        height: 8px;
        background: #427359;
        border-radius: 50%;
        margin-right: 6px;
      }
      .legend span + span:before {
        background: #e7a385;
      }
      .latest header {
        margin-bottom: 14px;
      }
      .latest header button {
        font-weight: 700;
        color: var(--dark);
        font-size: 13px;
        padding: 6px 0;
      }
      .recent {
        display: grid;
        grid-template-columns: 1.3fr 1fr 0.8fr 1fr auto;
        align-items: center;
        width: 100%;
        gap: 12px;
        padding: 12px 0;
        border-top: 1px solid #e8ece6;
        font-size: 13px;
        overflow-wrap: anywhere;
      }
      .recent span,
      .recent time {
        color: #566357;
      }
      .recent .status-pill {
        justify-self: start;
        font-size: 11px;
        text-transform: none;
        letter-spacing: 0;
      }
      @media (max-width: 1080px) {
        .metrics {
          grid-template-columns: 1fr 1fr;
        }
        .insights {
          grid-template-columns: 1fr 1fr;
        }
      }
      @media (max-width: 930px) {
        .insights {
          grid-template-columns: 1fr;
        }
        .metrics,
        .insights {
          gap: 10px;
        }
        .recent {
          grid-template-columns: 1fr auto;
          gap: 5px;
        }
        .recent span:nth-child(2),
        time {
          display: none;
        }
        .recent span:nth-child(3) {
          grid-row: 2;
        }
        .recent .status-pill {
          grid-area: 1/2/3/3;
          align-self: center;
        }
        .metrics > *,
        section {
          padding: 14px;
        }
        .metrics > * {
          font-size: 13px;
        }
        .metrics b {
          font-size: 28px;
        }
        small {
          font-size: 11px;
        }
      }
    `,
  ],
})
export class OverviewComponent {
  readonly requests = input.required<QuoteRequest[]>();
  readonly summary = input.required<CommercialSummary>();
  readonly view = output<'requests' | 'clients' | 'board' | 'advisories'>();
  readonly openRequest = output<QuoteRequest>();
  readonly stages = stages;
  readonly clients = computed(() => clientGroups(this.requests()).length);
  readonly months = computed(() => monthlyRequests(this.requests()));
  readonly whatsapp = computed(() => this.requests().filter((r) => r.source === 'WHATSAPP').length);
  readonly conversion = computed(() => {
    const { sharedRequests, acceptedRequests } = this.summary();
    return sharedRequests ? acceptedRequests / sharedRequests : 0;
  });
}
