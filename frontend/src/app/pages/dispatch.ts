import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { DeskApi, DeskSession, Transfer, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-dispatch',
  imports: [FormsModule, BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Dispatcher</p>
        <h1>Dispatch</h1>
      </div>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Destination</th>
            <th>Route</th>
            <th>Vehicle</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (transfer of queue(); track transfer.transferId) {
            <tr>
              <td>{{ transfer.destinationName }}</td>
              <td>{{ transfer.pickupAddress }} → {{ transfer.destinationAddress }}</td>
              <td>{{ transfer.vehicleTypeLabel }}</td>
              <td>
                <span class="badges">
                  <app-badge [code]="transfer.destinationConfirmationCode" [label]="transfer.destinationConfirmationLabel" />
                  <app-badge [code]="transfer.transferStatus" [label]="transfer.transferStatusLabel" />
                </span>
              </td>
              <td class="actions">
                @if (transfer.transferStatus === 'REQUESTED') {
                  <button type="button" class="small" (click)="openAccept(transfer)">Accept</button>
                }
                @if (transfer.transferStatus === 'ACCEPTED' && !transfer.destinationConfirmed) {
                  <button type="button" class="small" (click)="confirm(transfer)">Destination confirmed</button>
                }
                @if (transfer.transferStatus === 'ACCEPTED' && transfer.destinationConfirmed) {
                  <button type="button" class="small" (click)="pickUp(transfer)">Picked up</button>
                }
                @if (transfer.transferStatus === 'PICKED_UP') {
                  <button type="button" class="small" (click)="arrive(transfer)">Arrived</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">No transfers are waiting.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <dialog #editor>
      <form (ngSubmit)="accept()">
        <h2>Accept transfer</h2>
        <label>Unit <input name="unitCode" [(ngModel)]="unitCode" /></label>
        <div class="actions">
          <button type="submit">Accept</button>
          <button type="button" class="ghost" (click)="closeEditor()">Cancel</button>
        </div>
      </form>
    </dialog>
  `
})
export class DispatchPage {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly toasts = inject(Toasts);
  private readonly editor = viewChild<ElementRef<HTMLDialogElement>>('editor');
  protected readonly queue = signal<Transfer[]>([]);
  protected unitCode = '';
  private transferId: number | null = null;

  constructor() {
    this.load();
  }

  protected openAccept(transfer: Transfer): void {
    this.transferId = transfer.transferId;
    this.unitCode = '';
    this.editor()?.nativeElement.showModal();
  }

  protected closeEditor(): void {
    this.editor()?.nativeElement.close();
  }

  protected accept(): void {
    const session = this.store.session();
    if (!session || this.transferId == null || !this.unitCode.trim()) {
      this.toasts.push('info', 'Enter the unit.');
      return;
    }
    this.api.acceptTransfer(session, this.transferId, this.unitCode.trim()).subscribe({
      next: (transfer) => {
        this.toasts.push('success', `The transfer is ${transfer.transferStatusLabel.toLowerCase()}.`);
        this.closeEditor();
        this.load();
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }

  protected confirm(transfer: Transfer): void {
    this.step(transfer, (session, transferId) => this.api.confirmDestination(session, transferId));
  }

  protected pickUp(transfer: Transfer): void {
    this.step(transfer, (session, transferId) => this.api.pickUp(session, transferId));
  }

  protected arrive(transfer: Transfer): void {
    this.step(transfer, (session, transferId) => this.api.arrive(session, transferId));
  }

  private step(transfer: Transfer, action: (session: DeskSession, transferId: number) => ReturnType<DeskApi['pickUp']>): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    action(session, transfer.transferId).subscribe({
      next: (updated) => {
        this.toasts.push('success', `The transfer is ${updated.transferStatusLabel.toLowerCase()}.`);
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
    this.api.dispatchQueue(session).subscribe({
      next: (queue) => this.queue.set(queue),
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
