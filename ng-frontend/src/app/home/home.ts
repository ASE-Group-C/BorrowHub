import { Component, inject, signal } from '@angular/core';
import { HealthControllerService, SystemVersionControllerService } from '../../generated';
import { toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of } from 'rxjs';

@Component({
  imports: [],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home {
  protected readonly title = signal('ng-frontend');

  private readonly systemVersionControllerService = inject(SystemVersionControllerService);
  protected readonly systemVersion = toSignal(
    this.systemVersionControllerService.getSystemVersion(),
  );

  private readonly healthControllerService = inject(HealthControllerService);
  protected readonly connectionStatus = toSignal(
    this.healthControllerService.getHealth().pipe(
      map((health) => health.status ?? 'ERROR'),
      catchError(() => of('ERROR')),
    ),
    { initialValue: 'Checking...' },
  );
}
