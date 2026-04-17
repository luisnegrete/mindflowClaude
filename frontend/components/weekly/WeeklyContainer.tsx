'use client';

import { useTranslations } from 'next-intl';
import { useWeeklyContainer } from '@/hooks/useWeeklyContainer';
import { toISODate, addDays, getWeekDays, getMondayOf, formatMinutes } from '@/lib/dates';
import DayColumn from './DayColumn';
import { TaskResponse } from '@/lib/types';

interface Props {
  weekDate: string;
  onWeekChange: (weekDate: string) => void;
}

export default function WeeklyContainer({ weekDate, onWeekChange }: Props) {
  const t = useTranslations('weekly');
  const weekDays = getWeekDays(new Date(weekDate + 'T00:00:00'));
  const { data, isLoading, isError } = useWeeklyContainer(weekDate);

  function prevWeek() {
    onWeekChange(toISODate(addDays(new Date(weekDate + 'T00:00:00'), -7)));
  }

  function nextWeek() {
    onWeekChange(toISODate(addDays(new Date(weekDate + 'T00:00:00'), 7)));
  }

  const currentWeek = toISODate(getMondayOf(new Date()));
  const isCurrentWeek = weekDate === currentWeek;

  function goToCurrentWeek() {
    onWeekChange(currentWeek);
  }

  function tasksForDay(dateStr: string): TaskResponse[] {
    return (data?.tasks ?? []).filter((t) => t.targetDate === dateStr);
  }

  const unassigned = (data?.tasks ?? []).filter((t) => !t.targetDate);

  return (
    <div>
      {/* Navegación de semana */}
      <div className="flex items-center gap-3 mb-4">
        <button
          onClick={prevWeek}
          className="text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
          aria-label={t('previousWeek')}
        >
          ←
        </button>
        <span className="text-xs text-gray-500">{weekDate}</span>
        <button
          onClick={nextWeek}
          className="text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
          aria-label={t('nextWeek')}
        >
          →
        </button>

        {!isCurrentWeek && (
          <button
            onClick={goToCurrentWeek}
            className="text-xs text-brand-500 hover:text-brand-700 dark:hover:text-brand-300 transition-colors underline underline-offset-2"
          >
            {t('currentWeek')}
          </button>
        )}

        {data && (
          <span className="ml-auto text-xs text-gray-400">
            {t('statsLine', { tasks: data.totalTasks, time: formatMinutes(data.totalEstimatedMinutes), nn: data.nonNegotiableCount })}
          </span>
        )}
      </div>

      {/* Skeleton */}
      {isLoading && (
        <div className="flex gap-3 overflow-x-auto pb-2">
          {Array.from({ length: 7 }).map((_, i) => (
            <div key={i} className="min-w-[140px] flex-1 h-40 rounded-xl bg-gray-100 dark:bg-gray-800 animate-pulse" />
          ))}
        </div>
      )}

      {isError && (
        <p className="text-sm text-red-500">{t('noTasks')}</p>
      )}

      {/* Columnas */}
      {!isLoading && !isError && (
        <>
          <div className="flex gap-3 overflow-x-auto pb-2">
            {weekDays.map((day) => {
              const dateStr = toISODate(day);
              return (
                <DayColumn
                  key={dateStr}
                  date={day}
                  tasks={tasksForDay(dateStr)}
                  weekDate={weekDate}
                />
              );
            })}
          </div>

          {unassigned.length > 0 && (
            <div className="mt-4">
              <p className="text-xs text-gray-400 mb-2">{t('unassigned')}</p>
              <div className="flex flex-wrap gap-2">
                {unassigned.map((task) => (
                  <div
                    key={task.taskId}
                    className="rounded-lg border border-dashed border-gray-300 dark:border-gray-600 px-3 py-2 text-sm text-gray-500"
                  >
                    {task.title}
                  </div>
                ))}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
}