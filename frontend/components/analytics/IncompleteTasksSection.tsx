'use client';

import { useState } from 'react';
import { useTranslations, useLocale } from 'next-intl';
import { IncompleteTaskResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

type StatusFilter = 'ALL' | 'IN_PROGRESS' | 'PAUSED' | 'PENDING';

interface Props {
  tasks: IncompleteTaskResponse[];
}

const STATUS_STYLE: Record<string, { bg: string; text: string }> = {
  IN_PROGRESS: { bg: 'bg-blue-100 dark:bg-blue-900/30', text: 'text-blue-700 dark:text-blue-300' },
  PAUSED:      { bg: 'bg-yellow-100 dark:bg-yellow-900/30', text: 'text-yellow-700 dark:text-yellow-300' },
  PENDING:     { bg: 'bg-gray-100 dark:bg-gray-800', text: 'text-gray-600 dark:text-gray-400' },
};

const PRIORITY_DOT: Record<string, string> = {
  HIGH:   'bg-red-500',
  MEDIUM: 'bg-yellow-400',
  LOW:    'bg-green-400',
};

export default function IncompleteTasksSection({ tasks }: Props) {
  const t = useTranslations('analytics');
  const locale = useLocale();
  const [filter, setFilter] = useState<StatusFilter>('ALL');

  const FILTERS: { key: StatusFilter; label: string }[] = [
    { key: 'ALL',         label: t('incompleteFilterAll') },
    { key: 'IN_PROGRESS', label: t('taskStatusInProgress') },
    { key: 'PAUSED',      label: t('taskStatusPaused') },
    { key: 'PENDING',     label: t('taskStatusPending') },
  ];

  const visible = filter === 'ALL' ? tasks : tasks.filter((t) => t.status === filter);

  function formatWeek(planningWeek: string | null): string {
    if (!planningWeek) return t('incompleteNoDate');
    const d = new Date(planningWeek + 'T12:00:00');
    return t('incompleteWeekOf', {
      date: d.toLocaleDateString(locale, { day: 'numeric', month: 'short' }),
    });
  }

  function statusLabel(status: string): string {
    const map: Record<string, string> = {
      IN_PROGRESS: t('taskStatusInProgress'),
      PAUSED:      t('taskStatusPaused'),
      PENDING:     t('taskStatusPending'),
    };
    return map[status] ?? status;
  }

  if (tasks.length === 0) {
    return (
      <div className="flex items-center justify-center h-32 text-sm text-gray-400">
        {t('incompleteEmpty')}
      </div>
    );
  }

  return (
    <div className="space-y-4">
      {/* Filtros */}
      <div className="flex flex-wrap gap-2">
        {FILTERS.map(({ key, label }) => {
          const count = key === 'ALL' ? tasks.length : tasks.filter((t) => t.status === key).length;
          const active = filter === key;
          return (
            <button
              key={key}
              onClick={() => setFilter(key)}
              className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium transition-colors ${
                active
                  ? 'bg-indigo-600 text-white'
                  : 'bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400 hover:bg-gray-200 dark:hover:bg-gray-700'
              }`}
            >
              {label}
              <span className={`rounded-full px-1.5 py-0.5 text-[10px] font-semibold ${active ? 'bg-white/20 text-white' : 'bg-gray-200 dark:bg-gray-700 text-gray-500 dark:text-gray-400'}`}>
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {/* Lista */}
      <div className="divide-y divide-gray-100 dark:divide-gray-800 max-h-[480px] overflow-y-auto">
        {visible.length === 0 ? (
          <p className="text-sm text-gray-400 py-6 text-center">{t('incompleteEmpty')}</p>
        ) : (
          visible.map((task) => {
            const style = STATUS_STYLE[task.status] ?? STATUS_STYLE.PENDING;
            return (
              <div key={task.taskId} className="flex items-start gap-3 py-3 px-1 group">
                {/* Dot de prioridad */}
                <span
                  className={`mt-1 w-2 h-2 rounded-full flex-shrink-0 ${task.priority ? PRIORITY_DOT[task.priority] : 'bg-gray-300'}`}
                />

                {/* Contenido principal */}
                <div className="flex-1 min-w-0 space-y-1">
                  <div className="flex items-center gap-2 flex-wrap">
                    <span className="text-sm font-medium text-gray-800 dark:text-gray-100 truncate">
                      {task.title}
                    </span>
                    {task.isNonNegotiable && (
                      <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-purple-100 dark:bg-purple-900/30 text-purple-700 dark:text-purple-300">
                        NN
                      </span>
                    )}
                  </div>

                  <div className="flex items-center gap-2 flex-wrap text-xs text-gray-400">
                    {/* Categoría */}
                    {task.colorCode && (
                      <span className="flex items-center gap-1">
                        <span
                          className="w-2 h-2 rounded-full flex-shrink-0"
                          style={{ backgroundColor: task.colorCode }}
                        />
                        <span>{task.categoryName ?? t('incompleteNoCategory')}</span>
                      </span>
                    )}
                    {/* Semana */}
                    <span className="text-gray-300 dark:text-gray-600">·</span>
                    <span>{formatWeek(task.planningWeek)}</span>
                    {/* Tiempo estimado */}
                    {(task.estimatedMinutes ?? 0) > 0 && (
                      <>
                        <span className="text-gray-300 dark:text-gray-600">·</span>
                        <span>{t('taskListEstimated', { time: formatMinutes(task.estimatedMinutes!) })}</span>
                      </>
                    )}
                    {/* Tiempo invertido */}
                    {task.focusElapsedSeconds > 0 && (
                      <>
                        <span className="text-gray-300 dark:text-gray-600">·</span>
                        <span>{t('taskListActual', { time: formatMinutes(Math.round(task.focusElapsedSeconds / 60)) })}</span>
                      </>
                    )}
                  </div>
                </div>

                {/* Badge de estado */}
                <span className={`flex-shrink-0 text-[11px] font-medium px-2 py-0.5 rounded-full ${style.bg} ${style.text}`}>
                  {statusLabel(task.status)}
                </span>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}
