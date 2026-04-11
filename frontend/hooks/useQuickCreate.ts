import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { QuickTaskRequest, TaskResponse } from '@/lib/types';
import { INBOX_QUERY_KEY } from './useInbox';

export function useQuickCreate() {
  const queryClient = useQueryClient();

  return useMutation<TaskResponse, Error, QuickTaskRequest>({
    mutationFn: async (request) => {
      const { data } = await apiClient.post<TaskResponse>('/tasks/quick', request);
      return data;
    },

    // Optimistic UI: inserta la tarea en el cache antes de que el servidor responda
    onMutate: async (newTask) => {
      await queryClient.cancelQueries({ queryKey: INBOX_QUERY_KEY });

      const previous = queryClient.getQueryData<TaskResponse[]>(INBOX_QUERY_KEY);

      const optimistic: TaskResponse = {
        taskId: Date.now(), // id temporal
        title: newTask.title,
        description: null,
        status: 'RAW',
        priority: null,
        isNonNegotiable: false,
        estimatedMinutes: 0,
        targetDate: null,
        categoryId: null,
        rawData: newTask.rawData ?? null,
        createdAt: new Date().toISOString(),
        completedAt: null,
        parentTaskId: null,
        focusElapsedSeconds: 0,
      };

      queryClient.setQueryData<TaskResponse[]>(INBOX_QUERY_KEY, (old = []) => [
        optimistic,
        ...old,
      ]);

      return { previous };
    },

    // Si el servidor falla, revertimos el optimistic update
    onError: (_err, _vars, context) => {
      const ctx = context as { previous: TaskResponse[] | undefined };
      if (ctx?.previous !== undefined) {
        queryClient.setQueryData(INBOX_QUERY_KEY, ctx.previous);
      }
    },

    // Siempre sincronizamos con el servidor al terminar (éxito o error)
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    },
  });
}