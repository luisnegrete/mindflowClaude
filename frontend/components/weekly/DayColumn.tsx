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
  const DAILY_CAPACITY = 480;
  const totalMinutes = tasks.reduce((sum, t) => {
    const mins = t.status === 'COMPLETED'
      ? (t.focusElapsedSeconds > 0 ? Math.ceil(t.focusElapsedSeconds / 60) : (t.estimatedMinutes ?? 0))
      : (t.estimatedMinutes ?? 0);
    return sum + mins;
  }, 0);
  const availableMinutes = Math.max(0, DAILY_CAPACITY - totalMinutes);
  const usedPct = Math.min(100, Math.round((totalMinutes / DAILY_CAPACITY) * 100));

  function formatMinutes(min: number): string {
    if (min === 0) return '0m';
    const h = Math.floor(min / 60);
    const m = min % 60;
    return h > 0 ? (m > 0 ? `${h}h ${m}m` : `${h}h`) : `${m}m`;
  }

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

        {/* Tiempo disponible */}
        {tasks.length > 0 && (
          <div className="mt-1.5 space-y-1">
            <div className="flex items-center justify-between text-xs">
              <span className="text-gray-400 dark:text-gray-500">Disponible</span>
              <span className={`font-medium ${
                availableMinutes === 0
                  ? 'text-red-500 dark:text-red-400'
                  : availableMinutes <= 60
                  ? 'text-orange-500 dark:text-orange-400'
                  : 'text-green-600 dark:text-green-400'
              }`}>
                {formatMinutes(availableMinutes)}
              </span>
            </div>
            <div className="h-1 rounded-full bg-gray-200 dark:bg-gray-700 overflow-hidden">
              <div
                className={`h-full rounded-full transition-all ${
                  usedPct >= 100
                    ? 'bg-red-500'
                    : usedPct >= 85
                    ? 'bg-orange-400'
                    : 'bg-blue-500'
                }`}
                style={{ width: `${usedPct}%` }}
              />
            </div>
          </div>
        )}
      </div>

      {/* Zona droppable */}
      <div
        ref={setNodeRef}
        className={`flex-1 min-h-[120px] rounded-xl p-2 space-y-2 transition-colors ${
          past
            ? 'bg-gray-100 dark:bg-gray-800/30 border border-gray-200 dark:border-gray-800 opacity-60'
            : isOver
            ? 'bg-blue-50 dark:bg-blue-950 border-2 border-blue-400 border-dashed'
            : 'bg-gray-200 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700'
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