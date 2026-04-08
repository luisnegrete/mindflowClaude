'use client';

import { useRef, useState } from 'react';
import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { TaskResponse } from '@/lib/types';
import { useDeleteTask } from '@/hooks/useDeleteTask';
import { useAssignToWeek } from '@/hooks/useAssignToWeek';
import { getMondayOf, toISODate, getWeekDays, formatDayLabel, isPast } from '@/lib/dates';
import TaskEditPanel from './TaskEditPanel';

interface Props {
  task: TaskResponse;
}

const SWIPE_THRESHOLD = 80;

export default function InboxCard({ task }: Props) {
  const { mutate: deleteTask, isPending: deleting } = useDeleteTask();
  const { mutate: assignToWeek, isPending: assigning } = useAssignToWeek();

  const [confirming, setConfirming] = useState(false);
  const [planning, setPlanning] = useState(false);
  const [editing, setEditing] = useState(false);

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

            <p className="text-sm truncate">{task.title}</p>
          </div>

          {/* Botones de acción — visibles en hover (desktop) */}
          <div className="flex items-center gap-1 ml-3 shrink-0 opacity-0 group-hover:opacity-100 transition-opacity">
            {/* Editar */}
            <button
              onClick={(e) => { e.stopPropagation(); setConfirming(false); setPlanning(false); setEditing((v) => !v); }}
              aria-label="Editar tarea"
              title="Editar"
              className="text-gray-400 hover:text-blue-500 transition-colors p-1"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
              </svg>
            </button>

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

      {/* Panel de edición */}
      {editing && (
        <TaskEditPanel
          task={task}
          onClose={() => setEditing(false)}
        />
      )}

      {/* Selector de día para planificar */}
      {planning && (
        <div className="rounded-xl border border-blue-200 dark:border-blue-900 bg-blue-50 dark:bg-blue-950 px-4 py-3">
          <p className="text-xs font-medium text-blue-700 dark:text-blue-300 mb-2">
            ¿A qué día planificas esta tarea?
          </p>
          <div className="flex flex-wrap gap-2">
            {weekDays.filter((day) => !isPast(day)).map((day) => {
              const dateStr = toISODate(day);
              return (
                <button
                  key={dateStr}
                  onClick={() => handlePlanDay(dateStr)}
                  disabled={assigning}
                  className="rounded-lg border border-blue-300 dark:border-blue-700 bg-white dark:bg-gray-900 px-3 py-1 text-xs hover:bg-blue-100 dark:hover:bg-blue-900 transition-colors capitalize"
                >
                  {formatDayLabel(day)}
                </button>
              );
            })}
          </div>
          <button
            onClick={() => setPlanning(false)}
            className="mt-2 text-xs text-gray-400 hover:text-gray-600"
          >
            Cancelar
          </button>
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