import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { authGuard } from './core/guards/auth-guard';
import { roleGuard } from './core/guards/role.guard';
import { LoginComponent } from './modules/auth/login/login.component';
import { RegisterComponent } from './modules/auth/register/register.component';
import { DashboardComponent } from './modules/dashboard/dashboard.component';
import { IncidentListComponent } from './modules/incidents/incident-list/incident-list.component';
import { IncidentFormComponent } from './modules/incidents/incident-form/incident-form.component';
import { IncidentDetailComponent } from './modules/incidents/incident-detail/incident-detail.component';
import { TriageComponent } from './modules/incidents/triage/triage.component';
import { InvestigationComponent } from './modules/incidents/investigation/investigation.component';
import { MyInvestigationsComponent } from './modules/incidents/my-investigations/my-investigations.component';
import { assignedInvestigatorGuard } from './core/guards/assigned-investigator.guard';
import { ObservationFormComponent } from './modules/observations/observation-form/observation-form.component';
import { CorrectiveActionsComponent } from './modules/corrective-actions/corrective-actions.component';
import { ManagerApprovalComponent } from './modules/manager-approval/manager-approval.component';
import { AnalyticsComponent } from './modules/analytics/analytics.component';
import { ExportReportsComponent } from './modules/export-reports/export-reports.component';
import { AuditLogsComponent } from './modules/admin/audit-logs/audit-logs.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },

      // Employee
      { path: 'report-incident', component: IncidentFormComponent },
      { path: 'report-observation', component: ObservationFormComponent },
      { path: 'my-investigations', component: MyInvestigationsComponent },

      // Safety Officer / Admin
      {
        path: 'incidents',
        component: IncidentListComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] }
      },
      {
        path: 'incidents/:id',
        component: IncidentDetailComponent
      },
      {
        path: 'incidents/:id/triage',
        component: TriageComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] }
      },
      {
        path: 'incidents/:id/investigate',
        component: InvestigationComponent,
        canActivate: [authGuard, assignedInvestigatorGuard]
      },
      {
        path: 'investigation/:id',
        component: InvestigationComponent,
        canActivate: [authGuard, assignedInvestigatorGuard]
      },

      // Investigations (alias to incidents list for sidebar nav)
      {
        path: 'investigations',
        component: IncidentListComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] }
      },

      // Corrective Actions
      { path: 'corrective-actions', component: CorrectiveActionsComponent },

      // Manager
      {
        path: 'manager-approval',
        component: ManagerApprovalComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_MANAGER'] }
      },

      // Admin
      {
        path: 'analytics',
        component: AnalyticsComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'audit-logs',
        component: AuditLogsComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_SAFETY_OFFICER'] }
      },
      {
        path: 'export-reports',
        component: ExportReportsComponent,
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN'] }
      }
    ]
  },
  { path: '**', redirectTo: '/dashboard' }
];



