import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { DeskApi, DeskSession, Incident, Person, readDeskFailure } from './desk-api';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly deskApi = inject(DeskApi);

  protected readonly accounts = [
    { username: 'coordinator', password: 'coordinator-secret', role: 'COORDINATOR' as const },
    { username: 'caregiver', password: 'caregiver-secret', role: 'CAREGIVER' as const },
    { username: 'dispatcher', password: 'dispatcher-secret', role: 'DISPATCHER' as const }
  ];

  protected readonly username = signal('coordinator');
  protected readonly password = signal('coordinator-secret');
  protected readonly session = signal<DeskSession | null>(null);
  protected readonly notice = signal('');
  protected readonly people = signal<Person[]>([]);
  protected readonly incidents = signal<Incident[]>([]);
  protected readonly selectedIncidentId = signal<number | null>(null);
  protected readonly selectedIncident = computed(() =>
    this.incidents().find((incident) => incident.incidentId === this.selectedIncidentId()) ?? null
  );

  protected fullName = '';
  protected streetAddress = '';
  protected phoneNumber = '';
  protected mobility = 'WALKING';
  protected crewNote = '';
  protected personId: number | null = null;
  protected urgency = 'SAME_DAY';
  protected summary = '';
  protected windowStart = '';
  protected windowEnd = '';
  protected caregiverUsername = 'caregiver';
  protected visitId: number | null = null;
  protected pickupAddress = '';
  protected destinationName = '';
  protected destinationAddress = '';
  protected vehicleType = 'WHEELCHAIR';
  protected transferId: number | null = null;
  protected unitCode = '';

  protected signIn(): void {
    const account = this.accounts.find((candidate) => candidate.username === this.username().trim());
    const role = account?.role ?? 'COORDINATOR';
    const nextSession: DeskSession = { username: this.username().trim(), password: this.password(), role };
    this.session.set(nextSession);
    this.notice.set('');
    if (role === 'COORDINATOR') {
      this.refreshBoard();
    }
  }

  protected signOut(): void {
    this.session.set(null);
    this.incidents.set([]);
    this.selectedIncidentId.set(null);
  }

  protected chooseAccount(username: string, password: string): void {
    this.username.set(username);
    this.password.set(password);
  }

  protected registerPerson(): void {
    const current = this.session();
    if (!current) {
      return;
    }
    this.deskApi.createPerson(current, {
      fullName: this.fullName,
      streetAddress: this.streetAddress,
      phoneNumber: this.phoneNumber,
      mobility: this.mobility,
      crewNote: this.crewNote
    }).subscribe({
      next: (person) => {
        this.people.update((currentPeople) => [person, ...currentPeople]);
        this.personId = person.personId;
        this.pickupAddress = person.streetAddress;
        this.notice.set(`Person ${person.personId} is on the desk.`);
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected openIncident(): void {
    const current = this.session();
    if (!current || this.personId == null) {
      return;
    }
    this.deskApi.openIncident(current, {
      personId: this.personId,
      urgency: this.urgency,
      summary: this.summary
    }).subscribe({
      next: (incident) => {
        this.selectedIncidentId.set(incident.incidentId);
        this.notice.set(`Incident ${incident.incidentId} is open.`);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected refreshBoard(): void {
    const current = this.session();
    if (!current || current.role !== 'COORDINATOR') {
      return;
    }
    forkJoin([
      this.deskApi.listIncidents(current, 'OPEN'),
      this.deskApi.listIncidents(current, 'IN_PROGRESS')
    ]).subscribe({
      next: ([openIncidents, activeIncidents]) => {
        this.incidents.set([...openIncidents, ...activeIncidents]);
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected selectIncident(incident: Incident): void {
    this.selectedIncidentId.set(incident.incidentId);
    this.visitId = incident.visits[0]?.visitId ?? null;
    this.transferId = incident.transfers[0]?.transferId ?? null;
    const knownPerson = this.people().find((person) => person.personId === incident.personId);
    if (!knownPerson && this.session()) {
      this.deskApi.getPerson(this.session()!, incident.personId).subscribe({
        next: (person) => this.people.update((currentPeople) => [person, ...currentPeople]),
        error: (error: unknown) => this.notice.set(readDeskFailure(error))
      });
    }
  }

  protected scheduleVisit(): void {
    const current = this.session();
    const incident = this.selectedIncident();
    if (!current || !incident) {
      return;
    }
    this.deskApi.scheduleVisit(current, incident.incidentId, this.withSeconds(this.windowStart), this.withSeconds(this.windowEnd))
      .subscribe({
        next: (visit) => {
          this.visitId = visit.visitId;
          this.notice.set(`Visit ${visit.visitId} is requested.`);
          this.refreshBoard();
        },
        error: (error: unknown) => this.notice.set(readDeskFailure(error))
      });
  }

  protected assignCaregiver(): void {
    const current = this.session();
    if (!current || this.visitId == null) {
      return;
    }
    this.deskApi.assignCaregiver(current, this.visitId, this.caregiverUsername).subscribe({
      next: () => {
        this.notice.set(`Visit ${this.visitId} is assigned.`);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected depart(): void {
    this.runVisitStep((session, visitId) => this.deskApi.depart(session, visitId), 'left for the visit');
  }

  protected completeVisit(): void {
    this.runVisitStep((session, visitId) => this.deskApi.completeVisit(session, visitId), 'completed the visit');
  }

  protected requestTransfer(): void {
    const current = this.session();
    const incident = this.selectedIncident();
    if (!current || !incident) {
      return;
    }
    this.deskApi.requestTransfer(current, incident.incidentId, {
      pickupAddress: this.pickupAddress,
      destinationName: this.destinationName,
      destinationAddress: this.destinationAddress,
      vehicleType: this.vehicleType
    }).subscribe({
      next: (transfer) => {
        this.transferId = transfer.transferId;
        this.notice.set(`Transfer ${transfer.transferId} is requested.`);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected acceptTransfer(): void {
    this.runTransferStep((session, transferId) => this.deskApi.acceptTransfer(session, transferId, this.unitCode), 'accepted');
  }

  protected confirmDestination(): void {
    this.runTransferStep((session, transferId) => this.deskApi.confirmDestination(session, transferId), 'confirmed by the destination');
  }

  protected pickUp(): void {
    this.runTransferStep((session, transferId) => this.deskApi.pickUp(session, transferId), 'picked up');
  }

  protected arrive(): void {
    this.runTransferStep((session, transferId) => this.deskApi.arrive(session, transferId), 'arrived');
  }

  protected closeIncident(): void {
    const current = this.session();
    const incident = this.selectedIncident();
    if (!current || !incident) {
      return;
    }
    this.deskApi.closeIncident(current, incident.incidentId).subscribe({
      next: () => {
        this.notice.set(`Incident ${incident.incidentId} is closed.`);
        this.selectedIncidentId.set(null);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  protected personName(personId: number): string {
    return this.people().find((person) => person.personId === personId)?.fullName ?? `Person ${personId}`;
  }

  private runVisitStep(action: (session: DeskSession, visitId: number) => ReturnType<DeskApi['depart']>, label: string): void {
    const current = this.session();
    if (!current || this.visitId == null) {
      return;
    }
    action(current, this.visitId).subscribe({
      next: () => {
        this.notice.set(`Visit ${this.visitId} ${label}.`);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  private runTransferStep(action: (session: DeskSession, transferId: number) => ReturnType<DeskApi['pickUp']>, label: string): void {
    const current = this.session();
    if (!current || this.transferId == null) {
      return;
    }
    action(current, this.transferId).subscribe({
      next: () => {
        this.notice.set(`Transfer ${this.transferId} ${label}.`);
        this.refreshBoard();
      },
      error: (error: unknown) => this.notice.set(readDeskFailure(error))
    });
  }

  private withSeconds(value: string): string {
    return value.length === 16 ? `${value}:00` : value;
  }
}
