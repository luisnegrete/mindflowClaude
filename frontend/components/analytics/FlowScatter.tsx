'use client';

import { SessionDataPoint, FlowIndexResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  sessions: SessionDataPoint[];
  flowIndex: FlowIndexResponse;
}

const THRESHOLD = 3; // 1-2 = bajo, 3-5 = alto

const QUADRANTS = [
  {
    key: 'easy',
    label: 'Fácil',
    emoji: '😌',
    description: 'Tareas simples y placenteras',
    tip: 'Baja carga · Alto bienestar',
    bg: 'bg-green-50 dark:bg-green-950/40',
    border: 'border-green-200 dark:border-green-800',
    textColor: 'text-green-700 dark:text-green-300',
    barColor: 'bg-green-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad < THRESHOLD && s.happinessScore >= THRESHOLD,
  },
  {
    key: 'flow',
    label: 'Flujo',
    emoji: '⚡',
    description: 'Retador y satisfactorio — zona ideal',
    tip: 'Alta carga · Alto bienestar',
    bg: 'bg-indigo-50 dark:bg-indigo-950/40',
    border: 'border-indigo-300 dark:border-indigo-700',
    textColor: 'text-indigo-700 dark:text-indigo-300',
    barColor: 'bg-indigo-500',
    filter: (s: SessionDataPoint) => s.cognitiveLoad >= THRESHOLD && s.happinessScore >= THRESHOLD,
  },
  {
    key: 'disconnected',
    label: 'Desconectado',
    emoji: '😶',
    description: 'Sin reto ni motivación',
    tip: 'Baja carga · Bajo bienestar',
    bg: 'bg-gray-50 dark:bg-gray-800/60',
    border: 'border-gray-200 dark:border-gray-700',
    textColor: 'text-gray-500 dark:text-gray-400',
    barColor: 'bg-gray-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad < THRESHOLD && s.happinessScore < THRESHOLD,
  },
  {
    key: 'drained',
    label: 'Agotado',
    emoji: '😓',
    description: 'Tareas difíciles con bajo bienestar',
    tip: 'Alta carga · Bajo bienestar',
    bg: 'bg-orange-50 dark:bg-orange-950/40',
    border: 'border-orange-200 dark:border-orange-800',
    textColor: 'text-orange-700 dark:text-orange-300',
    barColor: 'bg-orange-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad >= THRESHOLD && s.happinessScore < THRESHOLD,
  },
];

export default function FlowScatter({ sessions, flowIndex }: Props) {
  if (sessions.length === 0) {
    return (
      <div className="flex items-center justify-center h-48 text-sm text-gray-400">
        Completa sesiones de enfoque para ver tu distribución
      </div>
    );
  }

  const total = sessions.length;

  const quads = QUADRANTS.map((q) => {
    const matched = sessions.filter(q.filter);
    const pct = total > 0 ? Math.round((matched.length / total) * 100) : 0;
    const avgMinutes = matched.length > 0
      ? Math.round(matched.reduce((s, x) => s + x.focusMinutes, 0) / matched.length)
      : 0;
    return { ...q, count: matched.length, pct, avgMinutes };
  });

  // Orden visual: fila superior [Fácil, Flujo] · fila inferior [Desconectado, Agotado]
  const topRow    = [quads[0], quads[1]]; // easy, flow
  const bottomRow = [quads[2], quads[3]]; // disconnected, drained

  return (
    <div className="space-y-4">
      {/* KPIs */}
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

      {/* Cuadrantes */}
      <div className="space-y-1.5">
        {/* Etiqueta eje Y */}
        <p className="text-xs text-gray-400 dark:text-gray-500 text-center">
          ↑ Bienestar alto
        </p>

        <div className="grid grid-cols-2 gap-1.5">
          {[...topRow, ...bottomRow].map((q) => (
            <div
              key={q.key}
              className={`rounded-xl border p-3 ${q.bg} ${q.border}`}
            >
              <div className="flex items-center justify-between mb-1">
                <span className="text-sm">{q.emoji}</span>
                <span className={`text-xs font-medium ${q.textColor}`}>{q.tip}</span>
              </div>
              <p className={`text-sm font-semibold ${q.textColor}`}>{q.label}</p>
              <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5 leading-tight">
                {q.description}
              </p>
              <div className="mt-2">
                <div className="flex justify-between text-xs text-gray-400 dark:text-gray-500 mb-1">
                  <span>{q.count} {q.count === 1 ? 'sesión' : 'sesiones'}</span>
                  <span className={`font-semibold ${q.textColor}`}>{q.pct}%</span>
                </div>
                <div className="h-1.5 rounded-full bg-gray-200 dark:bg-gray-700 overflow-hidden">
                  <div
                    className={`h-full rounded-full ${q.barColor} transition-all`}
                    style={{ width: `${q.pct}%` }}
                  />
                </div>
                {q.avgMinutes > 0 && (
                  <p className="text-xs text-gray-400 dark:text-gray-500 mt-1">
                    Prom. {formatMinutes(q.avgMinutes)} / sesión
                  </p>
                )}
              </div>
            </div>
          ))}
        </div>

        {/* Etiqueta eje Y inferior + eje X */}
        <p className="text-xs text-gray-400 dark:text-gray-500 text-center">
          ↓ Bienestar bajo
        </p>
        <div className="flex justify-between text-xs text-gray-400 dark:text-gray-500 px-1">
          <span>← Carga baja</span>
          <span>{total} sesiones (últimos 30 días)</span>
          <span>Carga alta →</span>
        </div>
      </div>
    </div>
  );
}
