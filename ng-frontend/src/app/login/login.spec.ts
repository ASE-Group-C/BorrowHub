import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;
  let httpTestingController: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), provideHttpClientTesting()],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  afterEach(() => httpTestingController.verify());

  function submitForm() {
    const element = fixture.nativeElement as HTMLElement;
    element.querySelector<HTMLButtonElement>('button[type=submit]')?.click();
  }

  async function submitCredentials() {
    const element = fixture.nativeElement as HTMLElement;
    const values = ['alice', 'correct-horse'];

    element.querySelectorAll('input').forEach((input, index) => {
      input.value = values[index];
      input.dispatchEvent(new Event('input'));
    });
    await fixture.whenStable();
    submitForm();
    return httpTestingController.expectOne('/borrow-hub/api/auth/login');
  }

  function shownErrors() {
    const element = fixture.nativeElement as HTMLElement;
    return Array.from(element.querySelectorAll('mat-error')).map((e) => e.textContent?.trim());
  }

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should log in and open the home page', async () => {
    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);

    const request = await submitCredentials();
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ username: 'alice', password: 'correct-horse' });
    request.flush({ username: 'alice' });
    await fixture.whenStable();

    expect(navigateByUrl).toHaveBeenCalledWith('/');
  });

  it('should not send a request when the form is empty', async () => {
    submitForm();
    await fixture.whenStable();

    httpTestingController.expectNone('/borrow-hub/api/auth/login');
    expect(shownErrors()).toEqual(['Username is required', 'Password is required']);
  });

  it('should show an error when the credentials are wrong', async () => {
    const navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    const request = await submitCredentials();
    request.flush(null, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();

    expect(shownErrors()).toEqual(['Username or password is incorrect']);
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('should show a general error when the backend is unavailable', async () => {
    const request = await submitCredentials();
    request.error(new ProgressEvent('error'));
    await fixture.whenStable();

    expect(shownErrors()).toEqual(['Login failed. Please try again later.']);
  });

  it('should offer forgot password without submitting the form', () => {
    const element = fixture.nativeElement as HTMLElement;
    const button = element.querySelector('mat-card-actions button');

    expect(button?.textContent?.trim()).toBe('Forgot Password');
    expect(button?.getAttribute('type')).toBe('button');
  });

  it('should link to the register page', () => {
    const element = fixture.nativeElement as HTMLElement;
    const link = element.querySelector('mat-card-actions a');

    expect(link?.textContent?.trim()).toBe('Create Account');
    expect(link?.getAttribute('href')).toBe('/register');
  });
});
