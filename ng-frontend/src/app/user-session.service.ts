import { inject, Injectable, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { AuthControllerService, LoginRequest, RegisterRequest, UserResponse } from '../generated';

@Injectable({ providedIn: 'root' })
export class UserSessionService {
  private readonly authControllerService = inject(AuthControllerService);
  private readonly user = signal<UserResponse | undefined>(undefined);

  readonly currentUser = this.user.asReadonly();

  async register(registration: RegisterRequest): Promise<void> {
    this.user.set(await firstValueFrom(this.authControllerService.register(registration)));
  }

  async logIn(credentials: LoginRequest): Promise<void> {
    this.user.set(await firstValueFrom(this.authControllerService.logIn(credentials)));
  }

  async restore(): Promise<void> {
    console.log("restore");
    try {
      this.user.set(await firstValueFrom(this.authControllerService.currentUser()));
    } catch {
      this.user.set(undefined);
    }
  }
}
