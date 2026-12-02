import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';

@Component({
  selector: 'app-request',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './request.component.html',
  styles: `
    .form-submit p { flex: 1; margin: 0; color: var(--ink); font-size: .875rem; line-height: 1.5; }
  `,
})
export class RequestComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly requiredText = [Validators.required, Validators.pattern(/\S/)];
  readonly form = inject(FormBuilder).nonNullable.group({
    fullName: ['', [...this.requiredText, Validators.maxLength(120)]],
    company: ['', [...this.requiredText, Validators.maxLength(160)]],
    businessType: ['', Validators.required],
    city: ['', [...this.requiredText, Validators.maxLength(100)]],
    locations: [1, [Validators.required, Validators.min(1), Validators.max(1000), Validators.pattern(/^\d+$/)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(180)]],
    phone: ['', [...this.requiredText, Validators.maxLength(40)]],
    meeting: ['Por definir'],
    need: ['', [...this.requiredText, Validators.maxLength(5000)]],
  });

  readonly whatsappNumber = signal('');
  readonly contactUnavailable = signal(false);
  readonly showLongMessage = signal(false);
  readonly saving = signal(false);
  readonly saved = signal(false);
  readonly saveError = signal('');
  readonly keyConflict = signal(false);
  private submissionKey: string | undefined = history.state?.jazaSubmissionKey;
  attempted = false;

  ngOnInit() {
    this.loadContact();
  }

  loadContact() {
    this.contactUnavailable.set(false);
    this.api.publicContact().subscribe({
      next: contact => this.whatsappNumber.set(contact.whatsappNumber),
      error: () => this.contactUnavailable.set(true),
    });
  }

  get message(): string {
    const data = this.form.getRawValue();
    return [
      'Hola, equipo JAZA. Quisiera solicitar una cotización.',
      '',
      `Nombre: ${data.fullName.trim()}`,
      `Negocio: ${data.company.trim()}`,
      `Tipo de negocio: ${data.businessType}`,
      `Ciudad: ${data.city.trim()}`,
      `Número de sedes: ${data.locations}`,
      `Correo: ${data.email.trim()}`,
      `Teléfono de contacto: ${data.phone.trim()}`,
      `Primera reunión gratuita: ${data.meeting}`,
      '',
      'Lo que necesito:',
      data.need.trim(),
    ].join('\n');
  }

  submitRequest() {
    if (this.saving() || this.saved()) return;
    this.attempted = true;
    if (this.form.invalid) return;
    if (!this.submissionKey) {
      this.submissionKey = crypto.randomUUID();
      history.replaceState({...history.state, jazaSubmissionKey: this.submissionKey}, '');
    }
    this.saving.set(true);
    this.saveError.set('');
    const data = this.form.getRawValue();
    this.form.disable();
    this.api.submitRequest(data, this.submissionKey).subscribe({
      next: () => {
        this.saved.set(true);
        this.saving.set(false);
        if (this.whatsappNumber()) this.openWhatsApp();
      },
      error: error => {
        this.saving.set(false);
        this.form.enable();
        this.keyConflict.set(error.status === 409);
        this.saveError.set(error.status === 409
          ? 'La solicitud anterior ya está registrada. Puedes enviar estos datos como una nueva consulta.'
          : 'No pudimos confirmar el registro. Tus datos siguen aquí. Vuelve a intentarlo.');
      },
    });
  }

  submitAsNew() {
    this.submissionKey = undefined;
    this.keyConflict.set(false);
    this.submitRequest();
  }

  openWhatsApp() {
    if (!this.saved() || !this.whatsappNumber()) return;
    const url = `https://wa.me/${this.whatsappNumber()}?text=${encodeURIComponent(this.message)}`;
    // Para mensajes extensos, evita que un intermediario rechace o trunque la URL.
    if (url.length > 8000) {
      this.showLongMessage.set(true);
      return;
    }
    window.location.assign(url);
  }
}
