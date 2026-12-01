import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home.component';
import { RequestComponent } from './pages/request.component';
import { LoginComponent } from './pages/login.component';
import { DashboardComponent } from './pages/dashboard.component';
import { ProposalComponent } from './pages/proposal.component';
export const routes: Routes = [
  {path:'',component:HomeComponent}, {path:'solicitar',component:RequestComponent},
  {path:'p/:token',component:ProposalComponent}, {path:'equipo',component:LoginComponent},
  {path:'panel',component:DashboardComponent}, {path:'**',redirectTo:''},
];
