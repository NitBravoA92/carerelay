import { Component, inject, signal } from '@angular/core';
import { DeskApi, DeskSummary, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-dashboard',
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Desk</p>
        <h1>Dashboard</h1>
      </div>
    </header>
    @if (summary(); as current) {
      <section class="metrics">
        <article class="card metric">
          <p class="eyebrow">People</p>
          <strong>{{ current.people }}</strong>
        </article>
        <article class="card metric">
          <p class="eyebrow">Open</p>
          <strong>{{ count(current, 'OPEN') }}</strong>
        </article>
        <article class="card metric">
          <p class="eyebrow">In progress</p>
          <strong>{{ count(current, 'IN_PROGRESS') }}</strong>
        </article>
      </section>
      <div class="split">
        <article class="card">
          <h2>Incidents</h2>
          @for (bucket of current.incidentsByStatus; track bucket.code) {
            <div class="bar-row">
              <span>{{ bucket.label }}</span>
              <div class="bar-track"><div class="bar" [style.width.%]="share(bucket.count, current.incidentsByStatus)"></div></div>
              <span>{{ bucket.count }}</span>
            </div>
          }
        </article>
        <article class="card">
          <h2>Urgency</h2>
          @for (bucket of current.incidentsByUrgency; track bucket.code) {
            <div class="bar-row">
              <span>{{ bucket.label }}</span>
              <div class="bar-track"><div class="bar" [style.width.%]="share(bucket.count, current.incidentsByUrgency)"></div></div>
              <span>{{ bucket.count }}</span>
            </div>
          }
        </article>
      </div>
    }
  `
})
export class DashboardPage {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly toasts = inject(Toasts);
  protected readonly summary = signal<DeskSummary | null>(null);

  constructor() {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.dashboard(session).subscribe({
      next: (summary) => this.summary.set(summary),
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected count(summary: DeskSummary, code: string): number {
    return summary.incidentsByStatus.find((bucket) => bucket.code === code)?.count ?? 0;
  }

  protected share(count: number, buckets: { count: number }[]): number {
    const largest = Math.max(...buckets.map((bucket) => bucket.count), 1);
    return count === 0 ? 0 : Math.max(6, (count / largest) * 100);
  }
}
