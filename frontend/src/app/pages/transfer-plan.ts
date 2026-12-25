import { Component, ElementRef, effect, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { DeskApi, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { OpenIncident } from '../open-incident';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-transfer-plan',
  imports: [FormsModule, BadgeChip],
  template: `
    @if (openIncident.incident(); as incident) {
      <header class="page-head">
        <div>
          <h2>Transfers</h2>
        </div>
        <button type="button" (click)="openRequest()">Request transfer</button>
      </header>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Destination</th>
              <th>Route</th>
              <th>Vehicle</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            @for (transfer of incident.transfers; track transfer.transferId) {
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
              </tr>
            } @empty {
              <tr><td colspan="4" class="empty">No transfer yet.</td></tr>
            }
          </tbody>
        </table>
      </div>
      <dialog #editor>
        <form (ngSubmit)="request(incident.incidentId)">
          <h2>Request a transfer</h2>
          <label>Pickup <input name="pickupAddress" [(ngModel)]="pickupAddress" /></label>
          <label>Destination <input name="destinationName" [(ngModel)]="destinationName" /></label>
          <label>Destination address <input name="destinationAddress" [(ngModel)]="destinationAddress" /></label>
          <label>Vehicle
            <select name="vehicleType" [(ngModel)]="vehicleType">
              @for (option of store.options()?.vehicleTypes ?? []; track option.code) {
                <option [value]="option.code">{{ option.label }}</option>
              }
            </select>
          </label>
          <div class="actions">
            <button type="submit">Save</button>
            <button type="button" class="ghost" (click)="closeEditor()">Cancel</button>
          </div>
        </form>
      </dialog>
    }
  `
})
export class TransferPlanPage {
  private readonly api = inject(DeskApi);
  private readonly toasts = inject(Toasts);
  private readonly editor = viewChild<ElementRef<HTMLDialogElement>>('editor');
  protected readonly store = inject(DeskSessionStore);
  protected readonly openIncident = inject(OpenIncident);
  protected pickupAddress = '';
  protected destinationName = '';
  protected destinationAddress = '';
  protected vehicleType = '';

  constructor() {
    effect(() => {
      const options = this.store.options();
      if (options && !this.vehicleType) {
        this.vehicleType = options.vehicleTypes[0]?.code ?? '';
      }
      const incident = this.openIncident.incident();
      if (incident && !this.pickupAddress) {
        const person = this.store.people().find((item) => item.personId === incident.personId);
        if (person) {
          this.pickupAddress = person.streetAddress;
        }
      }
    });
  }

  protected openRequest(): void {
    this.editor()?.nativeElement.showModal();
  }

  protected closeEditor(): void {
    this.editor()?.nativeElement.close();
  }

  protected request(incidentId: number): void {
    const session = this.store.session();
    if (!session || !this.destinationName.trim() || !this.destinationAddress.trim() || !this.pickupAddress.trim()) {
      this.toasts.push('info', 'Pickup, destination, and address are required.');
      return;
    }
    this.api.requestTransfer(session, incidentId, {
      pickupAddress: this.pickupAddress.trim(),
      destinationName: this.destinationName.trim(),
      destinationAddress: this.destinationAddress.trim(),
      vehicleType: this.vehicleType
    }).subscribe({
      next: (transfer) => {
        this.toasts.push('success', `The transfer is ${transfer.transferStatusLabel.toLowerCase()}.`);
        this.closeEditor();
        this.destinationName = '';
        this.destinationAddress = '';
        this.openIncident.load(incidentId);
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
