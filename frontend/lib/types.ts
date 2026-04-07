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

// Tasks
export type TaskStatus = 'RAW' | 'PENDING' | 'IN_PROGRESS' | 'PAUSED' | 'COMPLETED';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH';

export interface TaskResponse {
  taskId: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: Priority | null;
  isNonNegotiable: boolean;
  estimatedMinutes: number;
  targetDate: string | null;
  categoryId: number | null;
  rawData: Record<string, unknown> | null;
  createdAt: string;
  completedAt: string | null;
}

export interface QuickTaskRequest {
  title: string;
  rawData?: Record<string, unknown>;
}

// API error shape from Spring Boot
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}