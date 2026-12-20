import { Component, effect, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { BadgeChip } from '../badge-chip';
import { OpenIncident } from '../open-incident';

@Component({
  selector: 'app-incident-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, BadgeChip],
  template: `
    @if (incident(); as current) {
      <header class="page-head">
        <div>
          <p class="eyebrow">Incident {{ current.incidentId }}</p>
          <h1>{{ current.summary }}</h1>
        </div>
        <app-badge [code]="current.incidentStatus" [label]="current.incidentStatusLabel" />
      </header>
      <nav class="subnav">
        <a [routerLink]="['/incidents', current.incidentId]" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Overview</a>
        <a [routerLink]="['/incidents', current.incidentId, 'visit']" routerLinkActive="active">Visit</a>
        <a [routerLink]="['/incidents', current.incidentId, 'transfer']" routerLinkActive="active">Transfer</a>
      </nav>
      <router-outlet />
    } @else {
      <p class="empty">Loading the incident.</p>
    }
  `
})
export class IncidentLayout {
  private readonly route = inject(ActivatedRoute);
  private readonly openIncident = inject(OpenIncident);
  private readonly incidentId = toSignal(
    this.route.paramMap.pipe(map((params) => Number(params.get('incidentId')))),
    { initialValue: 0 }
  );
  protected readonly incident = this.openIncident.incident;

  constructor() {
    effect(() => {
      const id = this.incidentId();
      if (id) {
        this.openIncident.load(id);
      }
    });
  }
}
