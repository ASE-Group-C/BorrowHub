import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import {SystemVersion} from '../generated';
import {expect} from 'vitest';

describe('App', () => {
  let httpTestingController: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClientTesting()]
    })
      .compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render title', async () => {
    const testData: SystemVersion = {
      name: "BorrowHub App",
      version: "0.0.1-SNAPSHOT",
      buildTime: '1980-02-01T00:00:00Z'
    };
    const fixture = TestBed.createComponent(App);

    const req = httpTestingController.expectOne('/borrower-hub/api/system/version')
    req.flush(testData)

    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.querySelector('h1')?.textContent).toContain('BorrowHub');
    expect(compiled.querySelector('h3:nth-of-type(1)')?.textContent).toContain('Build Version: '+testData.version)
    expect(compiled.querySelector('h3:nth-of-type(2)')?.textContent).toContain('Build Time: '+testData.buildTime)
    httpTestingController.verify();
  });

});


