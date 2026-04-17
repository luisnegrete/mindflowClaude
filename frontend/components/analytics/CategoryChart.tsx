'use client';

import { useEffect, useState } from 'react';
import {
  PieChart, Pie, Tooltip, ResponsiveContainer,
} from 'recharts';
import { CategoryAnalyticsResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  data: CategoryAnalyticsResponse[];
}

export default function CategoryChart({ data }: Props) {
  const [mounted, setMounted] = useState(false);
  useEffect(() => setMounted(true), []);

  const filtered = data.filter((c) => c.tasksCompleted > 0);

  if (filtered.length === 0) {
    return (
      <div className="flex-1 flex items-center justify-center min-h-[12rem] text-sm text-gray-400">
        Completa tareas para ver el desglose por categoría
      </div>
    );
  }

  const total = filtered.reduce((sum, c) => sum + c.tasksCompleted, 0);
  const totalMinutes = filtered.reduce((sum, c) => sum + c.totalFocusMinutes, 0);

  const pieData = filtered.map((c) => ({
    name: c.name,
    value: c.tasksCompleted,
    fill: c.colorCode,
    focusMinutes: c.totalFocusMinutes,
  }));

  return (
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
              />
              <Tooltip
                cursor={false}
                formatter={(value, name, props) => [
                  `${value} tareas · ${formatMinutes((props.payload as { focusMinutes: number }).focusMinutes)}`,
                  name,
                ]}
              />
            </PieChart>
          </ResponsiveContainer>
        )}

        {/* Label central */}
        <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
          <span className="text-2xl font-bold text-gray-800 dark:text-gray-100">{total}</span>
          <span className="text-xs text-gray-400 dark:text-gray-500">tareas</span>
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
              <div key={c.categoryId ?? 'uncategorized'}>
                <div className="flex items-center justify-between text-xs mb-1">
                  <div className="flex items-center gap-1.5 min-w-0">
                    <span
                      className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                      style={{ backgroundColor: c.colorCode }}
                    />
                    <span className="truncate font-medium text-gray-700 dark:text-gray-300">
                      {c.name}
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
              </div>
            );
          })}
      </div>
    </div>
  );
}
