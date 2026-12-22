import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Register } from './register';

describe('Register', () => {
  let component: Register;
  let fixture: ComponentFixture<Register>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Register],
      providers: [provideRouter([])],
    }).compileComponents();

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

    return Array.from(element.querySelectorAll('mat-error')).map((e) => e.textContent?.trim());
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

  it('should link to the login page', () => {
    const element = fixture.nativeElement as HTMLElement;
    const link = element.querySelector('mat-card-actions a');

    expect(link?.textContent).toContain('Already have an account? Log in');
    expect(link?.getAttribute('href')).toBe('/login');
  });
});
