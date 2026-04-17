'use client';

import { useRef, useState, useEffect } from 'react';
import { useTranslations } from 'next-intl';
import { useQueryClient } from '@tanstack/react-query';
import { TaskResponse, Priority, WeeklyContainerResponse } from '@/lib/types';
import { useUpdateTask } from '@/hooks/useUpdateTask';
import { useCategories } from '@/hooks/useCategories';
import { getMondayOf, toISODate, formatMinutes } from '@/lib/dates';
import { weeklyQueryKey } from '@/hooks/useWeeklyContainer';

interface Props {
  task: TaskResponse;
  onClose: () => void;
  /** Pasa true cuando el día ya tiene 3 NN y la tarea aún no lo es */
  nnLimitReached?: boolean;
  /** Muestra los botones de prioridad en columna en lugar de fila */
  verticalPriority?: boolean;
}

const PRIORITY_COLORS: Record<Priority, string> = {
  LOW:    'border-brand-300 dark:border-brand-700 text-brand-500 dark:text-brand-400 hover:border-brand-400',
  MEDIUM: 'border-yellow-400 text-yellow-600 dark:text-yellow-400 hover:border-yellow-500',
  HIGH:   'border-red-400 text-red-600 dark:text-red-400 hover:border-red-500',
};

const PRIORITY_ACTIVE: Record<Priority, string> = {
  LOW:    'bg-brand-500 border-brand-500 text-white',
  MEDIUM: 'bg-yellow-500 border-yellow-500 text-white',
  HIGH:   'bg-red-500 border-red-500 text-white',
};

export default function TaskEditPanel({ task, onClose, nnLimitReached = false, verticalPriority = false }: Props) {
  const t = useTranslations('taskEdit');
  const { mutate: updateTask, isPending } = useUpdateTask();

  const PRIORITIES: { value: Priority; label: string; color: string }[] = [
    { value: 'LOW',    label: t('priorityLow'),    color: PRIORITY_COLORS.LOW },
    { value: 'MEDIUM', label: t('priorityMedium'), color: PRIORITY_COLORS.MEDIUM },
    { value: 'HIGH',   label: t('priorityHigh'),   color: PRIORITY_COLORS.HIGH },
  ];
  const { data: categories } = useCategories();
  const queryClient = useQueryClient();

  const [title, setTitle] = useState(task.title);
  const [description, setDescription] = useState(task.description ?? '');
  const [priority, setPriority] = useState<Priority | null>(task.priority);
  const [estimatedMinutes, setEstimatedMinutes] = useState<string>(
    task.estimatedMinutes > 0 ? String(task.estimatedMinutes) : '',
  );
  const [isNonNegotiable, setIsNonNegotiable] = useState(task.isNonNegotiable);
  const [categoryId, setCategoryId] = useState<number | null>(task.categoryId);
  const [catOpen, setCatOpen] = useState(false);
  const catRef = useRef<HTMLDivElement>(null);
  const [missingFields, setMissingFields] = useState<string[]>([]);
  const [showIncomplete, setShowIncomplete] = useState(false);

  // Límite 8h/día — solo aplica a tareas ya planificadas (con targetDate)
  const dayLimitError = (() => {
    if (!task.targetDate) return null;
    const mins = estimatedMinutes ? Number(estimatedMinutes) : 0;
    if (mins <= 0) return null;
    const weekDate = toISODate(getMondayOf(new Date(task.targetDate + 'T00:00:00')));
    const weekData = queryClient.getQueryData<WeeklyContainerResponse>(weeklyQueryKey(weekDate));
    const dayTotal = weekData?.tasks
      .filter((t) => t.targetDate === task.targetDate && t.taskId !== task.taskId)
      .reduce((sum, t) => {
        const mins = t.status === 'COMPLETED'
          ? (t.focusElapsedSeconds > 0 ? Math.ceil(t.focusElapsedSeconds / 60) : (t.estimatedMinutes ?? 0))
          : (t.estimatedMinutes ?? 0);
        return sum + mins;
      }, 0) ?? 0;
    return dayTotal + mins > 480
      ? t('dayLimitError', { planned: formatMinutes(dayTotal), total: formatMinutes(dayTotal + mins) })
      : null;
  })();

  // Cierra el dropdown al hacer clic fuera
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (catRef.current && !catRef.current.contains(e.target as Node)) {
        setCatOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const plannedWithoutTime = !!task.targetDate && (!estimatedMinutes || Number(estimatedMinutes) <= 0);

  function requestSave() {
    if (estimatedMinutes && Number(estimatedMinutes) > 480) return;
    if (plannedWithoutTime) return;
    if (dayLimitError) return;

    const missing: string[] = [];
    if (!description.trim()) missing.push(t('description'));
    if (!priority) missing.push(t('priority'));
    if (!categoryId) missing.push(t('category'));
    if (!estimatedMinutes) missing.push(t('estimatedTime'));

    if (missing.length > 0) {
      setMissingFields(missing);
      setShowIncomplete(true);
    } else {
      handleSave();
    }
  }

  function handleSave() {
    const trimmedTitle = title.trim();
    if (!trimmedTitle) return;

    updateTask(
      {
        taskId: task.taskId,
        data: {
          title: trimmedTitle,
          description: description.trim() || null,
          priority,
          isNonNegotiable,
          estimatedMinutes: estimatedMinutes ? Number(estimatedMinutes) : null,
          categoryId,
          targetDate: task.targetDate,
          rawData: task.rawData,
        },
      },
      { onSuccess: onClose },
    );
  }

  const nnDisabled = nnLimitReached && !isNonNegotiable;
  const selectedCat = categories?.find((c) => c.categoryId === categoryId) ?? null;

  return (
    <div className="relative rounded-xl border border-brand-200 dark:border-brand-900 bg-brand-50 dark:bg-brand-950 px-4 py-4 space-y-4">

      {/* Título */}
      <div>
        <label className="block text-xs font-medium text-brand-700 dark:text-brand-300 mb-1">
          {t('title')}
        </label>
        <input
          type="text"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500"
        />
      </div>

      {/* Descripción */}
      <div>
        <label className="block text-xs font-medium text-brand-700 dark:text-brand-300 mb-1">
          {t('description')}
        </label>
        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder={t('descriptionPlaceholder')}
          rows={2}
          className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-brand-500"
        />
      </div>

      {/* Prioridad */}
      <div>
        <p className="text-xs font-medium text-brand-700 dark:text-brand-300 mb-2">{t('priority')}</p>
        <div className={`flex gap-2 ${verticalPriority ? 'flex-col' : 'flex-row'}`}>
          {PRIORITIES.map(({ value, label, color }) => {
            const isActive = priority === value;
            return (
              <button
                key={value}
                type="button"
                onClick={() => setPriority(isActive ? null : value)}
                className={`rounded-lg border px-3 py-1 text-xs font-medium transition-colors ${
                  isActive ? PRIORITY_ACTIVE[value] : `bg-white dark:bg-gray-900 ${color}`
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Categoría — dropdown custom con punto de color */}
      {categories && categories.length > 0 && (
        <div ref={catRef} className="relative">
          <label className="block text-xs font-medium text-brand-700 dark:text-brand-300 mb-1">
            {t('category')}
          </label>
          <button
            type="button"
            onClick={() => setCatOpen((v) => !v)}
            className="w-full flex items-center gap-2 rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm text-left focus:outline-none focus:ring-2 focus:ring-brand-500"
          >
            {selectedCat ? (
              <>
                <span
                  className="shrink-0 w-2.5 h-2.5 rounded-full"
                  style={{ backgroundColor: selectedCat.colorCode }}
                />
                <span className="flex-1 text-gray-800 dark:text-gray-200">{selectedCat.name}</span>
              </>
            ) : (
              <span className="flex-1 text-gray-400">{t('noCategory')}</span>
            )}
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-gray-400 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
            </svg>
          </button>

          {catOpen && (
            <ul className="absolute z-10 mt-1 w-full rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 shadow-lg py-1 max-h-52 overflow-y-auto">
              <li>
                <button
                  type="button"
                  onClick={() => { setCategoryId(null); setCatOpen(false); }}
                  className={`w-full flex items-center gap-2 px-3 py-2 text-sm text-left hover:bg-gray-50 dark:hover:bg-gray-800 transition-colors ${
                    categoryId === null ? 'font-medium text-brand-600 dark:text-brand-400' : 'text-gray-500 dark:text-gray-400'
                  }`}
                >
                  <span className="w-2.5 h-2.5 rounded-full border border-gray-300 dark:border-gray-600 shrink-0" />
                  {t('noCategory')}
                </button>
              </li>
              {categories.map((cat) => (
                <li key={cat.categoryId}>
                  <button
                    type="button"
                    onClick={() => { setCategoryId(cat.categoryId); setCatOpen(false); }}
                    className={`w-full flex items-center gap-2 px-3 py-2 text-sm text-left hover:bg-gray-50 dark:hover:bg-gray-800 transition-colors ${
                      categoryId === cat.categoryId
                        ? 'font-medium text-brand-600 dark:text-brand-400'
                        : 'text-gray-700 dark:text-gray-300'
                    }`}
                  >
                    <span
                      className="shrink-0 w-2.5 h-2.5 rounded-full"
                      style={{ backgroundColor: cat.colorCode }}
                    />
                    {cat.name}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      {/* Tiempo estimado + No Negociable en la misma fila */}
      <div className="flex items-end gap-4">
        <div className="flex-1">
          <label className="block text-xs font-medium text-brand-700 dark:text-brand-300 mb-1">
            {t('estimatedTime')}
          </label>
          <input
            type="number"
            min={0}
            max={480}
            value={estimatedMinutes}
            onKeyDown={(e) => {
              if (['e', 'E', '+', '-', '.'].includes(e.key)) e.preventDefault();
            }}
            onChange={(e) => setEstimatedMinutes(e.target.value)}
            placeholder="0"
            className={`w-full rounded-lg border px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500 bg-white dark:bg-gray-900 ${
              (estimatedMinutes && Number(estimatedMinutes) > 480) || plannedWithoutTime
                ? 'border-red-400 dark:border-red-500'
                : 'border-gray-300 dark:border-gray-700'
            }`}
          />
          {estimatedMinutes && Number(estimatedMinutes) > 480 && (
            <p className="mt-1 text-xs text-red-500">
              {t('timeLimitError')}
            </p>
          )}
          {plannedWithoutTime && (
            <p className="mt-1 text-xs text-red-500">{t('noTimeError')}</p>
          )}
          {dayLimitError && (
            <p className="mt-1 text-xs text-red-500">{dayLimitError}</p>
          )}
        </div>

        <div className="flex flex-col items-start gap-1 pb-2">
          <label
            className={`flex items-center gap-2 select-none ${nnDisabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}`}
          >
            <div
              onClick={() => !nnDisabled && setIsNonNegotiable((v) => !v)}
              className={`relative w-9 h-5 rounded-full transition-colors ${
                isNonNegotiable ? 'bg-brand-600' : 'bg-gray-300 dark:bg-gray-600'
              }`}
            >
              <span
                className={`absolute top-0.5 left-0.5 w-4 h-4 rounded-full bg-white shadow transition-transform ${
                  isNonNegotiable ? 'translate-x-4' : 'translate-x-0'
                }`}
              />
            </div>
            <span className="text-xs font-medium text-brand-700 dark:text-brand-300">
              {t('nonNegotiable')}
            </span>
          </label>
          {nnDisabled && (
            <p className="text-xs text-orange-500">{t('nnLimitReached')}</p>
          )}
        </div>
      </div>

      {/* Acciones */}
      <div className="flex justify-end gap-2 pt-1">
        <button
          type="button"
          onClick={onClose}
          disabled={isPending}
          className="text-xs text-gray-500 hover:text-gray-700 dark:hover:text-gray-300 px-3 py-1.5 rounded-lg transition-colors"
        >
          {t('cancel')}
        </button>
        <button
          type="button"
          onClick={requestSave}
          disabled={isPending || !title.trim()}
          className="rounded-lg bg-brand-600 hover:bg-brand-700 disabled:opacity-50 text-white text-xs font-medium px-4 py-1.5 transition-colors"
        >
          {isPending ? '…' : t('save')}
        </button>
      </div>

      {/* Modal: datos incompletos */}
      {showIncomplete && (
        <div className="absolute inset-0 z-10 flex items-center justify-center rounded-xl bg-black/40 p-4">
          <div className="w-full rounded-xl bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 shadow-xl px-5 py-4 space-y-3">
            <p className="text-sm font-semibold text-gray-800 dark:text-gray-100">
              {t('incompleteTitle')}
            </p>
            <ul className="space-y-1">
              {missingFields.map((f) => (
                <li key={f} className="flex items-center gap-2 text-xs text-gray-600 dark:text-gray-400">
                  <span className="w-1.5 h-1.5 rounded-full bg-orange-400 shrink-0" />
                  {f}
                </li>
              ))}
            </ul>
            <p className="text-xs text-gray-500 dark:text-gray-400">
              {t('incompleteMessage')}
            </p>
            <div className="flex gap-2 pt-1">
              <button
                type="button"
                onClick={() => setShowIncomplete(false)}
                className="flex-1 rounded-lg border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-800 text-xs font-medium text-gray-700 dark:text-gray-300 py-1.5 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
              >
                {t('cancel')}
              </button>
              <button
                type="button"
                onClick={() => { setShowIncomplete(false); handleSave(); }}
                className="flex-1 rounded-lg bg-brand-600 hover:bg-brand-700 text-white text-xs font-medium py-1.5 transition-colors"
              >
                {t('save')}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}