'use client';

import {
  PieChart, Pie, Tooltip, Legend, ResponsiveContainer,
} from 'recharts';
import { CategoryAnalyticsResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  data: CategoryAnalyticsResponse[];
}

export default function CategoryChart({ data }: Props) {
  const filtered = data.filter((c) => c.tasksCompleted > 0);

  if (filtered.length === 0) {
    return (
      <div className="flex items-center justify-center h-48 text-sm text-gray-400">
        Completa tareas con categoría para ver el desglose
      </div>
    );
  }

  const pieData = filtered.map((c) => ({
    name: c.name,
    value: c.tasksCompleted,
    fill: c.colorCode,
    focusMinutes: c.totalFocusMinutes,
  }));

  return (
    <ResponsiveContainer width="100%" height={260}>
      <PieChart>
        <Pie
          data={pieData}
          dataKey="value"
          nameKey="name"
          cx="50%"
          cy="45%"
          innerRadius={55}
          outerRadius={90}
          paddingAngle={3}
        />
        <Tooltip
          formatter={(value, name, props) => [
            `${value} tareas · Tiempo invertido: ${formatMinutes((props.payload as { focusMinutes: number }).focusMinutes)}`,
            name,
          ]}
        />
        <Legend
          iconType="circle"
          iconSize={8}
          wrapperStyle={{ fontSize: 12 }}
        />
      </PieChart>
    </ResponsiveContainer>
  );
}