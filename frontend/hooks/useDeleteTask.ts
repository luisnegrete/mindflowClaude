import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { TaskResponse } from '@/lib/types';
import { INBOX_QUERY_KEY } from './useInbox';

export function useDeleteTask() {
  const queryClient = useQueryClient();

  return useMutation<void, Error, number>({
    mutationFn: async (taskId) => {
      await apiClient.delete(`/tasks/${taskId}`);
    },

    // Optimistic: quitar del cache inmediatamente
    onMutate: async (taskId) => {
      await queryClient.cancelQueries({ queryKey: INBOX_QUERY_KEY });
      const previous = queryClient.getQueryData<TaskResponse[]>(INBOX_QUERY_KEY);
      queryClient.setQueryData<TaskResponse[]>(INBOX_QUERY_KEY, (old = []) =>
        old.filter((t) => t.taskId !== taskId),
      );
      return { previous };
    },

    onError: (_err, _vars, context) => {
      const ctx = context as { previous: TaskResponse[] | undefined };
      if (ctx?.previous !== undefined) {
        queryClient.setQueryData(INBOX_QUERY_KEY, ctx.previous);
      }
    },

    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    },
  });
}