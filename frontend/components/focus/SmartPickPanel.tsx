'use client';

import { TaskResponse } from '@/lib/types';
import { useSmartPick } from '@/hooks/useSmartPick';
import { formatMinutes } from '@/lib/dates';

interface Props {
  onSelect: (task: TaskResponse) => void;
  onClose: () => void;
}

const PRIORITY_LABEL: Record<string, string> = { LOW: 'Baja', MEDIUM: 'Media', HIGH: 'Alta' };
const PRIORITY_COLORS: Record<string, string> = {
  LOW: 'bg-blue-100 text-blue-700 dark:bg-blue-900/50 dark:text-blue-300',
  MEDIUM: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/50 dark:text-yellow-300',
  HIGH: 'bg-red-100 text-red-700 dark:bg-red-900/50 dark:text-red-300',
};

const STATUS_BG: Record<string, string> = {
  IN_PROGRESS: 'bg-green-50 dark:bg-green-950/40 border-green-200 dark:border-green-800',
  PAUSED: 'bg-yellow-50 dark:bg-yellow-950/40 border-yellow-200 dark:border-yellow-800',
};

export default function SmartPickPanel({ onSelect, onClose }: Props) {
  const { data, isLoading, isError, refetch } = useSmartPick(true);

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 dark:bg-black/60"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-2xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-5 pt-5 pb-4 border-b border-gray-100 dark:border-gray-800">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-base font-semibold text-gray-900 dark:text-gray-100">
                ¿Qué hacer ahora?
              </h2>
              <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">
                Sugerencias para hoy basadas en tu capacidad disponible
              </p>
            </div>
            <button
              onClick={onClose}
              className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          {/* Barra de capacidad */}
          {data && (
            <div className="mt-3">
              <div className="flex justify-between text-xs text-gray-500 dark:text-gray-400 mb-1">
                <span>Capacidad del día</span>
                <span>
                  <span className="font-medium text-gray-700 dark:text-gray-300">
                    {formatMinutes(data.minutesAlreadyPlanned)}
                  </span>
                  {' / '}
                  {formatMinutes(data.dailyCapacityMinutes)}
                  {' · '}
                  <span className={`font-medium ${data.minutesAvailable > 0 ? 'text-green-600 dark:text-green-400' : 'text-red-500'}`}>
                    {formatMinutes(data.minutesAvailable)} disponibles
                  </span>
                </span>
              </div>
              <div className="h-1.5 rounded-full bg-gray-100 dark:bg-gray-800 overflow-hidden">
                <div
                  className="h-full rounded-full bg-blue-500 transition-all"
                  style={{
                    width: `${Math.min(100, (data.minutesAlreadyPlanned / data.dailyCapacityMinutes) * 100)}%`,
                  }}
                />
              </div>
            </div>
          )}
        </div>

        {/* Contenido */}
        <div className="px-5 py-4 max-h-96 overflow-y-auto">
          {isLoading && (
            <div className="flex flex-col gap-3">
              {[1, 2, 3].map((i) => (
                <div key={i} className="h-16 rounded-xl bg-gray-100 dark:bg-gray-800 animate-pulse" />
              ))}
            </div>
          )}

          {isError && (
            <div className="text-center py-6">
              <p className="text-sm text-gray-500 dark:text-gray-400 mb-3">
                No se pudieron cargar las sugerencias
              </p>
              <button
                onClick={() => refetch()}
                className="text-xs text-blue-600 dark:text-blue-400 hover:underline"
              >
                Reintentar
              </button>
            </div>
          )}

          {data && data.suggestions.length === 0 && (
            <div className="text-center py-8">
              <p className="text-2xl mb-2">🎉</p>
              <p className="text-sm font-medium text-gray-700 dark:text-gray-300">
                ¡Sin pendientes para hoy!
              </p>
              <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                No hay tareas candidatas dentro de tu capacidad disponible.
              </p>
            </div>
          )}

          {data && data.suggestions.length > 0 && (
            <div className="flex flex-col gap-2">
              <p className="text-xs text-gray-400 dark:text-gray-500 mb-1">
                Selecciona una tarea para iniciar el modo enfoque
              </p>
              {data.suggestions.map((task) => (
                <button
                  key={task.taskId}
                  onClick={() => onSelect(task)}
                  className={`w-full text-left rounded-xl border px-4 py-3 transition-all group hover:border-blue-400 dark:hover:border-blue-500 hover:bg-blue-50 dark:hover:bg-blue-950/40 ${STATUS_BG[task.status] ?? 'bg-gray-50 dark:bg-gray-800 border-gray-200 dark:border-gray-700'}`}
                >
                  <div className="flex items-start gap-3">
                    {task.isNonNegotiable && (
                      <span className="mt-1 shrink-0 h-2 w-2 rounded-full bg-orange-500" />
                    )}
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium text-gray-800 dark:text-gray-100 break-words leading-snug group-hover:text-blue-700 dark:group-hover:text-blue-300 transition-colors">
                        {task.title}
                      </p>
                      {task.description && (
                        <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5 line-clamp-1">
                          {task.description}
                        </p>
                      )}
                      <div className="flex items-center gap-2 mt-1.5 flex-wrap">
                        {task.priority && (
                          <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${PRIORITY_COLORS[task.priority]}`}>
                            {PRIORITY_LABEL[task.priority]}
                          </span>
                        )}
                        {task.estimatedMinutes > 0 && (
                          <span className="text-xs text-gray-400 dark:text-gray-500">
                            {formatMinutes(task.estimatedMinutes)}
                          </span>
                        )}
                      </div>
                    </div>
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-4 w-4 text-gray-300 dark:text-gray-600 group-hover:text-blue-500 shrink-0 mt-0.5 transition-colors"
                      fill="none" viewBox="0 0 24 24" stroke="currentColor"
                    >
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                    </svg>
                  </div>
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}