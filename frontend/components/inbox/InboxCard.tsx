'use client';

import { useRef, useState } from 'react';
import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { useQueryClient } from '@tanstack/react-query';
import { TaskResponse, WeeklyContainerResponse } from '@/lib/types';
import { useDeleteTask } from '@/hooks/useDeleteTask';
import { useAssignToWeek } from '@/hooks/useAssignToWeek';
import { weeklyQueryKey } from '@/hooks/useWeeklyContainer';
import { getMondayOf, toISODate, getWeekDays, formatDayLabel, isPast, formatMinutes } from '@/lib/dates';
import TaskEditPanel from './TaskEditPanel';

interface Props {
  task: TaskResponse;
}

const SWIPE_THRESHOLD = 80;

export default function InboxCard({ task }: Props) {
  const { mutate: deleteTask, isPending: deleting } = useDeleteTask();
  const { mutate: assignToWeek, isPending: assigning } = useAssignToWeek();
  const queryClient = useQueryClient();

  const [confirming, setConfirming] = useState(false);
  const [planning, setPlanning] = useState(false);
  const [editing, setEditing] = useState(false);
  const [nnPlanError, setNnPlanError] = useState<string | null>(null);

  // Swipe state
  const startX = useRef<number | null>(null);
  const [offsetX, setOffsetX] = useState(0);
  const [swiping, setSwiping] = useState(false);

  // Drag — solo se activa desde el handle, no desde toda la tarjeta
  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: `inbox-${task.taskId}`,
    data: { task, fromInbox: true },
  });

  const monday = getMondayOf(new Date());
  const weekDate = toISODate(monday);
  const weekDays = getWeekDays(monday);

  // Swipe handlers — en el cuerpo de la tarjeta, sin dnd-kit
  function onTouchStart(e: React.TouchEvent) {
    startX.current = e.touches[0].clientX;
    setSwiping(true);
  }

  function onTouchMove(e: React.TouchEvent) {
    if (startX.current === null) return;
    const delta = e.touches[0].clientX - startX.current;
    setOffsetX(Math.max(-120, Math.min(0, delta)));
  }

  function onTouchEnd() {
    if (offsetX <= -SWIPE_THRESHOLD) {
      setOffsetX(-80);
      setConfirming(true);
    } else {
      setOffsetX(0);
      setConfirming(false);
    }
    startX.current = null;
    setSwiping(false);
  }

  function requestDelete() {
    setPlanning(false);
    setConfirming(true);
  }

  function confirmDelete() {
    deleteTask(task.taskId);
  }

  function cancelDelete() {
    setConfirming(false);
    setOffsetX(0);
  }

  function handlePlanDay(targetDate: string) {
    // Validación: tiempo estimado obligatorio para planificar
    if (!task.estimatedMinutes || task.estimatedMinutes <= 0) {
      setNnPlanError('Esta tarea no tiene tiempo estimado. Edítala y asígnale una duración antes de planificarla.');
      return;
    }

    if (task.isNonNegotiable) {
      const weekData = queryClient.getQueryData<WeeklyContainerResponse>(weeklyQueryKey(weekDate));
      const dayNnCount = weekData?.tasks.filter(
        (t) => t.targetDate === targetDate && t.isNonNegotiable,
      ).length ?? 0;

      if (dayNnCount >= 3) {
        const label = formatDayLabel(new Date(targetDate + 'T00:00:00'));
        setNnPlanError(`El día ${label} ya tiene 3 tareas No Negociables. Elige otro día o libera un espacio.`);
        return;
      }
    }

    // Validación límite de 8h por día
    const taskMinutes = task.estimatedMinutes ?? 0;
    if (taskMinutes > 0) {
      const weekData = queryClient.getQueryData<WeeklyContainerResponse>(weeklyQueryKey(weekDate));
      const dayMinutes = weekData?.tasks
        .filter((t) => t.targetDate === targetDate)
        .reduce((sum, t) => {
          const mins = t.status === 'COMPLETED'
            ? (t.focusElapsedSeconds > 0 ? Math.ceil(t.focusElapsedSeconds / 60) : (t.estimatedMinutes ?? 0))
            : (t.estimatedMinutes ?? 0);
          return sum + mins;
        }, 0) ?? 0;
      if (dayMinutes + taskMinutes > 480) {
        const label = formatDayLabel(new Date(targetDate + 'T00:00:00'));
        setNnPlanError(
          `El día ${label} ya tiene ${formatMinutes(dayMinutes)} planificados. Agregar esta tarea (${formatMinutes(taskMinutes)}) superaría el límite de 8h.`,
        );
        return;
      }
    }

    setNnPlanError(null);
    assignToWeek({ taskId: task.taskId, weekDate, targetDate });
    setPlanning(false);
  }

  return (
    <>
      <div
        ref={setNodeRef}
        className="relative overflow-hidden rounded-xl"
        style={{
          opacity: isDragging ? 0.4 : 1,
          transform: CSS.Translate.toString(transform),
        }}
        {...attributes}
      >
        {/* Tarjeta — swipe aquí, drag solo desde el handle */}
        <div
          className="group relative flex items-center justify-between bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-800 rounded-xl px-4 py-3 select-none"
          style={{
            transform: `translateX(${offsetX}px)`,
            transition: swiping ? 'none' : 'transform 0.2s ease',
          }}
          onTouchStart={onTouchStart}
          onTouchMove={onTouchMove}
          onTouchEnd={onTouchEnd}
        >
          <div className="flex items-center gap-3 min-w-0">
            {/* Handle de arrastre — solo este elemento activa dnd-kit */}
            <span
              {...listeners}
              className="shrink-0 cursor-grab active:cursor-grabbing touch-none text-gray-300 dark:text-gray-600 hover:text-gray-500"
              aria-label="Arrastrar tarea"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
                <circle cx="9" cy="6" r="1.5" /><circle cx="15" cy="6" r="1.5" />
                <circle cx="9" cy="12" r="1.5" /><circle cx="15" cy="12" r="1.5" />
                <circle cx="9" cy="18" r="1.5" /><circle cx="15" cy="18" r="1.5" />
              </svg>
            </span>

            {task.isNonNegotiable && (
              <span title="No Negociable" className="shrink-0 h-2 w-2 rounded-full bg-orange-500" />
            )}
            <p
              className="text-sm truncate cursor-pointer hover:text-blue-600 dark:hover:text-blue-400 transition-colors"
              onClick={() => { setConfirming(false); setPlanning(false); setEditing((v) => !v); }}
            >
              {task.title}
            </p>
          </div>

          {/* Botones de acción — visibles en hover (desktop) */}
          <div className="flex items-center gap-1 ml-3 shrink-0 opacity-0 group-hover:opacity-100 transition-opacity">
            {/* Planificar */}
            <button
              onClick={(e) => { e.stopPropagation(); setConfirming(false); setEditing(false); setPlanning((v) => !v); }}
              disabled={assigning}
              aria-label="Planificar tarea"
              title="Planificar"
              className="text-gray-400 hover:text-blue-500 transition-colors p-1"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </button>

            {/* Eliminar */}
            <button
              onClick={(e) => { e.stopPropagation(); requestDelete(); }}
              disabled={deleting}
              aria-label="Eliminar tarea"
              className="text-gray-400 hover:text-red-500 transition-colors p-1"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>
      </div>

      {/* Panel de edición flotante */}
      {editing && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/30 dark:bg-black/50"
          onClick={() => setEditing(false)}
        >
          <div
            className="w-full max-w-sm"
            onClick={(e) => e.stopPropagation()}
          >
            <TaskEditPanel
              task={task}
              onClose={() => setEditing(false)}
            />
          </div>
        </div>
      )}

      {/* Selector de día para planificar — panel flotante */}
      {planning && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/30 dark:bg-black/50"
          onClick={() => setPlanning(false)}
        >
          <div
            className="w-full max-w-sm rounded-xl border border-blue-200 dark:border-blue-900 bg-blue-50 dark:bg-blue-950 px-4 py-4"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="text-sm font-semibold text-blue-700 dark:text-blue-300 mb-3">
              ¿A qué día planificas esta tarea?
            </p>

            {nnPlanError && (
              <div className="flex items-start gap-2 mb-3 rounded-lg border border-orange-300 dark:border-orange-700 bg-orange-50 dark:bg-orange-950 px-3 py-2">
                <span className="shrink-0 mt-0.5 h-2 w-2 rounded-full bg-orange-500" />
                <p className="text-xs text-orange-800 dark:text-orange-200">{nnPlanError}</p>
              </div>
            )}

            <div className="flex flex-wrap gap-2">
              {weekDays.filter((day) => !isPast(day)).map((day) => {
                const dateStr = toISODate(day);
                return (
                  <button
                    key={dateStr}
                    onClick={() => handlePlanDay(dateStr)}
                    disabled={assigning}
                    className="rounded-lg border border-blue-300 dark:border-blue-700 bg-white dark:bg-gray-900 px-3 py-1.5 text-xs font-medium hover:bg-blue-100 dark:hover:bg-blue-900 transition-colors capitalize disabled:opacity-50"
                  >
                    {formatDayLabel(day)}
                  </button>
                );
              })}
            </div>
            <button
              onClick={() => { setPlanning(false); setNnPlanError(null); }}
              className="mt-3 text-xs text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors"
            >
              Cancelar
            </button>
          </div>
        </div>
      )}

      {/* Confirmación de eliminación */}
      {confirming && (
        <div className="flex items-center justify-between rounded-xl border border-red-200 dark:border-red-900 bg-red-50 dark:bg-red-950 px-4 py-2 text-sm">
          <span className="text-red-700 dark:text-red-300">¿Eliminar esta tarea?</span>
          <div className="flex gap-2">
            <button
              onClick={cancelDelete}
              className="text-gray-500 hover:text-gray-700 dark:hover:text-gray-300 px-2 py-1 rounded transition-colors"
            >
              Cancelar
            </button>
            <button
              onClick={confirmDelete}
              disabled={deleting}
              className="bg-red-500 hover:bg-red-600 disabled:opacity-50 text-white px-3 py-1 rounded text-xs font-medium transition-colors"
            >
              {deleting ? '…' : 'Sí, eliminar'}
            </button>
          </div>
        </div>
      )}
    </>
  );
}