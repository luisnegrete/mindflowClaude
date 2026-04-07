'use client';

import { useOverdueTasks } from '@/hooks/useOverdueTasks';
import { useDeferTask } from '@/hooks/useDeferTask';
import { TaskResponse } from '@/lib/types';

export default function OverdueTasks() {
  const { data: tasks, isLoading } = useOverdueTasks();
  const { mutate: defer, isPending } = useDeferTask();

  if (isLoading || !tasks || tasks.length === 0) return null;

  const statusLabel: Record<string, string> = {
    PENDING: 'Pendiente',
    IN_PROGRESS: 'En progreso',
    PAUSED: 'Pausada',
  };

  return (
    <div>
      <h2 className="text-xs font-semibold uppercase tracking-widest text-amber-500 dark:text-amber-400 mb-3">
        Rezagadas de semanas anteriores
      </h2>
      <div className="space-y-2">
        {tasks.map((task: TaskResponse) => (
          <div
            key={task.taskId}
            className="flex items-center justify-between gap-3 rounded-xl border border-amber-200 dark:border-amber-900 bg-amber-50 dark:bg-amber-950/40 px-4 py-3"
          >
            <div className="min-w-0">
              <p className="text-sm truncate">{task.title}</p>
              <p className="text-xs text-amber-600 dark:text-amber-400 mt-0.5">
                {statusLabel[task.status] ?? task.status}
                {task.planningWeek && (
                  <span className="ml-2 text-gray-400">· semana del {task.planningWeek}</span>
                )}
              </p>
            </div>
            <button
              onClick={() => defer(task.taskId)}
              disabled={isPending}
              className="shrink-0 rounded-lg border border-amber-300 dark:border-amber-700 bg-white dark:bg-gray-900 px-3 py-1 text-xs font-medium text-amber-700 dark:text-amber-300 hover:bg-amber-100 dark:hover:bg-amber-900 transition-colors disabled:opacity-50"
            >
              Retomar
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}