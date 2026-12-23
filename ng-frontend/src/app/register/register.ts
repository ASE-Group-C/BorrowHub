import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  email,
  form,
  FormField,
  FormRoot,
  required,
  TreeValidationResult,
  validate,
} from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthControllerService } from '../../generated';

@Component({
  imports: [FormField, FormRoot, MatButtonModule, MatCardModule, MatInputModule, RouterLink],
  selector: 'app-register',
  styleUrl: './register.scss',
  templateUrl: './register.html',
})
export class Register {
  private readonly account = signal({
    username: '',
    email: '',
    password: '',
    confirmPassword: '',
  });

  private readonly authControllerService = inject(AuthControllerService);
  private readonly router = inject(Router);

  protected readonly registerForm = form(
    this.account,
    (path) => {
      required(path.username, { message: 'Username is required' });
      required(path.email, { message: 'Email is required' });
      email(path.email, { message: 'Enter a valid email address' });
      required(path.password, { message: 'Password is required' });
      required(path.confirmPassword, { message: 'Please confirm your password' });
      validate(path.confirmPassword, ({ value, valueOf }) =>
        value() === valueOf(path.password)
          ? undefined
          : { kind: 'passwordMismatch', message: 'Passwords do not match' },
      );
    },
    { submission: { action: () => this.register() } },
  );

  private async register(): Promise<TreeValidationResult> {
    const { username, email, password } = this.account();
    try {
      await firstValueFrom(this.authControllerService.register({ username, email, password }));
    } catch (error) {
      return this.toSubmissionErrors(error as HttpErrorResponse);
    }
    await this.router.navigateByUrl('/login');
    return undefined;
  }

  private toSubmissionErrors(response: HttpErrorResponse): TreeValidationResult {
    const messagesByField: Partial<Record<string, string>> = response.error?.errors ?? {};
    const fieldErrors = (['username', 'email', 'password'] as const)
      .filter((field) => messagesByField[field])
      .map((field) => ({
        kind: 'server',
        message: messagesByField[field],
        fieldTree: this.registerForm[field],
      }));
    return fieldErrors.length > 0
      ? fieldErrors
      : { kind: 'server', message: 'Registration failed. Please try again later.' };
  }
}
