'use client';

import { useState } from 'react';
import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { TaskResponse } from '@/lib/types';
import TaskEditPanel from '@/components/inbox/TaskEditPanel';

interface Props {
  task: TaskResponse;
  weekDate: string;
  nnCount: number;
}

export default function WeeklyTaskCard({ task, weekDate, nnCount }: Props) {
  const [editing, setEditing] = useState(false);

  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: `task-${task.taskId}`,
    data: { task, weekDate },
  });

  return (
    <>
      <div
        ref={setNodeRef}
        style={{
          transform: CSS.Translate.toString(transform),
          opacity: isDragging ? 0.4 : 1,
        }}
        {...attributes}
        className="flex items-center gap-2 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-2 py-2 text-sm select-none"
      >
        {/* Drag handle — único elemento que activa dnd-kit */}
        <span
          {...listeners}
          className="shrink-0 cursor-grab active:cursor-grabbing touch-none text-gray-300 dark:text-gray-600 hover:text-gray-500"
          aria-label="Arrastrar tarea"
        >
          <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5" fill="currentColor" viewBox="0 0 24 24">
            <circle cx="9" cy="6" r="1.5" /><circle cx="15" cy="6" r="1.5" />
            <circle cx="9" cy="12" r="1.5" /><circle cx="15" cy="12" r="1.5" />
            <circle cx="9" cy="18" r="1.5" /><circle cx="15" cy="18" r="1.5" />
          </svg>
        </span>

        {task.isNonNegotiable && (
          <span title="No Negociable" className="shrink-0 h-2 w-2 rounded-full bg-orange-500" />
        )}

        {/* Título — clic abre el panel de edición */}
        <span
          className="truncate flex-1 cursor-pointer hover:text-blue-600 dark:hover:text-blue-400 transition-colors"
          onClick={() => setEditing((v) => !v)}
        >
          {task.title}
        </span>

        {task.estimatedMinutes > 0 && (
          <span className="shrink-0 text-xs text-gray-400">{task.estimatedMinutes}m</span>
        )}
      </div>

      {editing && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/30 dark:bg-black/50"
          onClick={() => setEditing(false)}
        >
          <div
            className="w-full max-w-sm"
            onClick={(e) => e.stopPropagation()}
          >
            <TaskEditPanel
              task={task}
              onClose={() => setEditing(false)}
              nnLimitReached={nnCount >= 3 && !task.isNonNegotiable}
            />
          </div>
        </div>
      )}
    </>
  );
}