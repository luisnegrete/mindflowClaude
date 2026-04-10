'use client';

import { useRef, useState } from 'react';
import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { TaskResponse } from '@/lib/types';
import { useCategories } from '@/hooks/useCategories';
import { isPast } from '@/lib/dates';
import TaskEditPanel from '@/components/inbox/TaskEditPanel';

interface Props {
  task: TaskResponse;
  weekDate: string;
  nnCount: number;
}

function formatMinutes(minutes: number): string {
  if (minutes < 60) return `${minutes}m`;
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return m === 0 ? `${h}h` : `${h}h ${m}m`;
}

const PRIORITY_LABEL: Record<string, string> = { LOW: 'Baja', MEDIUM: 'Media', HIGH: 'Alta' };
const PRIORITY_COLORS: Record<string, string> = {
  LOW: 'bg-blue-100 text-blue-700 dark:bg-blue-900/50 dark:text-blue-300',
  MEDIUM: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/50 dark:text-yellow-300',
  HIGH: 'bg-red-100 text-red-700 dark:bg-red-900/50 dark:text-red-300',
};

export default function WeeklyTaskCard({ task, weekDate, nnCount }: Props) {
  const [editing, setEditing] = useState(false);
  const [hovered, setHovered] = useState(false);
  const [tooltipStyle, setTooltipStyle] = useState<React.CSSProperties>({});
  const cardRef = useRef<HTMLDivElement | null>(null);
  const touchTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const lastTouchTimeRef = useRef<number>(0);

  const isPastDay = task.targetDate ? isPast(new Date(task.targetDate + 'T00:00:00')) : false;

  const { data: categories } = useCategories();
  const category = categories?.find(c => c.categoryId === task.categoryId);

  // Tarea ya planificada → inmutable, no se arrastra
  const isPlanned = task.targetDate !== null;

  const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
    id: `task-${task.taskId}`,
    data: { task, weekDate },
    disabled: isPlanned,
  });

  function setRefs(el: HTMLDivElement | null) {
    setNodeRef(el);
    cardRef.current = el;
  }

  function computeTooltipPosition(rect: DOMRect) {
    const tooltipWidth = 224; // w-56
    const spaceRight = window.innerWidth - rect.right;
    const left = spaceRight >= tooltipWidth + 12
      ? rect.right + 8
      : rect.left - tooltipWidth - 8;
    return { top: rect.top, left: Math.max(8, left) };
  }

  function handleMouseEnter() {
    if (Date.now() - lastTouchTimeRef.current < 600) return;
    if (!cardRef.current) return;
    setTooltipStyle(computeTooltipPosition(cardRef.current.getBoundingClientRect()));
    setHovered(true);
  }

  function handleTouchStart() {
    lastTouchTimeRef.current = Date.now();
    touchTimerRef.current = setTimeout(() => {
      if (!cardRef.current) return;
      const rect = cardRef.current.getBoundingClientRect();
      const tooltipWidth = 224;
      // En móvil: centrar horizontalmente, colocar encima o debajo de la card
      const left = Math.max(8, Math.min(
        rect.left + rect.width / 2 - tooltipWidth / 2,
        window.innerWidth - tooltipWidth - 8,
      ));
      const top = rect.top > 160 ? rect.top - 8 - 160 : rect.bottom + 8;
      setTooltipStyle({ top, left });
      setHovered(true);
    }, 500);
  }

  function handleTouchEnd() {
    if (touchTimerRef.current) {
      clearTimeout(touchTimerRef.current);
      touchTimerRef.current = null;
    }
    setHovered(false);
  }

  return (
    <>
      <div
        ref={setRefs}
        style={{
          transform: CSS.Translate.toString(transform),
          opacity: isDragging ? 0.4 : 1,
        }}
        {...attributes}
        className="flex items-center gap-2 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-2 py-2 text-sm select-none"
        onMouseEnter={handleMouseEnter}
        onMouseLeave={() => setHovered(false)}
      >
        {/* Drag handle — solo visible si la tarea no está planificada */}
        {!isPlanned && (
          <span
            {...listeners}
            className="shrink-0 touch-none cursor-grab active:cursor-grabbing text-gray-300 dark:text-gray-600 hover:text-gray-500"
            aria-label="Arrastrar tarea"
          >
            <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5" fill="currentColor" viewBox="0 0 24 24">
              <circle cx="9" cy="6" r="1.5" /><circle cx="15" cy="6" r="1.5" />
              <circle cx="9" cy="12" r="1.5" /><circle cx="15" cy="12" r="1.5" />
              <circle cx="9" cy="18" r="1.5" /><circle cx="15" cy="18" r="1.5" />
            </svg>
          </span>
        )}

        {task.isNonNegotiable && (
          <span title="No Negociable" className="shrink-0 h-2 w-2 rounded-full bg-orange-500" />
        )}

        {/* Título — clic abre el panel de edición (solo días no pasados) */}
        <span
          className={`truncate flex-1 transition-colors ${
            isPastDay
              ? 'cursor-default text-gray-400 dark:text-gray-500'
              : 'cursor-pointer hover:text-blue-600 dark:hover:text-blue-400'
          }`}
          onClick={() => { if (!isPastDay) setEditing((v) => !v); }}
          onTouchStart={handleTouchStart}
          onTouchEnd={handleTouchEnd}
          onTouchCancel={handleTouchEnd}
          onTouchMove={handleTouchEnd}
        >
          {task.title}
        </span>

        {task.estimatedMinutes > 0 && (
          <span
            className="shrink-0 text-xs text-gray-400"
            onTouchStart={handleTouchStart}
            onTouchEnd={handleTouchEnd}
            onTouchCancel={handleTouchEnd}
            onTouchMove={handleTouchEnd}
          >
            {formatMinutes(task.estimatedMinutes)}
          </span>
        )}
      </div>

      {/* Tooltip flotante con info completa */}
      {hovered && !editing && !isDragging && (
        <div
          className="fixed z-40 w-56 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 shadow-xl p-3 pointer-events-none space-y-2"
          style={tooltipStyle}
        >
          <p className="text-sm font-semibold text-gray-900 dark:text-gray-100 leading-snug">
            {task.title}
          </p>

          {task.description && (
            <p className="text-xs text-gray-500 dark:text-gray-400 line-clamp-3 leading-relaxed">
              {task.description}
            </p>
          )}

          {(task.priority || task.isNonNegotiable) && (
            <div className="flex flex-wrap gap-1.5">
              {task.priority && (
                <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${PRIORITY_COLORS[task.priority]}`}>
                  {PRIORITY_LABEL[task.priority]}
                </span>
              )}
              {task.isNonNegotiable && (
                <span className="inline-flex items-center gap-1 rounded-full bg-orange-100 dark:bg-orange-900/50 px-2 py-0.5 text-xs font-medium text-orange-700 dark:text-orange-300">
                  <span className="h-1.5 w-1.5 rounded-full bg-orange-500" />
                  No Negociable
                </span>
              )}
            </div>
          )}

          {(category || task.estimatedMinutes > 0) && (
            <div className="flex items-center gap-3 text-xs text-gray-500 dark:text-gray-400">
              {category && (
                <span className="flex items-center gap-1">
                  <span
                    className="h-2 w-2 rounded-full shrink-0"
                    style={{ backgroundColor: category.colorCode }}
                  />
                  {category.name}
                </span>
              )}
              {task.estimatedMinutes > 0 && (
                <span>{formatMinutes(task.estimatedMinutes)}</span>
              )}
            </div>
          )}
        </div>
      )}

      {editing && !isPastDay && (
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
              nnLimitReached={nnCount >= 3 && !task.isNonNegotiable}
            />
          </div>
        </div>
      )}
    </>
  );
}