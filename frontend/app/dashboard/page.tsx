'use client';

import { useState, useEffect, useRef } from 'react';
import {
  DndContext,
  DragEndEvent,
  PointerSensor,
  TouchSensor,
  useSensor,
  useSensors,
} from '@dnd-kit/core';
import { useQueryClient } from '@tanstack/react-query';
import Header from '@/components/ui/Header';
import QuickInBar from '@/components/inbox/QuickInBar';
import InboxList from '@/components/inbox/InboxList';
import WeeklyContainer from '@/components/weekly/WeeklyContainer';
import OverdueTasks from '@/components/weekly/OverdueTasks';
import XpBar from '@/components/gamification/XpBar';
import LevelUpModal from '@/components/gamification/LevelUpModal';
import LevelDownModal from '@/components/gamification/LevelDownModal';
import { useAuthStore } from '@/store/authStore';
import { useAssignToWeek } from '@/hooks/useAssignToWeek';
import { weeklyQueryKey } from '@/hooks/useWeeklyContainer';
import { useGamification } from '@/hooks/useGamification';
import { useTranslations } from 'next-intl';
import { getMondayOf, toISODate, formatDayLabel, formatMinutes } from '@/lib/dates';
import { TaskResponse, WeeklyContainerResponse } from '@/lib/types';
import SmartPickPanel from '@/components/focus/SmartPickPanel';
import FocusTimerView from '@/components/focus/FocusTimerView';
import WelcomeTour from '@/components/tutorial/WelcomeTour';

export default function DashboardPage() {
  const t = useTranslations('dashboard');
  const user = useAuthStore((s) => s.user);
  const hasHydrated = useAuthStore((s) => s._hasHydrated);
  const { mutate: assignToWeek } = useAssignToWeek();
  const queryClient = useQueryClient();

  const [weekDate, setWeekDate] = useState(() => toISODate(getMondayOf(new Date())));
  const [nnWarning, setNnWarning] = useState<string | null>(null);
  const [smartPickOpen, setSmartPickOpen] = useState(false);
  const [focusTask, setFocusTask] = useState<TaskResponse | null>(null);
  const [levelUpData, setLevelUpData] = useState<{ level: number; levelLabel: string } | null>(null);
  const [levelDownData, setLevelDownData] = useState<{ level: number; levelLabel: string } | null>(null);
  const [streakBroken, setStreakBroken] = useState(false);

  const { data: gamification } = useGamification();
  const prevLevelRef = useRef<number | null>(null);
  const prevStreakRef = useRef<number | null>(null);

  // Detectar cambios de nivel y racha rota
  useEffect(() => {
    if (!gamification) return;
    const prev = prevLevelRef.current;
    if (prev !== null) {
      if (gamification.level > prev) {
        setLevelUpData({ level: gamification.level, levelLabel: gamification.levelLabel });
      } else if (gamification.level < prev) {
        setLevelDownData({ level: gamification.level, levelLabel: gamification.levelLabel });
      }
    }
    prevLevelRef.current = gamification.level;
  }, [gamification?.level]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    if (!gamification) return;
    const prev = prevStreakRef.current;
    if (prev !== null && prev > 1 && gamification.streakCount === 1) {
      setStreakBroken(true);
    }
    prevStreakRef.current = gamification.streakCount;
  }, [gamification?.streakCount]); // eslint-disable-line react-hooks/exhaustive-deps

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } }),
    useSensor(TouchSensor, { activationConstraint: { delay: 200, tolerance: 8 } }),
  );

  function handleDragEnd(event: DragEndEvent) {
    const { active, over } = event;
    if (!over) return;

    const fromInbox = active.data.current?.fromInbox as boolean;
    const task = active.data.current?.task as TaskResponse;
    const targetDate = over.data.current?.targetDate as string;
    const targetWeek = over.data.current?.weekDate as string ?? weekDate;

    if (!task?.taskId || !targetDate || !fromInbox) return;

    // Validación: tiempo estimado obligatorio para planificar
    if (!task.estimatedMinutes || task.estimatedMinutes <= 0) {
      setNnWarning(t('nnNoTime'));
      setTimeout(() => setNnWarning(null), 4000);
      return;
    }

    if (task.isNonNegotiable) {
      const weekData = queryClient.getQueryData<WeeklyContainerResponse>(weeklyQueryKey(targetWeek));
      const dayNnCount = weekData?.tasks.filter(
        (t) => t.targetDate === targetDate && t.isNonNegotiable,
      ).length ?? 0;

      if (dayNnCount >= 3) {
        const label = formatDayLabel(new Date(targetDate + 'T00:00:00'));
        setNnWarning(t('nnLimit', { day: label }));
        setTimeout(() => setNnWarning(null), 4000);
        return;
      }
    }

    // Validación límite de 8h por día
    const weekData = queryClient.getQueryData<WeeklyContainerResponse>(weeklyQueryKey(targetWeek));
    const dayMinutes = weekData?.tasks
      .filter((t) => t.targetDate === targetDate)
      .reduce((sum, t) => {
        const mins = t.status === 'COMPLETED'
          ? (t.focusElapsedSeconds > 0 ? Math.ceil(t.focusElapsedSeconds / 60) : (t.estimatedMinutes ?? 0))
          : (t.estimatedMinutes ?? 0);
        return sum + mins;
      }, 0) ?? 0;
    const taskMinutes = task.estimatedMinutes ?? 0;
    if (taskMinutes > 0 && dayMinutes + taskMinutes > 480) {
      const label = formatDayLabel(new Date(targetDate + 'T00:00:00'));
      setNnWarning(t('timeLimit', { day: label, planned: formatMinutes(dayMinutes), task: formatMinutes(taskMinutes) }));
      setTimeout(() => setNnWarning(null), 5000);
      return;
    }

    assignToWeek({ taskId: task.taskId, weekDate: targetWeek, targetDate });
  }

  return (
    <div className="min-h-screen flex flex-col">
      <Header />

      {/* Notificación NN limit */}
      {nnWarning && (
        <div className="fixed top-4 left-1/2 -translate-x-1/2 z-50 flex items-center gap-3 rounded-xl border border-orange-300 dark:border-orange-700 bg-orange-50 dark:bg-orange-950 px-4 py-3 shadow-lg max-w-sm w-full mx-4">
          <span className="shrink-0 h-2.5 w-2.5 rounded-full bg-orange-500" />
          <p className="text-xs text-orange-800 dark:text-orange-200 flex-1">{nnWarning}</p>
          <button
            onClick={() => setNnWarning(null)}
            className="shrink-0 text-orange-400 hover:text-orange-600 dark:hover:text-orange-200 transition-colors"
          >
            ✕
          </button>
        </div>
      )}
      <DndContext sensors={sensors} onDragEnd={handleDragEnd}>
        <main className="flex-1 max-w-6xl mx-auto w-full px-4 py-8 space-y-8">

          {/* Saludo + botón Smart Pick */}
          <div className="flex items-start justify-between gap-4">
            <h1 className="text-2xl font-bold">
              {hasHydrated ? t('greeting', { name: user?.username ?? '' }) : t('loading')}
            </h1>
            <button
              data-tour="smart-pick-btn"
              onClick={() => setSmartPickOpen(true)}
              className="shrink-0 flex items-center gap-2 rounded-xl bg-brand-600 hover:bg-brand-700 active:bg-brand-800 text-white text-sm font-medium px-4 py-2.5 transition-colors shadow-sm"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
              </svg>
              {t('smartPickButton')}
            </button>
          </div>

          {/* Barra de XP */}
          {gamification && <XpBar data={gamification} />}

          {/* Banner racha rota */}
          {streakBroken && (
            <div className="flex items-center justify-between gap-3 rounded-xl border border-orange-200 dark:border-orange-800 bg-orange-50 dark:bg-orange-950/40 px-4 py-3">
              <div className="flex items-center gap-2 text-sm text-orange-700 dark:text-orange-300">
                <span className="text-base">💔</span>
                <span className="font-medium">{t('streakBroken')}</span>
                <span className="text-orange-500 dark:text-orange-400">— {t('streakBrokenMessage')}</span>
              </div>
              <button
                onClick={() => setStreakBroken(false)}
                className="text-orange-400 hover:text-orange-600 dark:hover:text-orange-200 transition-colors text-lg leading-none"
                aria-label={t('close')}
              >
                ×
              </button>
            </div>
          )}

          {/* Tareas rezagadas de semanas anteriores */}
          <OverdueTasks />

          {/* Inbox */}
          <div data-tour="quick-capture">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              {t('quickCapture')}
            </h2>
            <QuickInBar />

            <h2 data-tour="inbox" className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              {t('inbox')}
            </h2>
            <InboxList />
          </div>

          {/* Contenedor semanal — ancho completo */}
          <div data-tour="weekly-view">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              {t('week')}
            </h2>
            <WeeklyContainer weekDate={weekDate} onWeekChange={setWeekDate} />
          </div>
        </main>
      </DndContext>

      {/* Focus Timer */}
      {focusTask && (
        <FocusTimerView
          task={focusTask}
          onClose={() => setFocusTask(null)}
        />
      )}

      {/* Smart Pick panel */}
      {smartPickOpen && (
        <SmartPickPanel
          onSelect={(task) => {
            setSmartPickOpen(false);
            setFocusTask(task);
          }}
          onClose={() => setSmartPickOpen(false)}
        />
      )}

      {/* Modal de subida de nivel */}
      {levelUpData && (
        <LevelUpModal
          level={levelUpData.level}
          levelLabel={levelUpData.levelLabel}
          onClose={() => setLevelUpData(null)}
        />
      )}

      {/* Modal de bajada de nivel */}
      {levelDownData && (
        <LevelDownModal
          level={levelDownData.level}
          levelLabel={levelDownData.levelLabel}
          onClose={() => setLevelDownData(null)}
        />
      )}

      {/* Tutorial de bienvenida */}
      <WelcomeTour />
    </div>
  );
}