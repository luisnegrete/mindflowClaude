import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { TaskResponse } from '@/lib/types';
import { OVERDUE_QUERY_KEY } from './useDeferTask';

export function useOverdueTasks() {
  return useQuery<TaskResponse[]>({
    queryKey: OVERDUE_QUERY_KEY,
    queryFn: async () => {
      const { data } = await apiClient.get<TaskResponse[]>('/planning/overdue');
      return data;
    },
  });
}