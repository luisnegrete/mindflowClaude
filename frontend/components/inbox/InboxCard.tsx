'use client';

import { useRef, useState } from 'react';
import { TaskResponse } from '@/lib/types';
import { useDeleteTask } from '@/hooks/useDeleteTask';

interface Props {
  task: TaskResponse;
}

const SWIPE_THRESHOLD = 80;

export default function InboxCard({ task }: Props) {
  const { mutate: deleteTask, isPending } = useDeleteTask();
  const [confirming, setConfirming] = useState(false);

  // Swipe state
  const startX = useRef<number | null>(null);
  const [offsetX, setOffsetX] = useState(0);
  const [swiping, setSwiping] = useState(false);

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
    setConfirming(true);
  }

  function confirmDelete() {
    deleteTask(task.taskId);
  }

  function cancelDelete() {
    setConfirming(false);
    setOffsetX(0);
  }

  return (
    <>
      <div className="relative overflow-hidden rounded-xl">
        {/* Tarjeta principal */}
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
            <span className="h-2 w-2 shrink-0 rounded-full bg-yellow-400" title="RAW" />
            <p className="text-sm truncate">{task.title}</p>
          </div>

          {/* Botón X en hover (desktop) */}
          <button
            onClick={requestDelete}
            disabled={isPending}
            aria-label="Eliminar tarea"
            className="ml-3 shrink-0 opacity-0 group-hover:opacity-100 transition-opacity text-gray-400 hover:text-red-500"
          >
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
      </div>

      {/* Confirmación inline — aparece debajo de la tarjeta */}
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
              disabled={isPending}
              className="bg-red-500 hover:bg-red-600 disabled:opacity-50 text-white px-3 py-1 rounded text-xs font-medium transition-colors"
            >
              {isPending ? '…' : 'Sí, eliminar'}
            </button>
          </div>
        </div>
      )}
    </>
  );
}