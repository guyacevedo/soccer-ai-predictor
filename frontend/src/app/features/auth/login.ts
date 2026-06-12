import { Component, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="min-h-screen flex items-center justify-center px-4">
      <div class="w-96 bg-surface border border-line rounded-xl p-6 shadow-sm">
        <h1 class="text-xl font-semibold tracking-tight text-center mb-1">⚽ Soccer AI Predictor</h1>
        <p class="text-sm text-ink-500 text-center mb-6">
          {{ registerMode() ? 'Crea tu cuenta' : 'Inicia sesión para continuar' }}
        </p>

        <form (ngSubmit)="submit()" class="flex flex-col gap-4">
          <label class="flex flex-col gap-1 text-sm">
            Correo
            <input
              type="email"
              name="email"
              required
              [(ngModel)]="email"
              class="border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface"
            />
          </label>
          <label class="flex flex-col gap-1 text-sm">
            Contraseña
            <input
              type="password"
              name="password"
              required
              minlength="8"
              [(ngModel)]="password"
              class="border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface"
            />
          </label>

          @if (error()) {
            <div class="bg-red-50 text-danger border border-red-200 rounded-lg p-3 text-sm">
              {{ error() }}
            </div>
          }

          <button
            type="submit"
            [disabled]="busy()"
            class="bg-pitch-500 hover:bg-pitch-600 text-white rounded-lg px-4 py-2 font-medium disabled:opacity-50"
          >
            {{ registerMode() ? 'Registrarme' : 'Entrar' }}
          </button>
        </form>

        <button
          type="button"
          (click)="toggleMode()"
          class="w-full mt-4 text-sm text-pitch-600 hover:underline"
        >
          {{ registerMode() ? '¿Ya tienes cuenta? Inicia sesión' : '¿No tienes cuenta? Regístrate' }}
        </button>
      </div>
    </div>
  `,
})
export class Login {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  readonly registerMode = signal(false);
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  toggleMode(): void {
    this.registerMode.update((mode) => !mode);
    this.error.set(null);
  }

  async submit(): Promise<void> {
    if (!this.email || !this.password) {
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    try {
      if (this.registerMode()) {
        await this.authService.register(this.email, this.password);
      } else {
        await this.authService.login(this.email, this.password);
      }
      await this.router.navigate(['/predict']);
    } catch (err) {
      this.error.set(this.readableError(err));
    } finally {
      this.busy.set(false);
    }
  }

  private readableError(err: unknown): string {
    if (err instanceof HttpErrorResponse && err.error?.error) {
      return err.error.error;
    }
    return 'No se pudo completar la operación. Intenta nuevamente.';
  }
}
