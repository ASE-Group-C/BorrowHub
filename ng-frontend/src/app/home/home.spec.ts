import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Home } from './home';
import { SystemVersion } from '../../generated';
import { expect } from 'vitest';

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
});
