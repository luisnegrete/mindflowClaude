'use client';

import { useEffect, useRef } from 'react';
import { useTranslations } from 'next-intl';
import { motion, AnimatePresence } from 'framer-motion';
import confetti from 'canvas-confetti';

interface Props {
  level: number;
  levelLabel: string;
  onClose: () => void;
}

const SYSTEM_LEVEL_KEYS = [
  'level_1', 'level_2', 'level_3', 'level_4', 'level_5',
  'level_6', 'level_7', 'level_8', 'level_9', 'level_10',
] as const;

export default function LevelUpModal({ level, levelLabel, onClose }: Props) {
  const t = useTranslations('gamification');
  const tLevels = useTranslations('levels');
  const levelKey = SYSTEM_LEVEL_KEYS[level - 1];
  const translatedLevel = levelKey ? tLevels(levelKey) : levelLabel;
  const hasConfettiRef = useRef(false);

  useEffect(() => {
    if (hasConfettiRef.current) return;
    hasConfettiRef.current = true;

    // Ráfaga inicial desde el centro
    confetti({
      particleCount: 120,
      spread: 80,
      origin: { y: 0.55 },
      colors: ['#6366f1', '#8b5cf6', '#a78bfa', '#f59e0b', '#10b981'],
    });

    // Segunda ráfaga lateral izquierda
    setTimeout(() => {
      confetti({
        particleCount: 60,
        angle: 60,
        spread: 55,
        origin: { x: 0, y: 0.6 },
        colors: ['#6366f1', '#f59e0b', '#10b981'],
      });
    }, 150);

    // Segunda ráfaga lateral derecha
    setTimeout(() => {
      confetti({
        particleCount: 60,
        angle: 120,
        spread: 55,
        origin: { x: 1, y: 0.6 },
        colors: ['#8b5cf6', '#f59e0b', '#10b981'],
      });
    }, 300);
  }, []);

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
          className="relative w-full max-w-sm rounded-3xl border border-brand-200 dark:border-brand-800 bg-white dark:bg-gray-900 shadow-2xl px-8 py-10 text-center"
          initial={{ scale: 0.7, opacity: 0 }}
          animate={{ scale: 1, opacity: 1 }}
          exit={{ scale: 0.85, opacity: 0 }}
          transition={{ type: 'spring', stiffness: 300, damping: 22 }}
          onClick={(e) => e.stopPropagation()}
        >
          {/* Icono de trofeo animado */}
          <motion.div
            className="text-6xl mb-4 select-none"
            initial={{ scale: 0, rotate: -20 }}
            animate={{ scale: 1, rotate: 0 }}
            transition={{ type: 'spring', stiffness: 260, damping: 16, delay: 0.1 }}
          >
            🏆
          </motion.div>

          <motion.p
            className="text-xs font-semibold uppercase tracking-widest text-brand-500 dark:text-brand-400 mb-1"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            {t('levelUp')}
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
            className="text-lg font-semibold text-brand-600 dark:text-brand-400 mb-6"
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.4 }}
          >
            {translatedLevel}
          </motion.p>

          <motion.button
            className="w-full rounded-xl bg-brand-600 hover:bg-brand-700 active:bg-brand-800 text-white font-semibold py-3 transition-colors"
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
