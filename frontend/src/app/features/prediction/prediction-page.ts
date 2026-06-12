import { Component, SecurityContext, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { AuthService } from '../../core/auth.service';
import { PredictionService } from '../../core/prediction.service';

@Component({
  selector: 'app-prediction-page',
  imports: [FormsModule],
  template: `
    <div class="max-w-2xl mx-auto px-4 py-8">
      <header class="flex items-center justify-between mb-8">
        <h1 class="text-xl font-semibold tracking-tight">⚽ Soccer AI Predictor</h1>
        <div class="flex items-center gap-3 text-sm">
          <span class="text-ink-500">{{ authService.email() }}</span>
          <button
            type="button"
            (click)="logout()"
            class="text-pitch-600 hover:underline"
          >
            Salir
          </button>
        </div>
      </header>

      <div class="bg-surface border border-line rounded-xl p-6 shadow-sm mb-6">
        <h2 class="font-semibold mb-4">Nuevo pronóstico</h2>
        <form (ngSubmit)="generate()" class="flex flex-col gap-4">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label class="flex flex-col gap-1 text-sm">
              Equipo Local
              <input
                type="text"
                name="teamA"
                required
                [(ngModel)]="teamA"
                class="border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface"
              />
            </label>
            <label class="flex flex-col gap-1 text-sm">
              Equipo Visitante
              <input
                type="text"
                name="teamB"
                required
                [(ngModel)]="teamB"
                class="border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface"
              />
            </label>
          </div>
          <label class="flex flex-col gap-1 text-sm">
            Estadio
            <input
              type="text"
              name="stadium"
              required
              [(ngModel)]="stadium"
              class="border border-line rounded-lg px-3 py-2 focus:ring-2 focus:ring-pitch-500 focus:outline-none bg-surface"
            />
          </label>
          <button
            type="submit"
            [disabled]="predictionService.loading()"
            class="bg-pitch-500 hover:bg-pitch-600 text-white rounded-lg px-4 py-2 font-medium disabled:opacity-50 self-start"
          >
            @if (predictionService.loading()) {
              Analizando datos del partido…
            } @else {
              Generar pronóstico
            }
          </button>
        </form>
      </div>

      @if (predictionService.error(); as apiError) {
        <div class="bg-red-50 text-danger border border-red-200 rounded-lg p-3 text-sm mb-6">
          {{ apiError.error }}
          <span class="block text-xs opacity-70 mt-1">{{ apiError.code }}</span>
        </div>
      }

      @if (predictionService.loading()) {
        <div class="flex items-center gap-3 text-sm text-ink-500 mb-6">
          <span
            class="inline-block w-4 h-4 border-2 border-pitch-500 border-t-transparent rounded-full animate-spin"
          ></span>
          La IA está buscando estadísticas reales en la web…
        </div>
      }

      @if (safeResult(); as html) {
        <article class="bg-surface border border-line rounded-xl p-6 shadow-sm prediction-content">
          <div [innerHTML]="html"></div>
        </article>
      }
    </div>
  `,
})
export class PredictionPage {
  protected readonly authService = inject(AuthService);
  protected readonly predictionService = inject(PredictionService);
  private readonly sanitizer = inject(DomSanitizer);
  private readonly router = inject(Router);

  teamA = '';
  teamB = '';
  stadium = '';
  protected readonly safeResult = signal<SafeHtml | null>(null);

  async generate(): Promise<void> {
    if (!this.teamA || !this.teamB || !this.stadium) {
      return;
    }
    this.safeResult.set(null);
    await this.predictionService.generate({
      teamA: this.teamA,
      teamB: this.teamB,
      stadium: this.stadium,
    });
    const result = this.predictionService.result();
    if (result !== null) {
      this.safeResult.set(this.sanitizer.sanitize(SecurityContext.HTML, result.htmlResult) ?? '');
    }
  }

  async logout(): Promise<void> {
    await this.authService.logout();
    this.predictionService.reset();
    await this.router.navigate(['/login']);
  }
}
