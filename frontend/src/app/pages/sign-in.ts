import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DeskApi, DeskSession, readDeskFailure } from '../desk-api';
import { DeskSessionStore } from '../desk-session';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-sign-in',
  imports: [FormsModule],
  template: `
    <section class="sign-in-screen">
      <form class="card sign-in" (ngSubmit)="signIn()">
        <p class="eyebrow">Home care desk</p>
        <h1>CareRelay</h1>
        <p class="muted">Sign in with the account for your shift.</p>
        <div class="account-grid">
          @for (account of accounts; track account.username) {
            <button type="button" class="ghost" (click)="choose(account.username, account.password)">{{ account.username }}</button>
          }
        </div>
        <label>Username <input name="username" [ngModel]="username()" (ngModelChange)="username.set($event)" /></label>
        <label>Password <input type="password" name="password" [ngModel]="password()" (ngModelChange)="password.set($event)" /></label>
        <button type="submit">Open the desk</button>
      </form>
    </section>
  `
})
export class SignInPage {
  private readonly api = inject(DeskApi);
  private readonly store = inject(DeskSessionStore);
  private readonly router = inject(Router);
  private readonly toasts = inject(Toasts);

  protected readonly accounts = [
    { username: 'coordinator', password: 'coordinator-secret' },
    { username: 'caregiver', password: 'caregiver-secret' },
    { username: 'dispatcher', password: 'dispatcher-secret' }
  ];

  protected readonly username = signal('coordinator');
  protected readonly password = signal('coordinator-secret');

  constructor() {
    if (this.store.session()) {
      void this.router.navigateByUrl('/');
    }
  }

  protected choose(username: string, password: string): void {
    this.username.set(username);
    this.password.set(password);
  }

  protected signIn(): void {
    const draft: DeskSession = {
      username: this.username().trim(),
      password: this.password(),
      role: 'COORDINATOR'
    };
    this.api.me(draft).subscribe({
      next: (profile) => {
        const session: DeskSession = { ...draft, role: profile.role };
        this.store.session.set(session);
        this.store.profile.set(profile);
        if (profile.role !== 'COORDINATOR') {
          void this.router.navigateByUrl('/');
          return;
        }
        this.api.options(session).subscribe({
          next: (options) => {
            this.store.options.set(options);
            void this.router.navigateByUrl('/');
          },
          error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
        });
      },
      error: (error: unknown) => this.toasts.push('error', readDeskFailure(error))
    });
  }
}
