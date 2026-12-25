import { Component, effect, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DeskApi, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-new-incident',
  imports: [FormsModule, RouterLink],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Incidents</p>
        <h1>Open an incident</h1>
      </div>
    </header>
    @if (store.people().length === 0) {
      <section class="card">
        <p>Register the person first.</p>
        <a routerLink="/people">Go to people</a>
      </section>
    } @else {
      <form class="card" (ngSubmit)="open()">
        <label>Person
          <select name="personId" [(ngModel)]="personId">
            @for (person of store.people(); track person.personId) {
              <option [ngValue]="person.personId">{{ person.fullName }}</option>
            }
          </select>
        </label>
        <label>Urgency
          <select name="urgency" [(ngModel)]="urgency">
            @for (option of store.options()?.urgency ?? []; track option.code) {
              <option [value]="option.code">{{ option.label }}</option>
            }
          </select>
        </label>
        <label>Summary <input name="summary" [(ngModel)]="summary" /></label>
        <button type="submit">Open incident</button>
      </form>
    }
  `
})
export class NewIncidentPage {
  private readonly api = inject(DeskApi);
  private readonly router = inject(Router);
  private readonly toasts = inject(Toasts);
  protected readonly store = inject(DeskSessionStore);
  protected personId: number | null = null;
  protected urgency = '';
  protected summary = '';

  constructor() {
    const session = this.store.session();
    if (session && this.store.people().length === 0) {
      this.api.listPeople(session).subscribe({
        next: (people) => this.store.replacePeople(people),
        error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
      });
    }
    effect(() => {
      const people = this.store.people();
      if (this.personId == null && people[0]) {
        this.personId = people[0].personId;
      }
      const options = this.store.options();
      if (options && !this.urgency) {
        this.urgency = options.urgency.find((item) => item.code === 'SAME_DAY')?.code ?? options.urgency[0]?.code ?? '';
      }
    });
  }

  protected open(): void {
    const session = this.store.session();
    if (!session || this.personId == null || !this.summary.trim()) {
      this.toasts.push('info', 'Choose a person and write a short summary.');
      return;
    }
    this.api.openIncident(session, {
      personId: this.personId,
      urgency: this.urgency,
      summary: this.summary.trim()
    }).subscribe({
      next: (incident) => {
        this.toasts.push('success', `This incident is ${incident.incidentStatusLabel.toLowerCase()}.`);
        void this.router.navigate(['/incidents', incident.incidentId]);
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
