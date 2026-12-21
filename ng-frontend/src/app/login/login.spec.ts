import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should offer forgot password and create account without submitting the form', () => {
    const element = fixture.nativeElement as HTMLElement;
    const buttons = Array.from(element.querySelectorAll('mat-card-actions button'));

    expect(buttons.map((button) => button.textContent?.trim())).toEqual([
      'Forgot Password',
      'Create Account',
    ]);
    expect(buttons.every((button) => button.getAttribute('type') === 'button')).toBe(true);
  });
});
