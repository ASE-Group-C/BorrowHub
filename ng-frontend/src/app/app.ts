import { Component, inject, signal } from '@angular/core';
import { SystemVersionControllerService } from '../generated';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  imports: [],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('ng-frontend');

  private readonly systemVersionControllerService = inject(SystemVersionControllerService);
  protected readonly systemVersion = toSignal(this.systemVersionControllerService.getSystemVersion());
}
