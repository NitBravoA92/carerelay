import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { BadgeChip } from '../badge-chip';
import { DeskApi, formatWhen, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { OpenIncident } from '../open-incident';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-incident-overview',
  imports: [BadgeChip, RouterLink],
  template: `
    @if (openIncident.incident(); as incident) {
      <section class="stack">
        <article class="card">
          <div class="row">
            <h2>{{ personName(incident.personId) }}</h2>
            <app-badge [code]="incident.urgency" [label]="incident.urgencyLabel" />
          </div>
          <p class="muted">Opened by {{ incident.openedByUsername }}</p>
          <div class="actions">
            <a class="chip" [routerLink]="['/incidents', incident.incidentId, 'visit']">Plan a visit</a>
            <a class="chip" [routerLink]="['/incidents', incident.incidentId, 'transfer']">Request a transfer</a>
            <button type="button" (click)="close()">Close incident</button>
            @if (incident.incidentStatus !== 'CLOSED' && incident.incidentStatus !== 'CANCELLED') {
              <button type="button" class="ghost" (click)="cancel()">Cancel incident</button>
            }
          </div>
        </article>
        <article class="card">
          <h2>Visits</h2>
          <table>
            <thead><tr><th>Window</th><th>Caregiver</th><th>Status</th></tr></thead>
            <tbody>
              @for (visit of incident.visits; track visit.visitId) {
                <tr>
                  <td>{{ formatWhen(visit.windowStart) }} – {{ formatWhen(visit.windowEnd) }}</td>
                  <td>{{ visit.caregiverUsername || 'Unassigned' }}</td>
                  <td><app-badge [code]="visit.visitStatus" [label]="visit.visitStatusLabel" /></td>
                </tr>
              } @empty {
                <tr><td colspan="3" class="empty">No visit yet.</td></tr>
              }
            </tbody>
          </table>
        </article>
        <article class="card">
          <h2>Transfers</h2>
          <table>
            <thead><tr><th>Destination</th><th>Vehicle</th><th>Confirmation</th><th>Status</th></tr></thead>
            <tbody>
              @for (transfer of incident.transfers; track transfer.transferId) {
                <tr>
                  <td>{{ transfer.destinationName }}</td>
                  <td>{{ transfer.vehicleTypeLabel }}</td>
                  <td><app-badge [code]="transfer.destinationConfirmationCode" [label]="transfer.destinationConfirmationLabel" /></td>
                  <td><app-badge [code]="transfer.transferStatus" [label]="transfer.transferStatusLabel" /></td>
                </tr>
              } @empty {
                <tr><td colspan="4" class="empty">No transfer yet.</td></tr>
              }
            </tbody>
          </table>
        </article>
      </section>
    }
  `
})
export class IncidentOverview {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly router = inject(Router);
  private readonly toasts = inject(Toasts);
  protected readonly openIncident = inject(OpenIncident);
  protected readonly formatWhen = formatWhen;

  protected personName(personId: number): string {
    return this.store.people().find((person) => person.personId === personId)?.fullName ?? `Person ${personId}`;
  }

  protected close(): void {
    const session = this.store.session();
    const incident = this.openIncident.incident();
    if (!session || !incident) {
      return;
    }
    this.api.closeIncident(session, incident.incidentId).subscribe({
      next: (closed) => {
        this.toasts.push('success', `This incident is now ${closed.incidentStatusLabel.toLowerCase()}.`);
        void this.router.navigateByUrl('/board');
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected cancel(): void {
    const session = this.store.session();
    const incident = this.openIncident.incident();
    if (!session || !incident) {
      return;
    }
    this.api.cancelIncident(session, incident.incidentId).subscribe({
      next: (cancelled) => {
        this.toasts.push('success', `This incident is now ${cancelled.incidentStatusLabel.toLowerCase()}.`);
        void this.router.navigateByUrl('/board');
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
