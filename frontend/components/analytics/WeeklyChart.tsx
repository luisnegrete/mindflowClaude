'use client';

import { useEffect, useState } from 'react';
import { useTranslations, useLocale } from 'next-intl';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip,
  Legend, ResponsiveContainer,
} from 'recharts';
import { WeeklyIntentionResponse, AnalyticsTaskSummary } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';
import AnalyticsTaskModal from './AnalyticsTaskModal';

interface Props {
  weeks: (WeeklyIntentionResponse | undefined)[];
}

interface DrillDown {
  label: string;
  tasks: AnalyticsTaskSummary[];
}

interface ChartEntry {
  semana: string;
  weekStart: string;
  planned: number;
  completed: number;
  minPlanned: number;
  minActual: number;
  tasks: AnalyticsTaskSummary[];
}

export default function WeeklyChart({ weeks }: Props) {
  const t = useTranslations('analytics');
  const locale = useLocale();
  const [mounted, setMounted] = useState(false);
  const [drillDown, setDrillDown] = useState<DrillDown | null>(null);
  useEffect(() => setMounted(true), []);

  const validWeeks = weeks.filter((w): w is WeeklyIntentionResponse => !!w);

  const data: ChartEntry[] = validWeeks.map((w) => ({
    semana: new Date(w.weekStart + 'T12:00:00').toLocaleDateString(locale, { day: 'numeric', month: 'short' }),
    weekStart: w.weekStart,
    planned: w.planned,
    completed: w.completed,
    minPlanned: w.totalPlannedMinutes,
    minActual: w.totalFocusMinutes,
    tasks: w.tasks ?? [],
  }));

  if (data.length === 0) {
    return (
      <div className="flex items-center justify-center h-48 text-sm text-gray-400">
        {t('noWeeklyData')}
      </div>
    );
  }

  return (
    <>
      <div className="space-y-6">
        {/* Tareas: planificadas vs completadas */}
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-gray-500 dark:text-gray-400 mb-3">
            {t('tasksChartTitle')}
          </p>
          {mounted && (
            <ResponsiveContainer width="100%" height={200} minWidth={0}>
              <BarChart data={data} barGap={4}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="semana" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} allowDecimals={false} />
                <Tooltip
                  cursor={{ fill: 'rgba(99,102,241,0.06)' }}
                  content={({ active, payload, label }) => {
                    if (!active || !payload?.length) return null;
                    return (
                      <div className="rounded-lg border border-gray-200 bg-white dark:bg-gray-800 dark:border-gray-700 px-3 py-2 shadow-md text-xs space-y-1">
                        <p className="font-semibold text-gray-700 dark:text-gray-200 mb-1">
                          {t('weekOf', { date: String(label ?? '') })}
                        </p>
                        {payload.map((entry) => (
                          <div key={entry.name} className="flex items-center gap-2">
                            <span className="inline-block w-2 h-2 rounded-full flex-shrink-0" style={{ backgroundColor: entry.color }} />
                            <span className="text-gray-500 dark:text-gray-400">{entry.name}:</span>
                            <span className="font-medium text-gray-700 dark:text-gray-200">{entry.value} {t('tasks')}</span>
                          </div>
                        ))}
                        <p className="text-gray-400 dark:text-gray-500 pt-0.5">{t('weeklyDrillHint')}</p>
                      </div>
                    );
                  }}
                />
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Bar
                  dataKey="planned"
                  name={t('chartPlanned')}
                  fill="#93c5fd"
                  radius={[4, 4, 0, 0]}
                  style={{ cursor: 'pointer' }}
                  onClick={(entry: ChartEntry) =>
                    setDrillDown({ label: `${entry.semana} — ${t('chartPlanned')}`, tasks: entry.tasks ?? [] })
                  }
                />
                <Bar
                  dataKey="completed"
                  name={t('chartCompleted')}
                  fill="#3b82f6"
                  radius={[4, 4, 0, 0]}
                  style={{ cursor: 'pointer' }}
                  onClick={(entry: ChartEntry) =>
                    setDrillDown({
                      label: `${entry.semana} — ${t('chartCompleted')}`,
                      tasks: (entry.tasks ?? []).filter((task) => task.status === 'COMPLETED'),
                    })
                  }
                />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>

        {/* Minutos: planificados vs reales */}
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-gray-500 dark:text-gray-400 mb-3">
            {t('minutesChartTitle')}
          </p>
          {mounted && (
            <ResponsiveContainer width="100%" height={200} minWidth={0}>
              <BarChart data={data} barGap={4}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                <XAxis dataKey="semana" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip
                  cursor={{ fill: 'rgba(99,102,241,0.06)' }}
                  content={({ active, payload, label }) => {
                    if (!active || !payload?.length) return null;
                    return (
                      <div className="rounded-lg border border-gray-200 bg-white dark:bg-gray-800 dark:border-gray-700 px-3 py-2 shadow-md text-xs space-y-1">
                        <p className="font-semibold text-gray-700 dark:text-gray-200 mb-1">
                          {t('weekOf', { date: String(label ?? '') })}
                        </p>
                        {payload.map((entry) => (
                          <div key={entry.name} className="flex items-center gap-2">
                            <span className="inline-block w-2 h-2 rounded-full flex-shrink-0" style={{ backgroundColor: entry.color }} />
                            <span className="text-gray-500 dark:text-gray-400">
                              {entry.dataKey === 'minPlanned' ? t('chartEstimated') : t('chartActual')}
                            </span>
                            <span className="font-medium text-gray-700 dark:text-gray-200">{formatMinutes(Number(entry.value))}</span>
                          </div>
                        ))}
                        <p className="text-gray-400 dark:text-gray-500 pt-0.5">{t('weeklyDrillHint')}</p>
                      </div>
                    );
                  }}
                />
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Bar
                  dataKey="minPlanned"
                  name={t('chartMinPlanned')}
                  fill="#a5b4fc"
                  radius={[4, 4, 0, 0]}
                  style={{ cursor: 'pointer' }}
                  onClick={(entry: ChartEntry) =>
                    setDrillDown({
                      label: `${entry.semana} — ${t('chartMinPlanned')}`,
                      tasks: (entry.tasks ?? []).filter((task) => (task.estimatedMinutes ?? 0) > 0),
                    })
                  }
                />
                <Bar
                  dataKey="minActual"
                  name={t('chartMinActual')}
                  fill="#6366f1"
                  radius={[4, 4, 0, 0]}
                  style={{ cursor: 'pointer' }}
                  onClick={(entry: ChartEntry) =>
                    setDrillDown({
                      label: `${entry.semana} — ${t('chartMinActual')}`,
                      tasks: (entry.tasks ?? []).filter((task) => task.focusElapsedSeconds > 0),
                    })
                  }
                />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {drillDown && (
        <AnalyticsTaskModal
          title={drillDown.label}
          tasks={drillDown.tasks}
          onClose={() => setDrillDown(null)}
        />
      )}
    </>
  );
}
