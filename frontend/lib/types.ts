// Auth
export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  username: string;
  email: string;
  level: number;
  experiencePoints: number;
}

export interface RefreshRequest {
  refreshToken: string;
}

// API error shape from Spring Boot
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}