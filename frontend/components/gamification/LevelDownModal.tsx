'use client';

import { useTranslations } from 'next-intl';
import { motion, AnimatePresence } from 'framer-motion';

interface Props {
  level: number;
  levelLabel: string;
  onClose: () => void;
}

const SYSTEM_LEVEL_KEYS = [
  'level_1', 'level_2', 'level_3', 'level_4', 'level_5',
  'level_6', 'level_7', 'level_8', 'level_9', 'level_10',
] as const;

export default function LevelDownModal({ level, levelLabel, onClose }: Props) {
  const t = useTranslations('gamification');
  const tLevels = useTranslations('levels');
  const levelKey = SYSTEM_LEVEL_KEYS[level - 1];
  const translatedLevel = levelKey ? tLevels(levelKey) : levelLabel;
  return (
    <AnimatePresence>
      <motion.div
        className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 dark:bg-black/60"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        onClick={onClose}
      >
        <motion.div
          className="relative w-full max-w-sm rounded-3xl border border-orange-200 dark:border-orange-800 bg-white dark:bg-gray-900 shadow-2xl px-8 py-10 text-center"
          initial={{ scale: 0.7, opacity: 0 }}
          animate={{ scale: 1, opacity: 1 }}
          exit={{ scale: 0.85, opacity: 0 }}
          transition={{ type: 'spring', stiffness: 300, damping: 22 }}
          onClick={(e) => e.stopPropagation()}
        >
          <motion.div
            className="text-6xl mb-4 select-none"
            initial={{ scale: 0, rotate: 20 }}
            animate={{ scale: 1, rotate: 0 }}
            transition={{ type: 'spring', stiffness: 260, damping: 16, delay: 0.1 }}
          >
            📉
          </motion.div>

          <motion.p
            className="text-xs font-semibold uppercase tracking-widest text-orange-500 dark:text-orange-400 mb-1"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            {t('levelDown')}
          </motion.p>

          <motion.h2
            className="text-4xl font-extrabold text-gray-900 dark:text-gray-100 mb-1"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.3 }}
          >
            {t('level')} {level}
          </motion.h2>

          <motion.p
            className="text-lg font-semibold text-orange-600 dark:text-orange-400 mb-3"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.4 }}
          >
            {translatedLevel}
          </motion.p>

          <motion.p
            className="text-sm text-gray-500 dark:text-gray-400 mb-6"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.45 }}
          >
            {t('levelDownMessage', { level })}
          </motion.p>

          <motion.button
            className="w-full rounded-xl bg-orange-500 hover:bg-orange-600 active:bg-orange-700 text-white font-semibold py-3 transition-colors"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.5 }}
            onClick={onClose}
          >
            {t('close')}
          </motion.button>
        </motion.div>
      </motion.div>
    </AnimatePresence>
  );
}
