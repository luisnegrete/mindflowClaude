import { useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { GamificationSummaryResponse } from '@/lib/types';

export const GAMIFICATION_QUERY_KEY = ['gamification', 'summary'];

export function useGamification() {
  return useQuery<GamificationSummaryResponse>({
    queryKey: GAMIFICATION_QUERY_KEY,
    queryFn: async () => {
      const { data } = await apiClient.get<GamificationSummaryResponse>('/gamification/summary');
      return data;
    },
    staleTime: 30_000,
  });
}

export function useInvalidateGamification() {
  const queryClient = useQueryClient();
  return () => queryClient.invalidateQueries({ queryKey: GAMIFICATION_QUERY_KEY });
}
