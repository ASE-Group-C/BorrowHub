import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { UserSessionService } from './user-session.service';

describe('UserSessionService', () => {
  const alice = { id: '1', username: 'alice', email: 'alice@example.com', role: 'BORROWER' };
  let userSessionService: UserSessionService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    userSessionService = TestBed.inject(UserSessionService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTestingController.verify());

  async function logInAsAlice() {
    const login = userSessionService.logIn({ username: 'alice', password: 'correct-horse' });
    httpTestingController.expectOne('/borrow-hub/api/auth/login').flush(alice);
    await login;
  }

  it('should start without a user', () => {
    expect(userSessionService.currentUser()).toBeUndefined();
  });

  it('should hold the user after login', async () => {
    await logInAsAlice();

    expect(userSessionService.currentUser()).toEqual(alice);
  });

  it('should hold the user after registration', async () => {
    const registration = userSessionService.register({
      username: 'alice',
      email: 'alice@example.com',
      password: 'correct-horse',
    });
    httpTestingController.expectOne('/borrow-hub/api/auth/register').flush(alice);
    await registration;

    expect(userSessionService.currentUser()).toEqual(alice);
  });

  it('should restore the user of an existing session', async () => {
    const restoration = userSessionService.restore();
    httpTestingController.expectOne('/borrow-hub/api/auth/me').flush(alice);
    await restoration;

    expect(userSessionService.currentUser()).toEqual(alice);
  });

  it('should have no user when the session has ended', async () => {
    await logInAsAlice();

    const restoration = userSessionService.restore();
    httpTestingController
      .expectOne('/borrow-hub/api/auth/me')
      .flush(null, { status: 401, statusText: 'Unauthorized' });
    await restoration;

    expect(userSessionService.currentUser()).toBeUndefined();
  });

  it('should stop waiting when the backend does not answer', async () => {
    vi.useFakeTimers();
    try {
      const restoration = userSessionService.restore();
      const request = httpTestingController.expectOne('/borrow-hub/api/auth/me');

      await vi.advanceTimersByTimeAsync(3000);
      await restoration;

      expect(request.cancelled).toBe(true);
      expect(userSessionService.currentUser()).toBeUndefined();
    } finally {
      vi.useRealTimers();
    }
  });
});
