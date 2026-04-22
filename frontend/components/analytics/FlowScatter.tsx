'use client';

import { useState } from 'react';
import { useTranslations } from 'next-intl';
import { SessionDataPoint, FlowIndexResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  sessions: SessionDataPoint[];
  flowIndex: FlowIndexResponse;
}

const THRESHOLD = 3; // 1-2 = bajo, 3-5 = alto

const QUADRANT_META = [
  {
    key: 'easy',   emoji: '😌',
    bg: 'bg-green-50 dark:bg-green-950/40', border: 'border-green-200 dark:border-green-800',
    textColor: 'text-green-700 dark:text-green-300', barColor: 'bg-green-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad < THRESHOLD && s.happinessScore >= THRESHOLD,
  },
  {
    key: 'flow',   emoji: '⚡',
    bg: 'bg-brand-50 dark:bg-brand-950/40', border: 'border-brand-300 dark:border-brand-700',
    textColor: 'text-brand-700 dark:text-brand-300', barColor: 'bg-brand-500',
    filter: (s: SessionDataPoint) => s.cognitiveLoad >= THRESHOLD && s.happinessScore >= THRESHOLD,
  },
  {
    key: 'disconnected', emoji: '😶',
    bg: 'bg-gray-50 dark:bg-gray-800/60', border: 'border-gray-200 dark:border-gray-700',
    textColor: 'text-gray-500 dark:text-gray-400', barColor: 'bg-gray-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad < THRESHOLD && s.happinessScore < THRESHOLD,
  },
  {
    key: 'drained', emoji: '😓',
    bg: 'bg-orange-50 dark:bg-orange-950/40', border: 'border-orange-200 dark:border-orange-800',
    textColor: 'text-orange-700 dark:text-orange-300', barColor: 'bg-orange-400',
    filter: (s: SessionDataPoint) => s.cognitiveLoad >= THRESHOLD && s.happinessScore < THRESHOLD,
  },
] as const;

interface DrillDown {
  label: string;
  emoji: string;
  sessions: SessionDataPoint[];
  textColor: string;
  bg: string;
  border: string;
}

export default function FlowScatter({ sessions, flowIndex }: Props) {
  const t = useTranslations('analytics');
  const [drillDown, setDrillDown] = useState<DrillDown | null>(null);

  const QUADRANTS = [
    { ...QUADRANT_META[0], label: t('quadrantEasy'),        description: t('quadrantEasyDesc'),        tip: t('quadrantEasyTip') },
    { ...QUADRANT_META[1], label: t('quadrantFlow'),        description: t('quadrantFlowDesc'),        tip: t('quadrantFlowTip') },
    { ...QUADRANT_META[2], label: t('quadrantDisconnected'), description: t('quadrantDisconnectedDesc'), tip: t('quadrantDisconnectedTip') },
    { ...QUADRANT_META[3], label: t('quadrantDrained'),     description: t('quadrantDrainedDesc'),     tip: t('quadrantDrainedTip') },
  ];

  if (sessions.length === 0) {
    return (
      <div className="flex items-center justify-center h-48 text-sm text-gray-400">
        {t('noFlowData')}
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
    return { ...q, count: matched.length, pct, avgMinutes, matched };
  });

  // Orden visual: fila superior [Fácil, Flujo] · fila inferior [Desconectado, Agotado]
  const topRow    = [quads[0], quads[1]]; // easy, flow
  const bottomRow = [quads[2], quads[3]]; // disconnected, drained

  return (
    <>
      <div className="space-y-4">
        {/* KPIs */}
        <div className="grid grid-cols-3 gap-2 text-center">
          <div className="rounded-xl bg-brand-50 dark:bg-brand-950/40 px-3 py-2">
            <p className="text-lg font-bold text-brand-600 dark:text-brand-400">
              {flowIndex.flowIndex}
            </p>
            <p className="text-xs text-gray-500 dark:text-gray-400">{t('flowQuality')}</p>
          </div>
          <div className="rounded-xl bg-brand-50 dark:bg-brand-950/40 px-3 py-2">
            <p className="text-lg font-bold text-brand-600 dark:text-brand-400">
              {formatMinutes(flowIndex.avgFocusMinutes)}
            </p>
            <p className="text-xs text-gray-500 dark:text-gray-400">{t('avgSession')}</p>
          </div>
          <div className="rounded-xl bg-green-50 dark:bg-green-950/40 px-3 py-2">
            <p className="text-lg font-bold text-green-600 dark:text-green-400">
              {flowIndex.avgHappinessScore}/5
            </p>
            <p className="text-xs text-gray-500 dark:text-gray-400">{t('avgWellbeing')}</p>
          </div>
        </div>

        {/* Cuadrantes */}
        <div className="space-y-1.5">
          {/* Etiqueta eje Y */}
          <p className="text-xs text-gray-400 dark:text-gray-500 text-center">
            {t('wellbeingHigh')}
          </p>

          <div className="grid grid-cols-2 gap-1.5">
            {[...topRow, ...bottomRow].map((q) => (
              <button
                key={q.key}
                onClick={() => setDrillDown({ label: q.label, emoji: q.emoji, sessions: q.matched, textColor: q.textColor, bg: q.bg, border: q.border })}
                className={`rounded-xl border p-3 text-left transition-opacity hover:opacity-80 active:opacity-70 ${q.bg} ${q.border}`}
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
                    <span>{q.count} {q.count === 1 ? t('sessionOne') : t('sessionMany')}</span>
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
                      {t('avgMinSession', { time: formatMinutes(q.avgMinutes) })}
                    </p>
                  )}
                </div>
              </button>
            ))}
          </div>

          {/* Etiqueta eje Y inferior + eje X */}
          <p className="text-xs text-gray-400 dark:text-gray-500 text-center">
            {t('wellbeingLow')}
          </p>
          <div className="flex justify-between text-xs text-gray-400 dark:text-gray-500 px-1">
            <span>{t('loadLow')}</span>
            <span>{t('totalSessions', { count: total })}</span>
            <span>{t('loadHigh')}</span>
          </div>
        </div>
      </div>

      {/* Drill-down modal */}
      {drillDown && (
        <div
          className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/40 backdrop-blur-sm px-4 pb-4 sm:pb-0"
          onClick={() => setDrillDown(null)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white dark:bg-gray-900 shadow-xl overflow-hidden"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Header */}
            <div className={`px-4 py-3 border-b ${drillDown.bg} ${drillDown.border}`}>
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="text-base">{drillDown.emoji}</span>
                  <p className={`text-sm font-semibold ${drillDown.textColor}`}>
                    {t('drillDownTitle', { quadrant: drillDown.label })}
                  </p>
                </div>
                <button
                  onClick={() => setDrillDown(null)}
                  className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 text-lg leading-none"
                >
                  ×
                </button>
              </div>
            </div>

            {/* List */}
            <div className="max-h-80 overflow-y-auto divide-y divide-gray-100 dark:divide-gray-800">
              {drillDown.sessions.length === 0 ? (
                <p className="text-sm text-gray-400 text-center py-8">{t('drillDownEmpty')}</p>
              ) : (
                drillDown.sessions.map((s, i) => (
                  <div key={i} className="px-4 py-3">
                    <p className="text-sm font-medium text-gray-800 dark:text-gray-100 truncate">
                      {s.taskTitle || '—'}
                    </p>
                    <div className="flex items-center gap-3 mt-1 text-xs text-gray-400 dark:text-gray-500">
                      <span>{t('drillDownFocusTime', { time: formatMinutes(s.focusMinutes) })}</span>
                      <span>·</span>
                      <span>{t('drillDownCognitive', { value: s.cognitiveLoad })}</span>
                      <span>·</span>
                      <span>{t('drillDownHappiness', { value: s.happinessScore })}</span>
                    </div>
                  </div>
                ))
              )}
            </div>

            {/* Footer */}
            <div className="px-4 py-3 border-t border-gray-100 dark:border-gray-800">
              <button
                onClick={() => setDrillDown(null)}
                className="w-full rounded-lg bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 text-sm font-medium py-2 transition-colors"
              >
                {t('drillDownClose')}
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
