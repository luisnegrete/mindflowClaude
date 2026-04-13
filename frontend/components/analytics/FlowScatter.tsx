'use client';

import {
  ScatterChart, Scatter, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer, ZAxis,
} from 'recharts';
import { SessionDataPoint, FlowIndexResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  sessions: SessionDataPoint[];
  flowIndex: FlowIndexResponse;
}

export default function FlowScatter({ sessions, flowIndex }: Props) {
  if (sessions.length === 0) {
    return (
      <div className="flex items-center justify-center h-48 text-sm text-gray-400">
        Completa sesiones de enfoque para ver el scatter
      </div>
    );
  }

  const scatterData = sessions.map((s) => ({
    x: s.cognitiveLoad,
    y: s.happinessScore,
    z: s.focusMinutes,
  }));

  return (
    <div className="space-y-3">
      {/* KPIs de Calidad de Enfoque */}
      <div className="grid grid-cols-3 gap-2 text-center">
        <div className="rounded-xl bg-indigo-50 dark:bg-indigo-950/40 px-3 py-2">
          <p className="text-lg font-bold text-indigo-600 dark:text-indigo-400">
            {flowIndex.flowIndex}
          </p>
          <p className="text-xs text-gray-500 dark:text-gray-400">Calidad de Enfoque</p>
        </div>
        <div className="rounded-xl bg-blue-50 dark:bg-blue-950/40 px-3 py-2">
          <p className="text-lg font-bold text-blue-600 dark:text-blue-400">
            {formatMinutes(flowIndex.avgFocusMinutes)}
          </p>
          <p className="text-xs text-gray-500 dark:text-gray-400">Prom. sesión</p>
        </div>
        <div className="rounded-xl bg-green-50 dark:bg-green-950/40 px-3 py-2">
          <p className="text-lg font-bold text-green-600 dark:text-green-400">
            {flowIndex.avgHappinessScore}/5
          </p>
          <p className="text-xs text-gray-500 dark:text-gray-400">Prom. bienestar</p>
        </div>
      </div>

      {/* Scatter plot */}
      <ResponsiveContainer width="100%" height={220}>
        <ScatterChart margin={{ top: 8, right: 8, bottom: 8, left: -10 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
          <XAxis
            type="number"
            dataKey="x"
            name="Carga cognitiva"
            domain={[0.5, 5.5]}
            ticks={[1, 2, 3, 4, 5]}
            tick={{ fontSize: 11 }}
            label={{ value: 'Carga cognitiva', position: 'insideBottom', offset: -4, fontSize: 11 }}
          />
          <YAxis
            type="number"
            dataKey="y"
            name="Bienestar"
            domain={[0.5, 5.5]}
            ticks={[1, 2, 3, 4, 5]}
            tick={{ fontSize: 11 }}
          />
          <ZAxis type="number" dataKey="z" range={[40, 200]} name="Minutos" />
          <Tooltip
            cursor={{ strokeDasharray: '3 3' }}
            formatter={(value, name) =>
              name === 'Minutos' ? [formatMinutes(Number(value)), name] : [`${value}`, String(name)]
            }
          />
          <Scatter data={scatterData} fill="#6366f1" fillOpacity={0.7} />
        </ScatterChart>
      </ResponsiveContainer>
      <p className="text-xs text-center text-gray-400 dark:text-gray-500">
        Tamaño del punto = duración de la sesión · {flowIndex.totalSessionsAnalyzed} sesiones (últimos 30 días)
      </p>
    </div>
  );
}