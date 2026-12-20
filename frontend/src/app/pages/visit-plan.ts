import { Component, ElementRef, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { DeskApi, Visit, formatWhen, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { OpenIncident } from '../open-incident';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-visit-plan',
  imports: [FormsModule, BadgeChip],
  template: `
    @if (openIncident.incident(); as incident) {
      <header class="page-head">
        <div>
          <h2>Visits</h2>
        </div>
        <button type="button" (click)="openSchedule()">Schedule visit</button>
      </header>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Window</th>
              <th>Caregiver</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (visit of incident.visits; track visit.visitId) {
              <tr>
                <td>{{ formatWhen(visit.windowStart) }} – {{ formatWhen(visit.windowEnd) }}</td>
                <td>{{ visit.caregiverUsername || 'Unassigned' }}</td>
                <td><app-badge [code]="visit.visitStatus" [label]="visit.visitStatusLabel" /></td>
                <td>
                  @if (visit.visitStatus === 'REQUESTED') {
                    <button type="button" class="ghost small" (click)="openAssign(visit)">Assign</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="empty">No visit yet.</td></tr>
            }
          </tbody>
        </table>
      </div>
      <dialog #scheduleDialog>
        <form (ngSubmit)="schedule(incident.incidentId)">
          <h2>Schedule visit</h2>
          <label>From <input type="datetime-local" name="windowStart" [(ngModel)]="windowStart" /></label>
          <label>Until <input type="datetime-local" name="windowEnd" [(ngModel)]="windowEnd" /></label>
          <div class="actions">
            <button type="submit">Save</button>
            <button type="button" class="ghost" (click)="close(scheduleDialog)">Cancel</button>
          </div>
        </form>
      </dialog>
      <dialog #assignDialog>
        <form (ngSubmit)="assign(incident.incidentId)">
          <h2>Assign caregiver</h2>
          <label>Caregiver <input name="caregiverUsername" [(ngModel)]="caregiverUsername" /></label>
          <div class="actions">
            <button type="submit">Assign</button>
            <button type="button" class="ghost" (click)="close(assignDialog)">Cancel</button>
          </div>
        </form>
      </dialog>
    }
  `
})
export class VisitPlanPage {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly toasts = inject(Toasts);
  private readonly scheduleDialog = viewChild<ElementRef<HTMLDialogElement>>('scheduleDialog');
  private readonly assignDialog = viewChild<ElementRef<HTMLDialogElement>>('assignDialog');
  protected readonly openIncident = inject(OpenIncident);
  protected readonly formatWhen = formatWhen;
  protected windowStart = '';
  protected windowEnd = '';
  protected visitId: number | null = null;
  protected caregiverUsername = 'caregiver';

  protected openSchedule(): void {
    this.scheduleDialog()?.nativeElement.showModal();
  }

  protected openAssign(visit: Visit): void {
    this.visitId = visit.visitId;
    this.assignDialog()?.nativeElement.showModal();
  }

  protected close(dialog: HTMLDialogElement): void {
    dialog.close();
  }

  protected schedule(incidentId: number): void {
    const session = this.store.session();
    if (!session || !this.windowStart || !this.windowEnd) {
      this.toasts.push('info', 'Choose a start and an end for the visit.');
      return;
    }
    this.api.scheduleVisit(session, incidentId, this.withSeconds(this.windowStart), this.withSeconds(this.windowEnd)).subscribe({
      next: (visit) => {
        this.toasts.push('success', `The visit is ${visit.visitStatusLabel.toLowerCase()}.`);
        this.scheduleDialog()?.nativeElement.close();
        this.openIncident.load(incidentId);
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected assign(incidentId: number): void {
    const session = this.store.session();
    if (!session || this.visitId == null || !this.caregiverUsername.trim()) {
      this.toasts.push('info', 'Choose a caregiver.');
      return;
    }
    this.api.assignCaregiver(session, this.visitId, this.caregiverUsername.trim()).subscribe({
      next: (visit) => {
        this.toasts.push('success', `The visit is ${visit.visitStatusLabel.toLowerCase()}.`);
        this.assignDialog()?.nativeElement.close();
        this.openIncident.load(incidentId);
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  private withSeconds(value: string): string {
    return value.length === 16 ? `${value}:00` : value;
  }
}
