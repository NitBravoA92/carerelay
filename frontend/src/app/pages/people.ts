import { Component, ElementRef, effect, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { DeskApi, Person, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-people',
  imports: [FormsModule, BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">People</p>
        <h1>People</h1>
      </div>
      <button type="button" (click)="openCreate()">Add person</button>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Phone</th>
            <th>Address</th>
            <th>Mobility</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (person of store.people(); track person.personId) {
            <tr>
              <td>{{ person.fullName }}</td>
              <td>{{ person.phoneNumber }}</td>
              <td>{{ person.streetAddress }}</td>
              <td><app-badge [code]="person.mobility" [label]="person.mobilityLabel" /></td>
              <td><button type="button" class="ghost small" (click)="openEdit(person)">Edit</button></td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">No people on the desk yet.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <dialog #editor>
      <form (ngSubmit)="save()">
        <h2>{{ editingId == null ? 'Add person' : 'Edit person' }}</h2>
        <label>Name <input name="fullName" [(ngModel)]="fullName" /></label>
        <label>Address <input name="streetAddress" [(ngModel)]="streetAddress" /></label>
        <label>Phone <input name="phoneNumber" [(ngModel)]="phoneNumber" /></label>
        <label>Mobility
          <select name="mobility" [(ngModel)]="mobility">
            @for (option of store.options()?.mobility ?? []; track option.code) {
              <option [value]="option.code">{{ option.label }}</option>
            }
          </select>
        </label>
        <label>Note for the crew <input name="crewNote" [(ngModel)]="crewNote" /></label>
        <div class="actions">
          <button type="submit">Save</button>
          <button type="button" class="ghost" (click)="closeEditor()">Cancel</button>
        </div>
      </form>
    </dialog>
  `
})
export class PeoplePage {
  private readonly api = inject(DeskApi);
  private readonly toasts = inject(Toasts);
  private readonly editor = viewChild<ElementRef<HTMLDialogElement>>('editor');
  protected readonly store = inject(DeskSessionStore);
  protected fullName = '';
  protected streetAddress = '';
  protected phoneNumber = '';
  protected mobility = '';
  protected crewNote = '';
  protected editingId: number | null = null;

  constructor() {
    effect(() => {
      const options = this.store.options();
      if (options && !this.mobility) {
        this.mobility = options.mobility[0]?.code ?? '';
      }
    });
    this.load();
  }

  protected openCreate(): void {
    this.editingId = null;
    this.fullName = '';
    this.streetAddress = '';
    this.phoneNumber = '';
    this.crewNote = '';
    this.editor()?.nativeElement.showModal();
  }

  protected openEdit(person: Person): void {
    this.editingId = person.personId;
    this.fullName = person.fullName;
    this.streetAddress = person.streetAddress;
    this.phoneNumber = person.phoneNumber;
    this.mobility = person.mobility;
    this.crewNote = person.crewNote;
    this.editor()?.nativeElement.showModal();
  }

  protected closeEditor(): void {
    this.editor()?.nativeElement.close();
  }

  protected save(): void {
    const session = this.store.session();
    if (!session || !this.fullName.trim()) {
      this.toasts.push('info', 'Enter a name before saving.');
      return;
    }
    const body = {
      fullName: this.fullName.trim(),
      streetAddress: this.streetAddress,
      phoneNumber: this.phoneNumber,
      mobility: this.mobility,
      crewNote: this.crewNote
    };
    const request = this.editingId == null
      ? this.api.createPerson(session, body)
      : this.api.revisePerson(session, this.editingId, body);
    request.subscribe({
      next: (person) => {
        this.toasts.push('success', `${person.fullName} is on the desk.`);
        this.closeEditor();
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
    this.api.listPeople(session).subscribe({
      next: (people) => this.store.replacePeople(people),
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
