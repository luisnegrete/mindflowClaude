'use client';

import { useDroppable } from '@dnd-kit/core';
import { TaskResponse } from '@/lib/types';
import { formatDayLabel, isToday, isPast, toISODate } from '@/lib/dates';
import WeeklyTaskCard from './WeeklyTaskCard';

interface Props {
  date: Date;
  tasks: TaskResponse[];
  weekDate: string;
}

export default function DayColumn({ date, tasks, weekDate }: Props) {
  const dateStr = toISODate(date);
  const today = isToday(date);
  const past = isPast(date);
  const nnCount = tasks.filter((t) => t.isNonNegotiable).length;

  const { setNodeRef, isOver } = useDroppable({
    id: `day-${dateStr}`,
    data: { targetDate: dateStr, weekDate },
    disabled: past,
  });

  return (
    <div className="flex flex-col min-w-[140px] flex-1">
      {/* Header del día */}
      <div className={`mb-2 px-1 ${today ? 'text-blue-600 dark:text-blue-400' : past ? 'text-gray-300 dark:text-gray-600' : 'text-gray-500 dark:text-gray-400'}`}>
        <p className={`text-xs font-semibold uppercase tracking-wide capitalize ${today ? 'font-bold' : ''}`}>
          {formatDayLabel(date)}
        </p>
        {/* Contador No Negociables */}
        <p className="text-xs mt-0.5">
          <span className={nnCount >= 3 ? 'text-orange-500 font-semibold' : 'text-gray-400'}>
            NN {nnCount}/3
          </span>
        </p>
      </div>

      {/* Zona droppable */}
      <div
        ref={setNodeRef}
        className={`flex-1 min-h-[120px] rounded-xl p-2 space-y-2 transition-colors ${
          past
            ? 'bg-gray-50 dark:bg-gray-800/30 border border-gray-100 dark:border-gray-800 opacity-60'
            : isOver
            ? 'bg-blue-50 dark:bg-blue-950 border-2 border-blue-400 border-dashed'
            : 'bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700'
        }`}
      >
        {tasks.length === 0 && !isOver && !past && (
          <p className="text-xs text-gray-300 dark:text-gray-600 text-center pt-3">
            Arrastra aquí
          </p>
        )}
        {tasks.map((task) => (
          <WeeklyTaskCard key={task.taskId} task={task} weekDate={weekDate} nnCount={nnCount} />
        ))}
      </div>
    </div>
  );
}