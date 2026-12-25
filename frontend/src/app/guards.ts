import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { DeskSession } from './desk-api';
import { DeskSessionStore } from './desk-session';

export const homeGuard: CanActivateFn = () => {
  const session = inject(DeskSessionStore).session();
  const router = inject(Router);
  if (!session) {
    return router.createUrlTree(['/sign-in']);
  }
  if (session.role === 'CAREGIVER') {
    return router.createUrlTree(['/rounds']);
  }
  if (session.role === 'DISPATCHER') {
    return router.createUrlTree(['/dispatch']);
  }
  return router.createUrlTree(['/dashboard']);
};

export function allowRoles(...roles: DeskSession['role'][]): CanActivateFn {
  return () => {
    const session = inject(DeskSessionStore).session();
    const router = inject(Router);
    if (!session) {
      return router.createUrlTree(['/sign-in']);
    }
    if (!roles.includes(session.role)) {
      return router.createUrlTree(['/']);
    }
    return true;
  };
}
