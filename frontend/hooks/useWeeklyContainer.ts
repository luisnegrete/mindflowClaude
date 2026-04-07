import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { WeeklyContainerResponse } from '@/lib/types';

export function weeklyQueryKey(weekDate: string) {
  return ['planning', 'week', weekDate] as const;
}

export function useWeeklyContainer(weekDate: string) {
  return useQuery<WeeklyContainerResponse>({
    queryKey: weeklyQueryKey(weekDate),
    queryFn: async () => {
      const { data } = await apiClient.get<WeeklyContainerResponse>('/planning/week', {
        params: { date: weekDate },
      });
      return data;
    },
    enabled: !!weekDate,
  });
}