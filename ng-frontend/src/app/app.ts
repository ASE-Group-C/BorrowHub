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

  protected readonly connectionStatus = signal('Checking...');

  constructor() {
    void this.getConnectionStatus();
  }

  async getConnectionStatus(): Promise<void> {
    try {
      const response = await fetch('/borrower-hub/api/health');
      if (!response.ok) {
        throw new Error('Backend health check failed');
      }

      const health: { status?: string } = await response.json();
      this.connectionStatus.set(health.status ?? 'ERROR');
    } catch {
      this.connectionStatus.set('ERROR');
    }
  }
}
