'use client';

import { useTranslations } from 'next-intl';
import { motion } from 'framer-motion';
import { GamificationSummaryResponse } from '@/lib/types';

interface Props {
  data: GamificationSummaryResponse;
}

const SYSTEM_LEVEL_KEYS = [
  'level_1', 'level_2', 'level_3', 'level_4', 'level_5',
  'level_6', 'level_7', 'level_8', 'level_9', 'level_10',
] as const;

export default function XpBar({ data }: Props) {
  const t = useTranslations('gamification');
  const tLevels = useTranslations('levels');
  const { level, levelLabel, xpProgress, xpForNextLevel, streakCount } = data;
  const levelKey = SYSTEM_LEVEL_KEYS[level - 1];
  const translatedLevel = levelKey ? tLevels(levelKey) : levelLabel;

  // xpForNextLevel es el XP total requerido para el siguiente nivel.
  // xpProgress es el XP acumulado desde el nivel actual.
  const pct = xpForNextLevel > 0
    ? Math.min(100, Math.round((xpProgress / xpForNextLevel) * 100))
    : 100;

  return (
    <div data-tour="xp-bar" className="rounded-2xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-4 py-3">
      <div className="flex items-center justify-between mb-2">
        {/* Nivel + label */}
        <div className="flex items-center gap-2">
          <span className="flex items-center justify-center w-8 h-8 rounded-full bg-brand-100 dark:bg-brand-900/50 text-sm font-bold text-brand-600 dark:text-brand-400">
            {level}
          </span>
          <div>
            <p className="text-sm font-semibold text-gray-900 dark:text-gray-100 leading-none">
              {translatedLevel}
            </p>
            <p className="text-xs text-gray-400 dark:text-gray-500 mt-0.5">
              {xpProgress} / {xpForNextLevel} XP
            </p>
          </div>
        </div>

        {/* Streak */}
        <div className="flex items-center gap-1.5 rounded-xl bg-orange-50 dark:bg-orange-950/40 border border-orange-200 dark:border-orange-800 px-3 py-1.5">
          <span className="text-base leading-none">🔥</span>
          <span className="text-sm font-bold text-orange-600 dark:text-orange-400">
            {streakCount}
          </span>
          <span className="text-xs text-orange-500 dark:text-orange-500">
            {t('streak')}
          </span>
        </div>
      </div>

      {/* Barra de progreso */}
      <div className="h-2 rounded-full bg-gray-100 dark:bg-gray-800 overflow-hidden">
        <motion.div
          className="h-full rounded-full bg-gradient-to-r from-brand-500 to-brand-500"
          initial={{ width: 0 }}
          animate={{ width: `${pct}%` }}
          transition={{ duration: 0.8, ease: 'easeOut' }}
        />
      </div>
      <p className="text-xs text-gray-400 dark:text-gray-500 mt-1 text-right">
        {pct}% · {t('level')} {level + 1}
      </p>
    </div>
  );
}
