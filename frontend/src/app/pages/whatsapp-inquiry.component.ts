import { Component, inject, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { QuoteRequest } from '../core/models';

@Component({
  selector: 'app-whatsapp-inquiry',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <form class="proposal-form" [formGroup]="form" (ngSubmit)="save()" aria-labelledby="inquiry-title">
      <div class="form-heading">
        <h2 id="inquiry-title">Registrar consulta de WhatsApp</h2>
        <p>Guarda los datos que te compartió el cliente para preparar su propuesta.</p>
      </div>
      <div class="field-row">
        <label>Nombre del contacto<input formControlName="fullName" maxlength="120" required></label>
        <label>Restaurante o empresa<input formControlName="company" maxlength="160" required></label>
      </div>
      <label>Teléfono de WhatsApp<input type="tel" formControlName="phone" maxlength="40" required
        aria-describedby="phone-hint"></label>
      <small id="phone-hint">Escribe entre 7 y 15 dígitos. Puedes incluir el indicativo del país.</small>
      <label>¿Qué necesita el cliente?<textarea formControlName="need" maxlength="5000" rows="3" required></textarea></label>
      @if (error) { <p class="form-error" role="alert">{{ error }}</p> }
      <div class="actions">
        <button type="submit" class="button button-dark" [disabled]="saving">{{ saving ? 'Guardando…' : 'Guardar consulta' }}</button>
        <button type="button" class="text-button" (click)="cancelled.emit()" [disabled]="saving">Cancelar</button>
      </div>
    </form>`,
  styles: [`
    :host { display: block; margin-block: 1rem; }
    .proposal-form { max-width: 46rem; margin: 0; }
    .actions { display: flex; flex-wrap: wrap; align-items: center; gap: 1rem; }
    small { color: var(--muted); }
  `]
})
export class WhatsAppInquiryComponent {
  readonly registered = output<QuoteRequest>();
  readonly cancelled = output<void>();
  private readonly api = inject(ApiService);
  private readonly text = [Validators.required, Validators.pattern(/\S/)];
  readonly form = inject(FormBuilder).nonNullable.group({
    fullName: ['', this.text], company: ['', this.text],
    phone: ['', [Validators.required, Validators.pattern(/^[+]?(?:[ ()-]*[0-9]){7,15}[ ()-]*$/)]],
    need: ['', this.text]
  });
  private readonly key = crypto.randomUUID();
  saving = false;
  error = '';

  save() {
    if (this.saving) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error = 'Completa los cuatro campos y revisa el teléfono.';
      return;
    }
    this.error = '';
    this.saving = true;
    const data = this.form.getRawValue();
    this.form.disable();
    this.api.registerWhatsApp(data, this.key).subscribe({
      next: request => this.registered.emit(request),
      error: response => {
        this.form.enable();
        this.saving = false;
        this.error = response.error?.message || 'No se pudo confirmar el registro. Vuelve a intentar.';
      }
    });
  }
}
