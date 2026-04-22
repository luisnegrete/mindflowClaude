'use client';

import { useTranslations } from 'next-intl';
import { AnalyticsTaskSummary } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  title: string;
  tasks: AnalyticsTaskSummary[];
  accentColor?: string;
  onClose: () => void;
}

const STATUS_STYLE: Record<string, string> = {
  COMPLETED:   'bg-green-100 text-green-700 dark:bg-green-900/50 dark:text-green-300',
  PENDING:     'bg-gray-100 text-gray-600 dark:bg-gray-700 dark:text-gray-300',
  IN_PROGRESS: 'bg-brand-100 text-brand-700 dark:bg-brand-900/50 dark:text-brand-300',
  PAUSED:      'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/50 dark:text-yellow-300',
};

export default function AnalyticsTaskModal({ title, tasks, accentColor, onClose }: Props) {
  const t = useTranslations('analytics');

  const statusLabel = (s: string) => {
    const key = `taskStatus${s.charAt(0) + s.slice(1).toLowerCase().replace(/_([a-z])/g, (_, c) => c.toUpperCase())}` as
      'taskStatusCompleted' | 'taskStatusPending' | 'taskStatusInProgress' | 'taskStatusPaused';
    const map: Record<string, string> = {
      COMPLETED: t('taskStatusCompleted'),
      PENDING: t('taskStatusPending'),
      IN_PROGRESS: t('taskStatusInProgress'),
      PAUSED: t('taskStatusPaused'),
    };
    return map[s] ?? s;
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/40 backdrop-blur-sm px-4 pb-4 sm:pb-0"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-2xl bg-white dark:bg-gray-900 shadow-xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-4 py-3 border-b border-gray-100 dark:border-gray-800 flex items-center justify-between">
          <p
            className="text-sm font-semibold text-gray-800 dark:text-gray-100 truncate pr-2"
            style={accentColor ? { color: accentColor } : undefined}
          >
            {title}
          </p>
          <button
            onClick={onClose}
            className="shrink-0 text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 text-lg leading-none"
          >
            ×
          </button>
        </div>

        {/* List */}
        <div className="max-h-80 overflow-y-auto divide-y divide-gray-100 dark:divide-gray-800">
          {tasks.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-8">{t('taskListEmpty')}</p>
          ) : (
            tasks.map((task) => (
              <div key={task.taskId} className="px-4 py-3 flex items-start gap-3">
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-800 dark:text-gray-100 truncate">
                    {task.title}
                  </p>
                  <div className="flex items-center gap-2 mt-1 text-xs text-gray-400 dark:text-gray-500 flex-wrap">
                    {task.estimatedMinutes != null && task.estimatedMinutes > 0 && (
                      <span>{t('taskListEstimated', { time: formatMinutes(task.estimatedMinutes) })}</span>
                    )}
                    {task.focusElapsedSeconds > 0 && (
                      <>
                        <span>·</span>
                        <span>{t('taskListActual', { time: formatMinutes(Math.ceil(task.focusElapsedSeconds / 60)) })}</span>
                      </>
                    )}
                  </div>
                </div>
                <span className={`shrink-0 text-xs font-medium px-2 py-0.5 rounded-full ${STATUS_STYLE[task.status] ?? 'bg-gray-100 text-gray-600'}`}>
                  {statusLabel(task.status)}
                </span>
              </div>
            ))
          )}
        </div>

        {/* Footer */}
        <div className="px-4 py-3 border-t border-gray-100 dark:border-gray-800">
          <button
            onClick={onClose}
            className="w-full rounded-lg bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 text-sm font-medium py-2 transition-colors"
          >
            {t('taskListClose')}
          </button>
        </div>
      </div>
    </div>
  );
}
