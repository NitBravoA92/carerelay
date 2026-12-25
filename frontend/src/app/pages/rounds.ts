import { Component, inject, signal } from '@angular/core';
import { BadgeChip } from '../badge-chip';
import { DeskApi, Visit, formatWhen, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-rounds',
  imports: [BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Caregiver</p>
        <h1>My round</h1>
      </div>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Window</th>
            <th>Incident</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (visit of visits(); track visit.visitId) {
            <tr>
              <td>{{ formatWhen(visit.windowStart) }} – {{ formatWhen(visit.windowEnd) }}</td>
              <td>{{ visit.incidentId }}</td>
              <td><app-badge [code]="visit.visitStatus" [label]="visit.visitStatusLabel" /></td>
              <td>
                @if (visit.visitStatus === 'ASSIGNED') {
                  <button type="button" class="small" (click)="depart(visit)">On the way</button>
                }
                @if (visit.visitStatus === 'EN_ROUTE') {
                  <button type="button" class="small" (click)="complete(visit)">Visit completed</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">No visits are assigned to you.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class RoundsPage {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly toasts = inject(Toasts);
  protected readonly visits = signal<Visit[]>([]);
  protected readonly formatWhen = formatWhen;

  constructor() {
    this.load();
  }

  protected depart(visit: Visit): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.depart(session, visit.visitId).subscribe({
      next: (updated) => {
        this.toasts.push('success', `The visit is ${updated.visitStatusLabel.toLowerCase()}.`);
        this.load();
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected complete(visit: Visit): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.completeVisit(session, visit.visitId).subscribe({
      next: (updated) => {
        this.toasts.push('success', `The visit is ${updated.visitStatusLabel.toLowerCase()}.`);
        this.load();
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  private load(): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.myVisits(session).subscribe({
      next: (visits) => this.visits.set(visits),
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
