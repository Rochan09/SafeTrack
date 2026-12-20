import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { IncidentService } from '../services/incident.service';

export const assignedInvestigatorGuard: CanActivateFn = (route) => {
  const authService = inject(AuthService);
  const incidentService = inject(IncidentService);
  const router = inject(Router);

  const user = authService.getUser();
  const incidentId = Number(route.paramMap.get('id'));

  if (!user || !incidentId) {
    return router.createUrlTree(['/dashboard']);
  }

  return incidentService.getById(incidentId).pipe(
    map(incident => incident.assignedToId === user.id ? true : router.createUrlTree(['/dashboard'])),
    catchError(() => of(router.createUrlTree(['/dashboard'])))
  );
};