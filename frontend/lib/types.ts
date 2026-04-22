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
  focusElapsedSeconds: number;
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

// Smart Pick
export interface SmartPickResponse {
  date: string;
  dailyCapacityMinutes: number;
  minutesAlreadyPlanned: number;
  minutesAvailable: number;
  suggestions: TaskResponse[];
}

// Focus Timer
export type FocusStatus = 'ACTIVE' | 'PAUSED' | 'COMPLETED';

export interface FocusSessionResponse {
  taskId: number;
  taskTitle: string;
  status: FocusStatus;
  startTime: string;
  elapsedSeconds: number;
  totalPausedSeconds: number;
  nudgeSentAt: string | null;
}

export interface StartFocusRequest {
  taskId: number;
}

export interface StopFocusRequest {
  cognitiveLoad: number;
  happinessScore: number;
  interruptionNote?: string | null;
}

export interface NudgeMessage {
  type: 'NUDGE' | 'AUTO_PAUSE';
  message: string;
  elapsedSeconds: number;
}

// Analytics
export interface ProductivitySummaryResponse {
  totalTasksCreated: number;
  totalTasksCompleted: number;
  completionRate: number;
  totalFocusMinutes: number;
  currentStreak: number;
  currentLevel: number;
  experiencePoints: number;
}

export interface AnalyticsTaskSummary {
  taskId: number;
  title: string;
  status: string;
  estimatedMinutes: number | null;
  focusElapsedSeconds: number;
}

export interface WeeklyIntentionResponse {
  weekStart: string;
  weekEnd: string;
  planned: number;
  completed: number;
  fulfillmentRate: number;
  totalPlannedMinutes: number;
  totalFocusMinutes: number;
  tasks: AnalyticsTaskSummary[];
}

export interface FlowIndexResponse {
  flowIndex: number;
  avgFocusMinutes: number;
  avgHappinessScore: number;
  totalSessionsAnalyzed: number;
}

export interface CategoryAnalyticsResponse {
  categoryId: number | null;
  name: string;
  colorCode: string;
  tasksCompleted: number;
  totalFocusMinutes: number;
  tasks: AnalyticsTaskSummary[];
}

export interface SessionDataPoint {
  taskId: number | null;
  taskTitle: string;
  focusMinutes: number;
  cognitiveLoad: number;
  happinessScore: number;
}

export interface IncompleteTaskResponse {
  taskId: number;
  title: string;
  status: 'PENDING' | 'IN_PROGRESS' | 'PAUSED';
  priority: 'HIGH' | 'MEDIUM' | 'LOW' | null;
  isNonNegotiable: boolean;
  estimatedMinutes: number | null;
  focusElapsedSeconds: number;
  targetDate: string | null;
  planningWeek: string | null;
  categoryId: number | null;
  categoryName: string | null;
  colorCode: string | null;
}

// Gamification
export interface GamificationRecentEvent {
  eventType: 'TASK_COMPLETED' | 'LEVEL_UP' | 'LEVEL_DOWN' | 'STREAK_INCREMENT' | 'STREAK_RESET' | 'XP_PENALTY' | 'STREAK_FREEZE_USED' | 'BADGE_UNLOCKED';
  pointsEarned: number;
  createdAt: string;
}

export interface GamificationSummaryResponse {
  level: number;
  levelLabel: string;
  experiencePoints: number;
  xpForNextLevel: number;
  xpProgress: number;
  streakCount: number;
  recentEvents: GamificationRecentEvent[];
}

// API error shape from Spring Boot
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}