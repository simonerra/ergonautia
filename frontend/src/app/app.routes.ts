import { Routes } from '@angular/router';
import { ApplicationsPage } from './applications/applications-page';
import { RegisterJobPostingPage } from './job-postings/register-job-posting-page';

export const routes: Routes = [
  { path: '', component: ApplicationsPage },
  { path: 'avisos/nuevo', component: RegisterJobPostingPage },
];
