import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const allowedRoles: string[] = route.data?.['roles'] ?? [];

  if (allowedRoles.length === 0) {
    return true;
  }

  const userRole = authService.getRole();

  const hasAccess = allowedRoles.some(
    r => userRole === r || userRole === `ROLE_${r}`
  );

  if (hasAccess) {
    return true;
  }

  return router.createUrlTree(['/dashboard']);
};



