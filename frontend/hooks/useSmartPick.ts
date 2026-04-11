import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { SmartPickResponse } from '@/lib/types';

export const SMART_PICK_QUERY_KEY = ['planning', 'smart-pick'];

export function useSmartPick(enabled: boolean) {
  return useQuery<SmartPickResponse>({
    queryKey: SMART_PICK_QUERY_KEY,
    queryFn: async () => {
      const { data } = await apiClient.get<SmartPickResponse>('/planning/smart-pick');
      return data;
    },
    enabled,
    staleTime: 0, // siempre fresco al abrir el panel
  });
}