import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { form, FormField, FormRoot, required, TreeValidationResult } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { UserSessionService } from '../user-session.service';

@Component({
  imports: [FormField, FormRoot, MatButtonModule, MatCardModule, MatInputModule, RouterLink],
  selector: 'app-login',
  styleUrl: './login.scss',
  templateUrl: './login.html',
})
export class Login {
  private readonly credentials = signal({ username: '', password: '' });

  private readonly userSessionService = inject(UserSessionService);
  private readonly router = inject(Router);

  protected readonly loginForm = form(
    this.credentials,
    (path) => {
      required(path.username, { message: 'Username is required' });
      required(path.password, { message: 'Password is required' });
    },
    { submission: { action: () => this.logIn() } },
  );

  private async logIn(): Promise<TreeValidationResult> {
    try {
      await this.userSessionService.logIn(this.credentials());
    } catch (error) {
      return { kind: 'server', message: this.toMessage(error as HttpErrorResponse) };
    }
    await this.router.navigateByUrl('/');
    return undefined;
  }

  private toMessage(response: HttpErrorResponse): string {
    return response.status === 401
      ? 'Username or password is incorrect'
      : 'Login failed. Please try again later.';
  }
}
