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
import Header from '@/components/ui/Header';
import QuickInBar from '@/components/inbox/QuickInBar';
import InboxList from '@/components/inbox/InboxList';
import WeeklyContainer from '@/components/weekly/WeeklyContainer';
import OverdueTasks from '@/components/weekly/OverdueTasks';
import { useAuthStore } from '@/store/authStore';
import { useAssignToWeek } from '@/hooks/useAssignToWeek';
import { getMondayOf, toISODate } from '@/lib/dates';
import { TaskResponse } from '@/lib/types';

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user);
  const hasHydrated = useAuthStore((s) => s._hasHydrated);
  const { mutate: assignToWeek } = useAssignToWeek();

  const [weekDate, setWeekDate] = useState(() => toISODate(getMondayOf(new Date())));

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

    assignToWeek({ taskId: task.taskId, weekDate: targetWeek, targetDate });
  }

  return (
    <div className="min-h-screen flex flex-col">
      <Header />
      <DndContext sensors={sensors} onDragEnd={handleDragEnd}>
        <main className="flex-1 max-w-6xl mx-auto w-full px-4 py-8 space-y-8">

          {/* Saludo */}
          <div>
            <h1 className="text-2xl font-bold mb-1">
              {hasHydrated ? `Hola, ${user?.username} 👋` : 'Cargando…'}
            </h1>
            <p className="text-gray-500 dark:text-gray-400">
              {hasHydrated && `Nivel ${user?.level} · ${user?.experiencePoints} XP`}
            </p>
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
    </div>
  );
}