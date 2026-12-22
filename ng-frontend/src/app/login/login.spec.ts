import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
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
