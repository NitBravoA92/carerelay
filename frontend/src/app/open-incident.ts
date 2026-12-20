import { Injectable, inject, signal } from '@angular/core';
import { DeskApi, Incident, readDeskFailure } from './desk-api';
import { DeskSessionStore } from './desk-session';
import { Toasts } from './toasts';

@Injectable({ providedIn: 'root' })
export class OpenIncident {
  readonly incident = signal<Incident | null>(null);
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly toasts = inject(Toasts);

  load(incidentId: number): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    if (this.incident()?.incidentId !== incidentId) {
      this.incident.set(null);
    }
    this.api.getIncident(session, incidentId).subscribe({
      next: (incident) => this.incident.set(incident),
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
