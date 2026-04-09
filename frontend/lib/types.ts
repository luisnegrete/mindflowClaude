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
export type TaskStatus = 'RAW' | 'PENDING' | 'IN_PROGRESS' | 'PAUSED' | 'COMPLETED' | 'DEFERRED';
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
  parentTaskId: number | null;
}

export interface QuickTaskRequest {
  title: string;
  rawData?: Record<string, unknown>;
}

export interface TaskUpdateRequest {
  title: string;
  description?: string | null;
  priority?: Priority | null;
  isNonNegotiable?: boolean;
  estimatedMinutes?: number | null;
  categoryId?: number | null;
  targetDate?: string | null;
  rawData?: Record<string, unknown> | null;
}

// Categories
export interface CategoryResponse {
  categoryId: number;
  name: string;
  colorCode: string;
}

// Planning
export interface WeekAssignRequest {
  weekDate: string;       // ISO date — lunes de la semana (YYYY-MM-DD)
  targetDate?: string;    // día específico dentro de la semana (opcional)
}

export interface WeeklyContainerResponse {
  weekStart: string;
  weekEnd: string;
  totalTasks: number;
  totalEstimatedMinutes: number;
  nonNegotiableCount: number;
  tasks: TaskResponse[];
}

// API error shape from Spring Boot
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}