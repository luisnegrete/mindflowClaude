import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import { WeekAssignRequest, WeeklyContainerResponse, TaskResponse } from '@/lib/types';
import { weeklyQueryKey } from './useWeeklyContainer';
import { INBOX_QUERY_KEY } from './useInbox';

interface AssignParams {
  taskId: number;
  weekDate: string;
  targetDate?: string;
}

export function useAssignToWeek() {
  const queryClient = useQueryClient();

  return useMutation<TaskResponse, Error, AssignParams>({
    mutationFn: async ({ taskId, weekDate, targetDate }) => {
      const body: WeekAssignRequest = { weekDate, ...(targetDate && { targetDate }) };
      const { data } = await apiClient.put<TaskResponse>(
        `/planning/tasks/${taskId}/week`,
        body,
      );
      return data;
    },

    onMutate: async ({ taskId, weekDate, targetDate }) => {
      const qKey = weeklyQueryKey(weekDate);
      await queryClient.cancelQueries({ queryKey: qKey });
      await queryClient.cancelQueries({ queryKey: INBOX_QUERY_KEY });

      const previousWeek = queryClient.getQueryData<WeeklyContainerResponse>(qKey);
      const previousInbox = queryClient.getQueryData<TaskResponse[]>(INBOX_QUERY_KEY);

      // Buscar la tarea en el inbox
      const task = previousInbox?.find((t) => t.taskId === taskId);

      if (task) {
        // Quitar del inbox
        queryClient.setQueryData<TaskResponse[]>(INBOX_QUERY_KEY, (old = []) =>
          old.filter((t) => t.taskId !== taskId),
        );

        // Agregar al contenedor semanal con estado PENDING y targetDate asignado
        const updatedTask: TaskResponse = {
          ...task,
          status: 'PENDING',
          targetDate: targetDate ?? null,
        };

        queryClient.setQueryData<WeeklyContainerResponse>(qKey, (old) => {
          if (!old) return old;
          return {
            ...old,
            totalTasks: old.totalTasks + 1,
            tasks: [...old.tasks, updatedTask],
          };
        });
      }

      return { previousWeek, previousInbox };
    },

    onError: (_err, { weekDate }, context) => {
      const ctx = context as {
        previousWeek?: WeeklyContainerResponse;
        previousInbox?: TaskResponse[];
      };
      if (ctx?.previousWeek !== undefined)
        queryClient.setQueryData(weeklyQueryKey(weekDate), ctx.previousWeek);
      if (ctx?.previousInbox !== undefined)
        queryClient.setQueryData(INBOX_QUERY_KEY, ctx.previousInbox);
    },

    onSettled: (_data, _err, { weekDate }) => {
      queryClient.invalidateQueries({ queryKey: weeklyQueryKey(weekDate) });
      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    },
  });
}