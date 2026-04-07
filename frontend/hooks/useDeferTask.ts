import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { TaskResponse } from '@/lib/types';
import { INBOX_QUERY_KEY } from './useInbox';

export const OVERDUE_QUERY_KEY = ['planning', 'overdue'] as const;

export function useDeferTask() {
  const queryClient = useQueryClient();

  return useMutation<TaskResponse, Error, number>({
    mutationFn: async (taskId) => {
      const { data } = await apiClient.post<TaskResponse>(
        `/planning/tasks/${taskId}/defer`,
      );
      return data;
    },

    onMutate: async (taskId) => {
      await queryClient.cancelQueries({ queryKey: OVERDUE_QUERY_KEY });
      await queryClient.cancelQueries({ queryKey: INBOX_QUERY_KEY });

      const previousOverdue = queryClient.getQueryData<TaskResponse[]>(OVERDUE_QUERY_KEY);

      // Quitar de rezagadas optimistamente
      queryClient.setQueryData<TaskResponse[]>(OVERDUE_QUERY_KEY, (old = []) =>
        old.filter((t) => t.taskId !== taskId),
      );

      return { previousOverdue };
    },

    onError: (_err, _taskId, context) => {
      const ctx = context as { previousOverdue?: TaskResponse[] };
      if (ctx?.previousOverdue !== undefined)
        queryClient.setQueryData(OVERDUE_QUERY_KEY, ctx.previousOverdue);
    },

    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: OVERDUE_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    },
  });
}