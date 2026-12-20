import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BadgeChip } from '../badge-chip';
import { DeskApi, Incident, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-board',
  imports: [BadgeChip, RouterLink],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Open work</p>
        <h1>Board</h1>
      </div>
      <a class="chip" routerLink="/incidents/new">New incident</a>
    </header>
    <div class="badges" style="margin-bottom: 16px">
      @for (status of store.options()?.incidentStatuses ?? []; track status.code) {
        <button type="button" class="chip" [class.on]="selected().includes(status.code)" (click)="toggle(status.code)">
          {{ status.label }}
        </button>
      }
    </div>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Person</th>
            <th>Summary</th>
            <th>Urgency</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          @for (incident of incidents(); track incident.incidentId) {
            <tr class="clickable" (click)="open(incident)">
              <td>{{ personName(incident.personId) }}</td>
              <td>{{ incident.summary }}</td>
              <td><app-badge [code]="incident.urgency" [label]="incident.urgencyLabel" /></td>
              <td><app-badge [code]="incident.incidentStatus" [label]="incident.incidentStatusLabel" /></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">No incidents match this filter.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class BoardPage {
  private readonly api = inject(DeskApi);
  private readonly router = inject(Router);
  private readonly toasts = inject(Toasts);
  protected readonly store = inject(DeskSessionStore);
  protected readonly incidents = signal<Incident[]>([]);
  protected readonly selected = signal<string[]>(['OPEN', 'IN_PROGRESS']);

  constructor() {
    this.refresh();
  }

  protected toggle(code: string): void {
    this.selected.update((current) => current.includes(code)
      ? current.filter((item) => item !== code)
      : [...current, code]);
    this.refresh();
  }

  protected refresh(): void {
    const session = this.store.session();
    const codes = this.selected();
    if (!session || codes.length === 0) {
      this.incidents.set([]);
      return;
    }
    forkJoin({
      groups: forkJoin(codes.map((code) => this.api.listIncidents(session, code))),
      people: this.api.listPeople(session)
    }).subscribe({
      next: ({ groups, people }) => {
        this.store.replacePeople(people);
        this.incidents.set(groups.flat());
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected open(incident: Incident): void {
    void this.router.navigate(['/incidents', incident.incidentId]);
  }

  protected personName(personId: number): string {
    return this.store.people().find((person) => person.personId === personId)?.fullName ?? `Person ${personId}`;
  }
}
