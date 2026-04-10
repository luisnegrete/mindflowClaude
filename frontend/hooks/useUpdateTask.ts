import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { TaskResponse, TaskUpdateRequest } from '@/lib/types';
import { INBOX_QUERY_KEY } from './useInbox';

interface UpdateParams {
  taskId: number;
  data: TaskUpdateRequest;
}

export function useUpdateTask() {
  const queryClient = useQueryClient();

  return useMutation<TaskResponse, Error, UpdateParams>({
    mutationFn: async ({ taskId, data }) => {
      const { data: response } = await apiClient.put<TaskResponse>(`/tasks/${taskId}`, data);
      return response;
    },

    // Optimistic: actualizar el task en el cache del Inbox inmediatamente
    onMutate: async ({ taskId, data }) => {
      await queryClient.cancelQueries({ queryKey: INBOX_QUERY_KEY });
      const previous = queryClient.getQueryData<TaskResponse[]>(INBOX_QUERY_KEY);

      queryClient.setQueryData<TaskResponse[]>(INBOX_QUERY_KEY, (old = []) =>
        old.map((t) =>
          t.taskId === taskId
            ? {
                ...t,
                title: data.title,
                description: data.description ?? t.description,
                priority: data.priority !== undefined ? data.priority : t.priority,
                isNonNegotiable: data.isNonNegotiable ?? t.isNonNegotiable,
                estimatedMinutes: data.estimatedMinutes !== undefined
                  ? (data.estimatedMinutes ?? 0)
                  : t.estimatedMinutes,
                categoryId: data.categoryId !== undefined ? data.categoryId : t.categoryId,
              }
            : t,
        ),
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
      queryClient.invalidateQueries({ queryKey: ['planning', 'week'] });
    },
  });
}