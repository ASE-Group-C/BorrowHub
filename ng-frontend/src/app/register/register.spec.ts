import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { Register } from './register';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;
  let httpTestingController: HttpTestingController;

  afterEach(() => httpTestingController.verify());

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [provideRouter([]), provideHttpClientTesting()],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Register);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should ask for username, email, password and password confirmation', () => {
    const element = fixture.nativeElement as HTMLElement;
    const labels = Array.from(element.querySelectorAll('mat-label'));

    expect(labels.map((label) => label.textContent?.trim())).toEqual([
      'Username',
      'Email',
      'Password',
      'Confirm password',
    ]);
  });

  async function enterPasswords(password: string, confirmPassword: string) {
    const element = fixture.nativeElement as HTMLElement;
    const values = ['alice', 'alice@example.com', password, confirmPassword];

    element.querySelectorAll('input').forEach((input, index) => {
      input.value = values[index];
      input.dispatchEvent(new Event('input'));
      input.dispatchEvent(new Event('blur'));
    });
    await fixture.whenStable();

    return shownErrors();
  }

  function shownErrors() {
    const element = fixture.nativeElement as HTMLElement;
    return Array.from(element.querySelectorAll('mat-error')).map((e) => e.textContent?.trim());
  }

  function submitForm() {
    const element = fixture.nativeElement as HTMLElement;
    element.querySelector<HTMLButtonElement>('button[type=submit]')?.click();
  }

  async function submitValidForm() {
    await enterPasswords('correct-horse', 'correct-horse');
    submitForm();
    return httpTestingController.expectOne('/borrow-hub/api/auth/register');
  }

  it('should show an error when the passwords differ', async () => {
    expect(await enterPasswords('secret', 'other')).toEqual(['Passwords do not match']);
    expect(component['registerForm']().valid()).toBe(false);
  });

  it('should be valid when the passwords match', async () => {
    expect(await enterPasswords('secret', 'secret')).toEqual([]);
    expect(component['registerForm']().valid()).toBe(true);
  });

  it('should become invalid when the password is changed after confirming', async () => {
    await enterPasswords('secret', 'secret');

    expect(await enterPasswords('changed', 'secret')).toEqual(['Passwords do not match']);
    expect(component['registerForm']().valid()).toBe(false);
  });

  it('should register the account and open the home page', async () => {
    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);

    const request = await submitValidForm();
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      username: 'alice',
      email: 'alice@example.com',
      password: 'correct-horse',
    });
    request.flush({}, { status: 201, statusText: 'Created' });
    await fixture.whenStable();

    expect(navigateByUrl).toHaveBeenCalledWith('/');
  });

  it('should not send a request when the form is invalid', async () => {
    await enterPasswords('correct-horse', 'other');
    submitForm();
    await fixture.whenStable();

    httpTestingController.expectNone('/borrow-hub/api/auth/register');
    expect(shownErrors()).toEqual(['Passwords do not match']);
  });

  it('should show errors reported by the backend at their fields', async () => {
    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    const request = await submitValidForm();
    request.flush(
      { errors: { username: 'Username is already taken' } },
      { status: 409, statusText: 'Conflict' },
    );
    await fixture.whenStable();

    const element = fixture.nativeElement as HTMLElement;
    expect(shownErrors()).toEqual(['Username is already taken']);
    expect(element.querySelector('mat-form-field mat-error')?.textContent).toContain(
      'Username is already taken',
    );
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('should show a general error when the backend is unavailable', async () => {
    const request = await submitValidForm();
    request.error(new ProgressEvent('error'));
    await fixture.whenStable();

    expect(shownErrors()).toEqual(['Registration failed. Please try again later.']);
  });

  it('should link to the login page', () => {
    const element = fixture.nativeElement as HTMLElement;
    const link = element.querySelector('mat-card-actions a');

    expect(link?.textContent).toContain('Already have an account? Log in');
    expect(link?.getAttribute('href')).toBe('/login');
  });
});
