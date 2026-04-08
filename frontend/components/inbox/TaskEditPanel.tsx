'use client';

import { useState } from 'react';
import { TaskResponse, Priority } from '@/lib/types';
import { useUpdateTask } from '@/hooks/useUpdateTask';

interface Props {
  task: TaskResponse;
  onClose: () => void;
}

const PRIORITIES: { value: Priority; label: string; color: string }[] = [
  { value: 'LOW',    label: 'Baja',   color: 'border-gray-300 dark:border-gray-600 text-gray-500 dark:text-gray-400 hover:border-gray-400' },
  { value: 'MEDIUM', label: 'Media',  color: 'border-yellow-400 text-yellow-600 dark:text-yellow-400 hover:border-yellow-500' },
  { value: 'HIGH',   label: 'Alta',   color: 'border-red-400 text-red-600 dark:text-red-400 hover:border-red-500' },
];

const PRIORITY_ACTIVE: Record<Priority, string> = {
  LOW:    'bg-gray-100 dark:bg-gray-800 border-gray-400 dark:border-gray-500 text-gray-700 dark:text-gray-300',
  MEDIUM: 'bg-yellow-50 dark:bg-yellow-950 border-yellow-500 text-yellow-700 dark:text-yellow-300',
  HIGH:   'bg-red-50 dark:bg-red-950 border-red-500 text-red-700 dark:text-red-300',
};

export default function TaskEditPanel({ task, onClose }: Props) {
  const { mutate: updateTask, isPending } = useUpdateTask();

  const [description, setDescription] = useState(task.description ?? '');
  const [priority, setPriority] = useState<Priority | null>(task.priority);
  const [estimatedMinutes, setEstimatedMinutes] = useState<string>(
    task.estimatedMinutes > 0 ? String(task.estimatedMinutes) : '',
  );
  const [isNonNegotiable, setIsNonNegotiable] = useState(task.isNonNegotiable);

  function handleSave() {
    updateTask(
      {
        taskId: task.taskId,
        data: {
          title: task.title,
          description: description.trim() || null,
          priority,
          isNonNegotiable,
          estimatedMinutes: estimatedMinutes ? Number(estimatedMinutes) : null,
        },
      },
      { onSuccess: onClose },
    );
  }

  return (
    <div className="rounded-xl border border-blue-200 dark:border-blue-900 bg-blue-50 dark:bg-blue-950 px-4 py-4 space-y-4">

      {/* Descripción */}
      <div>
        <label className="block text-xs font-medium text-blue-700 dark:text-blue-300 mb-1">
          Descripción
        </label>
        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Añade más contexto…"
          rows={2}
          className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      {/* Prioridad */}
      <div>
        <p className="text-xs font-medium text-blue-700 dark:text-blue-300 mb-2">Prioridad</p>
        <div className="flex gap-2">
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

      {/* Tiempo estimado + No Negociable en la misma fila */}
      <div className="flex items-end gap-4">
        <div className="flex-1">
          <label className="block text-xs font-medium text-blue-700 dark:text-blue-300 mb-1">
            Tiempo estimado (min)
          </label>
          <input
            type="number"
            min={0}
            value={estimatedMinutes}
            onChange={(e) => setEstimatedMinutes(e.target.value)}
            placeholder="0"
            className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <label className="flex items-center gap-2 pb-2 cursor-pointer select-none">
          <div
            onClick={() => setIsNonNegotiable((v) => !v)}
            className={`relative w-9 h-5 rounded-full transition-colors ${
              isNonNegotiable ? 'bg-blue-600' : 'bg-gray-300 dark:bg-gray-600'
            }`}
          >
            <span
              className={`absolute top-0.5 left-0.5 w-4 h-4 rounded-full bg-white shadow transition-transform ${
                isNonNegotiable ? 'translate-x-4' : 'translate-x-0'
              }`}
            />
          </div>
          <span className="text-xs font-medium text-blue-700 dark:text-blue-300">
            No Negociable
          </span>
        </label>
      </div>

      {/* Acciones */}
      <div className="flex justify-end gap-2 pt-1">
        <button
          type="button"
          onClick={onClose}
          disabled={isPending}
          className="text-xs text-gray-500 hover:text-gray-700 dark:hover:text-gray-300 px-3 py-1.5 rounded-lg transition-colors"
        >
          Cancelar
        </button>
        <button
          type="button"
          onClick={handleSave}
          disabled={isPending}
          className="rounded-lg bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white text-xs font-medium px-4 py-1.5 transition-colors"
        >
          {isPending ? 'Guardando…' : 'Guardar'}
        </button>
      </div>
    </div>
  );
}