import { Injectable, signal } from '@angular/core';
import { DeskOptions, DeskSession, Person, Profile } from './desk-api';

@Injectable({ providedIn: 'root' })
export class DeskSessionStore {
  readonly session = signal<DeskSession | null>(null);
  readonly profile = signal<Profile | null>(null);
  readonly options = signal<DeskOptions | null>(null);
  readonly people = signal<Person[]>([]);

  rememberPerson(person: Person): void {
    this.people.update((current) => [person, ...current.filter((item) => item.personId !== person.personId)]);
  }

  replacePeople(people: Person[]): void {
    this.people.set(people);
  }

  clear(): void {
    this.session.set(null);
    this.profile.set(null);
    this.options.set(null);
    this.people.set([]);
  }
}
