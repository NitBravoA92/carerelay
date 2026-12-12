import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface DeskSession {
  username: string;
  password: string;
  role: 'COORDINATOR' | 'CAREGIVER' | 'DISPATCHER';
}

export interface Person {
  personId: number;
  fullName: string;
  streetAddress: string;
  phoneNumber: string;
  mobility: string;
  crewNote: string;
}

export interface Visit {
  visitId: number;
  incidentId: number;
  caregiverUsername: string | null;
  windowStart: string;
  windowEnd: string;
  visitStatus: string;
}

export interface Transfer {
  transferId: number;
  incidentId: number;
  pickupAddress: string;
  destinationName: string;
  destinationAddress: string;
  vehicleType: string;
  unitCode: string | null;
  destinationConfirmed: boolean;
  transferStatus: string;
}

export interface Incident {
  incidentId: number;
  personId: number;
  urgency: string;
  summary: string;
  openedByUsername: string;
  incidentStatus: string;
  visits: Visit[];
  transfers: Transfer[];
}

@Injectable({ providedIn: 'root' })
export class DeskApi {
  private readonly http = inject(HttpClient);

  createPerson(session: DeskSession, body: Omit<Person, 'personId'>): Observable<Person> {
    return this.http.post<Person>('/api/v1/people', body, { headers: this.headers(session) });
  }

  getPerson(session: DeskSession, personId: number): Observable<Person> {
    return this.http.get<Person>(`/api/v1/people/${personId}`, { headers: this.headers(session) });
  }

  openIncident(session: DeskSession, body: { personId: number; urgency: string; summary: string }): Observable<Incident> {
    return this.http.post<Incident>('/api/v1/incidents', body, { headers: this.headers(session) });
  }

  listIncidents(session: DeskSession, status: string): Observable<Incident[]> {
    return this.http.get<Incident[]>('/api/v1/incidents', {
      headers: this.headers(session),
      params: { status }
    });
  }

  scheduleVisit(session: DeskSession, incidentId: number, windowStart: string, windowEnd: string): Observable<Visit> {
    return this.http.post<Visit>(`/api/v1/incidents/${incidentId}/visits`, { windowStart, windowEnd }, { headers: this.headers(session) });
  }

  assignCaregiver(session: DeskSession, visitId: number, caregiverUsername: string): Observable<Visit> {
    return this.http.post<Visit>(`/api/v1/visits/${visitId}/assignment`, { caregiverUsername }, { headers: this.headers(session) });
  }

  depart(session: DeskSession, visitId: number): Observable<Visit> {
    return this.http.post<Visit>(`/api/v1/visits/${visitId}/departure`, null, { headers: this.headers(session) });
  }

  completeVisit(session: DeskSession, visitId: number): Observable<Visit> {
    return this.http.post<Visit>(`/api/v1/visits/${visitId}/completion`, null, { headers: this.headers(session) });
  }

  requestTransfer(session: DeskSession, incidentId: number, body: {
    pickupAddress: string;
    destinationName: string;
    destinationAddress: string;
    vehicleType: string;
  }): Observable<Transfer> {
    return this.http.post<Transfer>(`/api/v1/incidents/${incidentId}/transfers`, body, { headers: this.headers(session) });
  }

  acceptTransfer(session: DeskSession, transferId: number, unitCode: string): Observable<Transfer> {
    return this.http.post<Transfer>(`/api/v1/transfers/${transferId}/acceptance`, { unitCode }, { headers: this.headers(session) });
  }

  confirmDestination(session: DeskSession, transferId: number): Observable<Transfer> {
    return this.http.post<Transfer>(`/api/v1/transfers/${transferId}/destination-confirmation`, null, { headers: this.headers(session) });
  }

  pickUp(session: DeskSession, transferId: number): Observable<Transfer> {
    return this.http.post<Transfer>(`/api/v1/transfers/${transferId}/pickup`, null, { headers: this.headers(session) });
  }

  arrive(session: DeskSession, transferId: number): Observable<Transfer> {
    return this.http.post<Transfer>(`/api/v1/transfers/${transferId}/arrival`, null, { headers: this.headers(session) });
  }

  closeIncident(session: DeskSession, incidentId: number): Observable<Incident> {
    return this.http.post<Incident>(`/api/v1/incidents/${incidentId}/closure`, null, { headers: this.headers(session) });
  }

  private headers(session: DeskSession): HttpHeaders {
    const token = btoa(`${session.username}:${session.password}`);
    return new HttpHeaders({ Authorization: `Basic ${token}` });
  }
}

export function readDeskFailure(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as { detail?: string; code?: string } | null;
    if (body?.code && body.detail) {
      return `${body.code}: ${body.detail}`;
    }
    if (body?.detail) {
      return body.detail;
    }
    if (error.status === 401) {
      return 'Those credentials were rejected.';
    }
    if (error.status === 403) {
      return 'This account cannot do that step.';
    }
  }
  return 'The desk could not complete that.';
}
