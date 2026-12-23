import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Home } from './home';
import { SystemVersion } from '../../generated';
import { expect } from 'vitest';
import { UserSessionService } from '../user-session.service';

describe('Home', () => {
  let httpTestingController: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Home],
      providers: [provideHttpClientTesting()],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(Home);
    const home = fixture.componentInstance;
    expect(home).toBeTruthy();
  });

  it('should render title', async () => {
    const testData: SystemVersion = {
      name: 'BorrowHub App',
      version: '0.0.1-SNAPSHOT',
      buildTime: '1980-02-01T00:00:00Z',
    };
    const healthData = {
      status: 'OK',
    };
    const fixture = TestBed.createComponent(Home);

    const testReq = httpTestingController.expectOne('/borrow-hub/api/system/version');
    const healthReq = httpTestingController.expectOne('/borrow-hub/api/health');

    testReq.flush(testData);
    healthReq.flush(healthData);

    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('h1')?.textContent).toContain('BorrowHub');
    expect(compiled.textContent).toContain('Connection status to backend: OK');
    expect(compiled.querySelector('h3:nth-of-type(1)')?.textContent).toContain(
      'Build Version: ' + testData.version,
    );
    expect(compiled.querySelector('h3:nth-of-type(2)')?.textContent).toContain(
      'Build Time: ' + testData.buildTime,
    );
    httpTestingController.verify();
  });

  it('should show the username and role of the current user', async () => {
    const login = TestBed.inject(UserSessionService).logIn({
      username: 'alice',
      password: 'correct-horse',
    });
    httpTestingController
      .expectOne('/borrow-hub/api/auth/login')
      .flush({ username: 'alice', role: 'BORROWER' });
    await login;

    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Logged in as alice (BORROWER)');
  });

  it('should not show a user when nobody is logged in', () => {
    const fixture = TestBed.createComponent(Home);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).not.toContain('Logged in as');
  });
});
