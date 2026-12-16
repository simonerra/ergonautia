import { Routes } from '@angular/router';
import { ApplicationsPage } from './applications/applications-page/applications-page';
import { ApplicationDetailPage } from './applications/application-detail-page/application-detail-page';
import { CloseApplicationPage } from './applications/close-application-page/close-application-page';
import { RegisterSubmissionPage } from './applications/register-submission-page/register-submission-page';
import { SalaryExpectationPage } from './applications/salary-expectation-page/salary-expectation-page';
import { RegisterJobPostingPage } from './job-postings/register-job-posting-page/register-job-posting-page';

export const routes: Routes = [
  { path: '', component: ApplicationsPage },
  { path: 'avisos/nuevo', component: RegisterJobPostingPage },
  { path: 'postulaciones/:id', component: ApplicationDetailPage },
  { path: 'postulaciones/:id/expectativa-sueldo', component: SalaryExpectationPage },
  { path: 'postulaciones/:id/envio', component: RegisterSubmissionPage },
  { path: 'postulaciones/:id/cierre', component: CloseApplicationPage },
];
