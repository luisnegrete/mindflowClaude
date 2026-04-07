import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { TaskResponse } from '@/lib/types';

export const INBOX_QUERY_KEY = ['tasks', 'RAW'] as const;

export function useInbox() {
  return useQuery<TaskResponse[]>({
    queryKey: INBOX_QUERY_KEY,
    queryFn: async () => {
      const { data } = await apiClient.get<TaskResponse[]>('/tasks', {
        params: { status: 'RAW' },
      });
      return data;
    },
  });
}