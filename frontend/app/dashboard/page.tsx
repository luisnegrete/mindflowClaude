'use client';

import { useState } from 'react';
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
import { useAuthStore } from '@/store/authStore';
import { useAssignToWeek } from '@/hooks/useAssignToWeek';
import { weeklyQueryKey } from '@/hooks/useWeeklyContainer';
import { getMondayOf, toISODate, formatDayLabel, formatMinutes } from '@/lib/dates';
import { TaskResponse, WeeklyContainerResponse } from '@/lib/types';
import SmartPickPanel from '@/components/focus/SmartPickPanel';
import FocusTimerView from '@/components/focus/FocusTimerView';

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user);
  const hasHydrated = useAuthStore((s) => s._hasHydrated);
  const { mutate: assignToWeek } = useAssignToWeek();
  const queryClient = useQueryClient();

  const [weekDate, setWeekDate] = useState(() => toISODate(getMondayOf(new Date())));
  const [nnWarning, setNnWarning] = useState<string | null>(null);
  const [smartPickOpen, setSmartPickOpen] = useState(false);
  const [focusTask, setFocusTask] = useState<TaskResponse | null>(null);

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
      setNnWarning('Esta tarea no tiene tiempo estimado. Asígnale una duración antes de planificarla.');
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
        setNnWarning(`El día ${label} ya tiene 3 tareas No Negociables. Libera un espacio antes de agregar más.`);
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
      setNnWarning(
        `El día ${label} ya tiene ${formatMinutes(dayMinutes)} planificados. Agregar esta tarea (${formatMinutes(taskMinutes)}) superaría el límite de 8h.`,
      );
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
          <div className="flex items-center justify-between gap-4">
            <div>
              <h1 className="text-2xl font-bold mb-1">
                {hasHydrated ? `Hola, ${user?.username} 👋` : 'Cargando…'}
              </h1>
              <p className="text-gray-500 dark:text-gray-400">
                {hasHydrated && `Nivel ${user?.level} · ${user?.experiencePoints} XP`}
              </p>
            </div>
            <button
              onClick={() => setSmartPickOpen(true)}
              className="shrink-0 flex items-center gap-2 rounded-xl bg-blue-600 hover:bg-blue-700 active:bg-blue-800 text-white text-sm font-medium px-4 py-2.5 transition-colors shadow-sm"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
              </svg>
              ¿Qué hago ahora?
            </button>
          </div>

          {/* Tareas rezagadas de semanas anteriores */}
          <OverdueTasks />

          {/* Inbox */}
          <div>
            <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              Captura rápida
            </h2>
            <QuickInBar />

            <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              Inbox
            </h2>
            <InboxList />
          </div>

          {/* Contenedor semanal — ancho completo */}
          <div>
            <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
              Semana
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
    </div>
  );
}