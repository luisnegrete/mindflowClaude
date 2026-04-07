'use client';

import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { TaskResponse } from '@/lib/types';

interface Props {
  task: TaskResponse;
  weekDate: string;
}

export default function WeeklyTaskCard({ task, weekDate }: Props) {
  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: `task-${task.taskId}`,
    data: { task, weekDate },
  });

  const style = {
    transform: CSS.Translate.toString(transform),
    opacity: isDragging ? 0.4 : 1,
    cursor: isDragging ? 'grabbing' : 'grab',
  };

  return (
    <div
      ref={setNodeRef}
      style={style}
      {...listeners}
      {...attributes}
      className="flex items-center gap-2 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm select-none touch-none"
    >
      {task.isNonNegotiable && (
        <span
          title="No Negociable"
          className="shrink-0 h-2 w-2 rounded-full bg-orange-500"
        />
      )}
      <span className="truncate flex-1">{task.title}</span>
      {task.estimatedMinutes > 0 && (
        <span className="shrink-0 text-xs text-gray-400">{task.estimatedMinutes}m</span>
      )}
    </div>
  );
}