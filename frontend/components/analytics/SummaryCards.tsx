'use client';

import { useTranslations } from 'next-intl';
import { motion } from 'framer-motion';
import { ProductivitySummaryResponse } from '@/lib/types';
import { formatMinutes } from '@/lib/dates';

interface Props {
  data: ProductivitySummaryResponse;
}

function Card({ label, value, sub, color }: {
  label: string;
  value: string;
  sub?: string;
  color: string;
}) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      className="rounded-2xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-5 py-4 flex flex-col gap-1"
    >
      <p className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
        {label}
      </p>
      <p className={`text-2xl font-bold ${color}`}>{value}</p>
      {sub && <p className="text-xs text-gray-400 dark:text-gray-500">{sub}</p>}
    </motion.div>
  );
}

export default function SummaryCards({ data }: Props) {
  const t = useTranslations('analytics');
  const tg = useTranslations('gamification');
  return (
    <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
      <Card
        label={t('completedTasks')}
        value={String(data.totalTasksCompleted)}
        sub={`/ ${data.totalTasksCreated} ${t('tasks')}`}
        color="text-green-600 dark:text-green-400"
      />
      <Card
        label={t('completionRate')}
        value={`${data.completionRate}%`}
        sub={t('tasks')}
        color={data.completionRate >= 70
          ? 'text-green-600 dark:text-green-400'
          : data.completionRate >= 40
          ? 'text-yellow-600 dark:text-yellow-400'
          : 'text-red-500 dark:text-red-400'}
      />
      <Card
        label={t('totalFocusTime')}
        value={formatMinutes(data.totalFocusMinutes)}
        sub={t('week')}
        color="text-brand-600 dark:text-brand-400"
      />
      <Card
        label={t('totalTasks')}
        value={`${data.currentStreak} ${tg('streak')}`}
        sub={`${tg('level')} ${data.currentLevel} · ${data.experiencePoints} XP`}
        color="text-orange-500 dark:text-orange-400"
      />
    </div>
  );
}