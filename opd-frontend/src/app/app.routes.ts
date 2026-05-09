import { Routes } from '@angular/router';

import { PatientsComponent } from './components/patient/patients.component';
import { AppointmentsComponent } from './components/appointment/appointments.component';
import { ConsultationsComponent } from './components/consultation/consultations.component';

export const routes: Routes = [
  { path: '', redirectTo: 'patients', pathMatch: 'full' },
  { path: 'patients', component: PatientsComponent },
  { path: 'appointments', component: AppointmentsComponent },
  { path: 'consultations', component: ConsultationsComponent }
];

