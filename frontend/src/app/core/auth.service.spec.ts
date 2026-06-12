import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('login stores the session and exposes it through signals', async () => {
    // Arrange
    const response = { token: 'jwt-123', email: 'user@test.com', role: 'USER' };

    // Act
    const promise = service.login('user@test.com', 'password123');
    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    req.flush(response);
    await promise;

    // Assert
    expect(req.request.method).toBe('POST');
    expect(service.token()).toBe('jwt-123');
    expect(service.email()).toBe('user@test.com');
    expect(service.isAuthenticated()).toBe(true);
    expect(localStorage.getItem('sp_token')).toBe('jwt-123');
  });

  it('logout clears the session even if the request fails', async () => {
    // Arrange
    localStorage.setItem('sp_token', 'jwt-123');
    localStorage.setItem('sp_email', 'user@test.com');
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);

    // Act
    const promise = service.logout().catch(() => undefined);
    const req = httpMock.expectOne(`${environment.apiUrl}/auth/logout`);
    req.flush(null, { status: 500, statusText: 'Server Error' });
    await promise;

    // Assert
    expect(service.token()).toBeNull();
    expect(service.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('sp_token')).toBeNull();
  });
});
