import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
@Component({selector:'app-login',standalone:true,imports:[CommonModule,ReactiveFormsModule,RouterLink],template:`
<div class="login-page"><a class="brand" routerLink="/"><span class="brand-mark">J</span><span>JAZA<small>CONSULTORÍA GASTRONÓMICA</small></span></a><main class="login-card"><div class="eyebrow"><span class="eyebrow-dot"></span> ESPACIO DEL EQUIPO</div><h1>Hola de<br><em>nuevo.</em></h1><p>Ingresa para gestionar las solicitudes y propuestas de JAZA.</p><form [formGroup]="form" (ngSubmit)="submit()"><label>Usuario<input formControlName="username" autocomplete="username" placeholder="Tu usuario"></label><label>Contraseña<input type="password" formControlName="password" autocomplete="current-password" placeholder="Tu contraseña"></label><div class="form-error" *ngIf="error">{{error}}</div><button class="button button-dark button-full" [disabled]="form.invalid||loading">{{loading?'Ingresando…':'Ingresar al panel'}} <span>↗</span></button></form><a routerLink="/" class="back-link">← Volver al sitio público</a><div class="demo-login">ACCESO LOCAL <b>Credenciales definidas en .env</b></div></main></div>`})
export class LoginComponent {
 private fb=inject(FormBuilder);private api=inject(ApiService);private router=inject(Router);
 form=this.fb.nonNullable.group({username:['',[Validators.required]],password:['',[Validators.required]]});loading=false;error='';
 submit(){if(this.form.invalid)return;this.loading=true;this.api.login(this.form.controls.username.value,this.form.controls.password.value).subscribe({next:r=>{localStorage.setItem('jaza_token',r.token);this.router.navigateByUrl('/panel');},error:e=>{this.loading=false;this.error=e.error?.message||'No fue posible iniciar sesión.';}});}
}
