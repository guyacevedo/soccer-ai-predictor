import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { ApiError, PredictionRequest, PredictionResponse } from './models';

@Injectable({ providedIn: 'root' })
export class PredictionService {
  private readonly http = inject(HttpClient);

  readonly loading = signal(false);
  readonly error = signal<ApiError | null>(null);
  readonly result = signal<PredictionResponse | null>(null);

  async generate(request: PredictionRequest): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.result.set(null);
    try {
      const response = await firstValueFrom(
        this.http.post<PredictionResponse>(`${environment.apiUrl}/predictions`, request),
      );
      this.result.set(response);
    } catch (err) {
      this.error.set(this.toApiError(err));
    } finally {
      this.loading.set(false);
    }
  }

  reset(): void {
    this.error.set(null);
    this.result.set(null);
  }

  private toApiError(err: unknown): ApiError {
    if (err instanceof HttpErrorResponse && err.error?.code) {
      return err.error as ApiError;
    }
    return {
      error: 'No se pudo generar el pronóstico. Intenta nuevamente.',
      code: 'UNKNOWN_ERROR',
      timestamp: new Date().toISOString(),
    };
  }
}
