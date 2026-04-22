import { useQuery } from '@tanstack/react-query';
import { subDays, startOfWeek, format } from 'date-fns';
import { apiClient } from '@/lib/axios';
import {
  ProductivitySummaryResponse,
  WeeklyIntentionResponse,
  FlowIndexResponse,
  CategoryAnalyticsResponse,
  SessionDataPoint,
  IncompleteTaskResponse,
} from '@/lib/types';

export function useAnalyticsSummary() {
  return useQuery<ProductivitySummaryResponse>({
    queryKey: ['analytics', 'summary'],
    queryFn: async () => {
      const { data } = await apiClient.get<ProductivitySummaryResponse>('/analytics/summary');
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}

export function useWeeklyIntention(date: string) {
  return useQuery<WeeklyIntentionResponse>({
    queryKey: ['analytics', 'weekly', date],
    queryFn: async () => {
      const { data } = await apiClient.get<WeeklyIntentionResponse>('/analytics/weekly', {
        params: { date },
      });
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}

/** Devuelve las últimas 4 semanas en orden cronológico (más antigua → más reciente) */
export function useLast4Weeks() {
  const mondays = Array.from({ length: 4 }, (_, i) => {
    const d = subDays(new Date(), i * 7);
    const monday = startOfWeek(d, { weekStartsOn: 1 });
    return format(monday, 'yyyy-MM-dd');
  }).reverse();

  const q0 = useWeeklyIntention(mondays[0]);
  const q1 = useWeeklyIntention(mondays[1]);
  const q2 = useWeeklyIntention(mondays[2]);
  const q3 = useWeeklyIntention(mondays[3]);

  return {
    weeks: [q0.data, q1.data, q2.data, q3.data],
    isLoading: q0.isLoading || q1.isLoading || q2.isLoading || q3.isLoading,
  };
}

export function useFlowIndex() {
  return useQuery<FlowIndexResponse>({
    queryKey: ['analytics', 'flow-index'],
    queryFn: async () => {
      const { data } = await apiClient.get<FlowIndexResponse>('/analytics/flow-index');
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}

export function useCategoryAnalytics() {
  return useQuery<CategoryAnalyticsResponse[]>({
    queryKey: ['analytics', 'categories'],
    queryFn: async () => {
      const { data } = await apiClient.get<CategoryAnalyticsResponse[]>('/analytics/categories');
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}

export function useFocusSessions() {
  return useQuery<SessionDataPoint[]>({
    queryKey: ['analytics', 'sessions'],
    queryFn: async () => {
      const { data } = await apiClient.get<SessionDataPoint[]>('/analytics/sessions');
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}

export function useIncompleteTasks() {
  return useQuery<IncompleteTaskResponse[]>({
    queryKey: ['analytics', 'incomplete-tasks'],
    queryFn: async () => {
      const { data } = await apiClient.get<IncompleteTaskResponse[]>('/analytics/incomplete-tasks');
      return data;
    },
    staleTime: 5 * 60 * 1000,
  });
}