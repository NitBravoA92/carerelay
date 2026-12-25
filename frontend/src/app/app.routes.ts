import { Routes } from '@angular/router';
import { allowRoles, homeGuard } from './guards';
import { BoardPage } from './pages/board';
import { DashboardPage } from './pages/dashboard';
import { DispatchPage } from './pages/dispatch';
import { IncidentLayout } from './pages/incident-layout';
import { IncidentOverview } from './pages/incident-overview';
import { NewIncidentPage } from './pages/new-incident';
import { PeoplePage } from './pages/people';
import { RoundsPage } from './pages/rounds';
import { SignInPage } from './pages/sign-in';
import { TransferPlanPage } from './pages/transfer-plan';
import { VisitPlanPage } from './pages/visit-plan';

export const routes: Routes = [
  { path: 'sign-in', component: SignInPage },
  { path: '', pathMatch: 'full', canActivate: [homeGuard], component: SignInPage },
  { path: 'dashboard', component: DashboardPage, canActivate: [allowRoles('COORDINATOR')] },
  { path: 'board', component: BoardPage, canActivate: [allowRoles('COORDINATOR')] },
  { path: 'people', component: PeoplePage, canActivate: [allowRoles('COORDINATOR')] },
  { path: 'incidents/new', component: NewIncidentPage, canActivate: [allowRoles('COORDINATOR')] },
  {
    path: 'incidents/:incidentId',
    component: IncidentLayout,
    canActivate: [allowRoles('COORDINATOR')],
    children: [
      { path: '', component: IncidentOverview },
      { path: 'visit', component: VisitPlanPage },
      { path: 'transfer', component: TransferPlanPage }
    ]
  },
  { path: 'rounds', component: RoundsPage, canActivate: [allowRoles('CAREGIVER')] },
  { path: 'dispatch', component: DispatchPage, canActivate: [allowRoles('DISPATCHER')] }
];
