import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PredictionService } from './prediction.service';
import { environment } from '../../environments/environment';

describe('PredictionService', () => {
  let service: PredictionService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PredictionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('generate stores the prediction result on success', async () => {
    // Arrange
    const request = { teamA: 'Real Madrid', teamB: 'Barcelona', stadium: 'Bernabéu' };
    const response = {
      id: 'abc',
      teamA: 'Real Madrid',
      teamB: 'Barcelona',
      stadium: 'Bernabéu',
      htmlResult: '<h2>Real Madrid vs. Barcelona (Bernabéu)</h2>',
      createdAt: new Date().toISOString(),
    };

    // Act
    const promise = service.generate(request);
    const req = httpMock.expectOne(`${environment.apiUrl}/predictions`);
    req.flush(response);
    await promise;

    // Assert
    expect(req.request.body).toEqual(request);
    expect(service.result()?.htmlResult).toContain('Real Madrid vs. Barcelona');
    expect(service.error()).toBeNull();
    expect(service.loading()).toBe(false);
  });

  it('generate exposes the typed ApiError when the backend rejects the request', async () => {
    // Arrange
    const request = { teamA: 'Real Madrid', teamB: 'Barcelona', stadium: 'Bernabéu' };
    const apiError = {
      error: 'No se puede generar un pronóstico para un partido en vivo o finalizado.',
      code: 'PREDICTION_LOCKED',
      timestamp: new Date().toISOString(),
    };

    // Act
    const promise = service.generate(request);
    const req = httpMock.expectOne(`${environment.apiUrl}/predictions`);
    req.flush(apiError, { status: 409, statusText: 'Conflict' });
    await promise;

    // Assert
    expect(service.error()?.code).toBe('PREDICTION_LOCKED');
    expect(service.result()).toBeNull();
    expect(service.loading()).toBe(false);
  });

  it('reset clears previous result and error', () => {
    // Arrange
    service.error.set({ error: 'x', code: 'UNKNOWN_ERROR', timestamp: '' });

    // Act
    service.reset();

    // Assert
    expect(service.error()).toBeNull();
    expect(service.result()).toBeNull();
  });
});
