export interface ApiError {
  readonly error: string;
  readonly code: string;
  readonly timestamp: string;
}

export interface AuthResponse {
  readonly token: string;
  readonly email: string;
  readonly role: string;
}

export interface PredictionRequest {
  readonly teamA: string;
  readonly teamB: string;
  readonly stadium: string;
}

export interface PredictionResponse {
  readonly id: string;
  readonly teamA: string;
  readonly teamB: string;
  readonly stadium: string;
  readonly htmlResult: string;
  readonly createdAt: string;
}
