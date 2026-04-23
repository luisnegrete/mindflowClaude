'use client';

import { useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import { useDraggable } from '@dnd-kit/core';
import { CSS } from '@dnd-kit/utilities';
import { useTranslations } from 'next-intl';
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

const PRIORITY_COLORS: Record<string, string> = {
  LOW: 'bg-brand-100 text-brand-700 dark:bg-brand-900/50 dark:text-brand-300',
  MEDIUM: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/50 dark:text-yellow-300',
  HIGH: 'bg-red-100 text-red-700 dark:bg-red-900/50 dark:text-red-300',
};

export default function WeeklyTaskCard({ task, weekDate, nnCount }: Props) {
  const t = useTranslations('weekly');
  const tTask = useTranslations('taskEdit');
  const PRIORITY_LABEL: Record<string, string> = {
    LOW: tTask('priorityLow'),
    MEDIUM: tTask('priorityMedium'),
    HIGH: tTask('priorityHigh'),
  };
  const [editing, setEditing] = useState(false);
  const [hovered, setHovered] = useState(false);
  const [tooltipStyle, setTooltipStyle] = useState<React.CSSProperties>({});
  const cardRef = useRef<HTMLDivElement | null>(null);
  const touchTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const lastTouchTimeRef = useRef<number>(0);

  const isReadOnly = (task.targetDate ? isPast(new Date(task.targetDate + 'T00:00:00')) : false)
    || task.status === 'COMPLETED';

  const STATUS_BG: Record<string, string> = {
    IN_PROGRESS: 'bg-green-50  dark:bg-green-950/40  border-green-200  dark:border-green-800',
    PAUSED:      'bg-yellow-50 dark:bg-yellow-950/40 border-yellow-200 dark:border-yellow-800',
    COMPLETED:   'bg-brand-50 dark:bg-brand-950/40 border-brand-200 dark:border-brand-800',
  };
  const cardBg = STATUS_BG[task.status] ?? 'bg-white dark:bg-gray-900 border-gray-200 dark:border-gray-700';

  const tCat = useTranslations('categories');
  const SYSTEM_CAT_KEYS = ['cat_1', 'cat_2', 'cat_3', 'cat_4', 'cat_5', 'cat_6', 'cat_7', 'cat_8'] as const;
  function catName(id: number | null, fallback: string) {
    if (id !== null && id >= 1 && id <= 8) return tCat(SYSTEM_CAT_KEYS[id - 1]);
    return fallback;
  }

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
    const tooltipWidth = 224;  // w-56
    const tooltipHeight = 220; // altura máxima estimada del tooltip
    const spaceRight = window.innerWidth - rect.right;
    const left = spaceRight >= tooltipWidth + 12
      ? rect.right + 8
      : rect.left - tooltipWidth - 8;
    // Si el tooltip se saldría por abajo, lo sube para que quede dentro del viewport
    const top = Math.min(rect.top, window.innerHeight - tooltipHeight - 8);
    return { top: Math.max(8, top), left: Math.max(8, left) };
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
        className={`flex items-center gap-2 rounded-lg border px-2 py-2 text-sm select-none ${cardBg}`}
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
            isReadOnly
              ? 'cursor-default text-gray-400 dark:text-gray-500'
              : 'cursor-pointer hover:text-brand-600 dark:hover:text-brand-400'
          }`}
          onClick={() => { if (!isReadOnly) setEditing(true); }}
          onTouchStart={handleTouchStart}
          onTouchEnd={handleTouchEnd}
          onTouchCancel={handleTouchEnd}
          onTouchMove={handleTouchEnd}
        >
          {task.title}
        </span>

        {task.status === 'COMPLETED' && task.focusElapsedSeconds > 0 ? (
          <span
            className="shrink-0 inline-flex items-center gap-1 text-xs text-brand-500 dark:text-brand-400"
            title={t('titleActualTime')}
            onTouchStart={handleTouchStart}
            onTouchEnd={handleTouchEnd}
            onTouchCancel={handleTouchEnd}
            onTouchMove={handleTouchEnd}
          >
            <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            {formatMinutes(Math.ceil(task.focusElapsedSeconds / 60))}
          </span>
        ) : task.estimatedMinutes > 0 ? (
          <span
            className="shrink-0 text-xs text-gray-400"
            onTouchStart={handleTouchStart}
            onTouchEnd={handleTouchEnd}
            onTouchCancel={handleTouchEnd}
            onTouchMove={handleTouchEnd}
          >
            {formatMinutes(task.estimatedMinutes)}
          </span>
        ) : null}
      </div>

      {/* Tooltip flotante con info completa — portal para escapar el stacking context del padre */}
      {hovered && !editing && !isDragging && createPortal(
        <div
          className="fixed z-40 w-56 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 shadow-xl p-3 pointer-events-none space-y-2"
          style={tooltipStyle}
        >
          {/* Status badge — solo para estados relevantes */}
          {task.status === 'COMPLETED' && (
            <div className="flex items-center gap-1.5 rounded-lg bg-brand-50 dark:bg-brand-950/50 px-2 py-1">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5 text-brand-500 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M5 13l4 4L19 7" />
              </svg>
              <span className="text-xs font-semibold text-brand-600 dark:text-brand-400">{t('statusCompleted')}</span>
            </div>
          )}
          {task.status === 'PAUSED' && (
            <div className="flex items-center gap-1.5 rounded-lg bg-yellow-50 dark:bg-yellow-950/50 px-2 py-1">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5 text-yellow-500 shrink-0" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 4h4v16H6zm8 0h4v16h-4z" />
              </svg>
              <span className="text-xs font-semibold text-yellow-600 dark:text-yellow-400">{t('statusPaused')}</span>
            </div>
          )}
          {task.status === 'IN_PROGRESS' && (
            <div className="flex items-center gap-1.5 rounded-lg bg-green-50 dark:bg-green-950/50 px-2 py-1">
              <span className="h-2 w-2 rounded-full bg-green-500 animate-pulse shrink-0" />
              <span className="text-xs font-semibold text-green-600 dark:text-green-400">{t('statusInProgress')}</span>
            </div>
          )}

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
                  {t('nonNegotiable')}
                </span>
              )}
            </div>
          )}

          {category && (
            <div className="flex items-center gap-1 text-xs text-gray-500 dark:text-gray-400">
              <span
                className="h-2 w-2 rounded-full shrink-0"
                style={{ backgroundColor: category.colorCode }}
              />
              {catName(category.categoryId, category.name)}
            </div>
          )}

          {task.status === 'COMPLETED' ? (
            <div className="flex flex-col gap-0.5 text-xs">
              {task.focusElapsedSeconds > 0 ? (
                <>
                  <span className="flex items-center gap-1 font-medium text-brand-600 dark:text-brand-400">
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                    {t('timeSpent')} {formatMinutes(Math.ceil(task.focusElapsedSeconds / 60))}
                  </span>
                  {task.estimatedMinutes > 0 && (
                    <span className="text-gray-400 dark:text-gray-500 line-through pl-4">
                      {t('estimatedLabel')} {formatMinutes(task.estimatedMinutes)}
                    </span>
                  )}
                </>
              ) : task.estimatedMinutes > 0 ? (
                <span className="text-gray-400 dark:text-gray-500">
                  Estimado: {formatMinutes(task.estimatedMinutes)}
                </span>
              ) : null}
            </div>
          ) : task.estimatedMinutes > 0 ? (
            <div className="text-xs text-gray-500 dark:text-gray-400">
              {formatMinutes(task.estimatedMinutes)}
            </div>
          ) : null}
        </div>,
        document.body,
      )}

      {editing && !isReadOnly && task.status !== 'COMPLETED' && (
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