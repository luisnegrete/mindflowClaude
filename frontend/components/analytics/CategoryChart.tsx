'use client';

import { useEffect, useState } from 'react';
import { useTranslations } from 'next-intl';
import {
  PieChart, Pie, Tooltip, ResponsiveContainer,
} from 'recharts';
import { CategoryAnalyticsResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';
import AnalyticsTaskModal from './AnalyticsTaskModal';

const SYSTEM_CAT_KEYS = ['cat_1', 'cat_2', 'cat_3', 'cat_4', 'cat_5', 'cat_6', 'cat_7', 'cat_8'] as const;

interface Props {
  data: CategoryAnalyticsResponse[];
}

export default function CategoryChart({ data }: Props) {
  const t = useTranslations('analytics');
  const tCat = useTranslations('categories');
  const [mounted, setMounted] = useState(false);
  const [selected, setSelected] = useState<CategoryAnalyticsResponse | null>(null);
  useEffect(() => setMounted(true), []);

  function catName(id: number | null, fallback: string) {
    if (id !== null && id >= 1 && id <= 8) return tCat(SYSTEM_CAT_KEYS[id - 1]);
    return fallback;
  }

  const filtered = data.filter((c) => c.tasksCompleted > 0);

  if (filtered.length === 0) {
    return (
      <div className="flex-1 flex items-center justify-center min-h-[12rem] text-sm text-gray-400">
        {t('noData')}
      </div>
    );
  }

  const total = filtered.reduce((sum, c) => sum + c.tasksCompleted, 0);
  const totalMinutes = filtered.reduce((sum, c) => sum + c.totalFocusMinutes, 0);

  const pieData = filtered.map((c) => ({
    name: catName(c.categoryId, c.name),
    value: c.tasksCompleted,
    fill: c.colorCode,
    focusMinutes: c.totalFocusMinutes,
    category: c,
  }));

  return (
    <>
    <div className="flex flex-col gap-4 flex-1 min-h-0">
      {/* Donut con label central */}
      <div className="relative" style={{ height: 220 }}>
        {mounted && (
          <ResponsiveContainer width="100%" height="100%" minWidth={0}>
            <PieChart>
              <Pie
                data={pieData}
                dataKey="value"
                nameKey="name"
                cx="50%"
                cy="50%"
                innerRadius={62}
                outerRadius={90}
                paddingAngle={3}
                stroke="none"
                style={{ cursor: 'pointer' }}
                onClick={(entry: { category: CategoryAnalyticsResponse }) => setSelected(entry.category)}
              />
              <Tooltip
                cursor={false}
                wrapperStyle={{ zIndex: 50 }}
                formatter={(value, name, props) => [
                  `${value} ${t('tasks')} · ${formatMinutes((props.payload as { focusMinutes: number }).focusMinutes)}`,
                  name,
                ]}
              />
            </PieChart>
          </ResponsiveContainer>
        )}

        {/* Label central */}
        <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
          <span className="text-2xl font-bold text-gray-800 dark:text-gray-100">{total}</span>
          <span className="text-xs text-gray-400 dark:text-gray-500">{t('tasks')}</span>
          <span className="text-xs font-medium text-gray-500 dark:text-gray-400 mt-0.5">
            {formatMinutes(totalMinutes)}
          </span>
        </div>
      </div>

      {/* Lista de categorías */}
      <div className="space-y-2">
        {filtered
          .slice()
          .sort((a, b) => b.tasksCompleted - a.tasksCompleted)
          .map((c) => {
            const pct = Math.round((c.tasksCompleted / total) * 100);
            return (
              <button
                key={c.categoryId ?? 'uncategorized'}
                onClick={() => setSelected(c)}
                className="w-full text-left group hover:opacity-80 transition-opacity"
              >
                <div className="flex items-center justify-between text-xs mb-1">
                  <div className="flex items-center gap-1.5 min-w-0">
                    <span
                      className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                      style={{ backgroundColor: c.colorCode }}
                    />
                    <span className="truncate font-medium text-gray-700 dark:text-gray-300 group-hover:underline">
                      {catName(c.categoryId, c.name)}
                    </span>
                  </div>
                  <div className="flex items-center gap-2 flex-shrink-0 ml-2">
                    <span className="text-gray-400 dark:text-gray-500">
                      {formatMinutes(c.totalFocusMinutes)}
                    </span>
                    <span className="font-semibold text-gray-600 dark:text-gray-300 w-8 text-right">
                      {pct}%
                    </span>
                  </div>
                </div>
                <div className="h-1 rounded-full bg-gray-100 dark:bg-gray-800 overflow-hidden">
                  <div
                    className="h-full rounded-full transition-all"
                    style={{ width: `${pct}%`, backgroundColor: c.colorCode }}
                  />
                </div>
              </button>
            );
          })}
      </div>
    </div>

    {selected && (
      <AnalyticsTaskModal
        title={catName(selected.categoryId, selected.name)}
        tasks={selected.tasks ?? []}
        accentColor={selected.colorCode}
        onClose={() => setSelected(null)}
      />
    )}
    </>
  );
}
