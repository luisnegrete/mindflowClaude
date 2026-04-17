'use client';

import { useEffect, useRef, useState } from 'react';
import { useTranslations } from 'next-intl';
import { useLocale } from 'next-intl';
import { useQueryClient } from '@tanstack/react-query';
import { TaskResponse, StopFocusRequest } from '@/lib/types';
import { apiClient, getAccessToken } from '@/lib/axios';
import { useFocusTimer } from '@/hooks/useFocusTimer';
import { useCategories } from '@/hooks/useCategories';
import { INBOX_QUERY_KEY } from '@/hooks/useInbox';
import StopFocusModal from './StopFocusModal';

const PRIORITY_CLASS: Record<string, string> = {
  LOW:    'bg-brand-100 dark:bg-brand-900/40 text-brand-700 dark:text-brand-300',
  MEDIUM: 'bg-yellow-100 dark:bg-yellow-900/40 text-yellow-700 dark:text-yellow-300',
  HIGH:   'bg-red-100 dark:bg-red-900/40 text-red-700 dark:text-red-300',
};

interface Props {
  task: TaskResponse;
  onClose: () => void;
}

function formatElapsed(seconds: number): string {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = seconds % 60;
  const mm = String(m).padStart(2, '0');
  const ss = String(s).padStart(2, '0');
  return h > 0 ? `${h}:${mm}:${ss}` : `${mm}:${ss}`;
}

export default function FocusTimerView({ task, onClose }: Props) {
  const t = useTranslations('focus');
  const tTask = useTranslations('taskEdit');
  const locale = useLocale();
  const PRIORITY_META: Record<string, { label: string; className: string }> = {
    LOW:    { label: tTask('priorityLow'),    className: PRIORITY_CLASS.LOW },
    MEDIUM: { label: tTask('priorityMedium'), className: PRIORITY_CLASS.MEDIUM },
    HIGH:   { label: tTask('priorityHigh'),   className: PRIORITY_CLASS.HIGH },
  };
  const { session, localElapsed, isPending, nudge, error, start, pause, resume, stop, dismissNudge } =
    useFocusTimer();
  const queryClient = useQueryClient();
  const { data: categories } = useCategories();
  const [showStop, setShowStop] = useState(false);
  const [showCloseConfirm, setShowCloseConfirm] = useState(false);

  // Start session as soon as the view mounts
  useEffect(() => {
    start(task);
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  // Invalidate planning cache whenever session status changes (IN_PROGRESS ↔ PAUSED)
  useEffect(() => {
    if (session) {
      queryClient.invalidateQueries({ queryKey: ['planning', 'week'] });
      queryClient.invalidateQueries({ queryKey: ['planning', 'smart-pick'] });
      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    }
  }, [session?.status]); // eslint-disable-line react-hooks/exhaustive-deps

  // Actualizar título de la pestaña con el tiempo transcurrido
  useEffect(() => {
    const originalTitle = document.title;
    return () => {
      document.title = originalTitle;
    };
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    if (!session) return;
    if (session.status === 'ACTIVE') {
      document.title = `⏱ ${formatElapsed(localElapsed)} — MindFlow`;
    } else {
      document.title = `⏸ ${t('statusPaused')} — MindFlow`;
    }
  }, [localElapsed, session?.status]); // eslint-disable-line react-hooks/exhaustive-deps

  const isActive = session?.status === 'ACTIVE';
  const isPaused = session?.status === 'PAUSED';

  // Ref para acceder al estado más reciente sin stale closure
  const isActiveRef = useRef(false);
  isActiveRef.current = isActive;

  // Pausar automáticamente al cerrar la página o cambiar de pestaña
  useEffect(() => {
    if (!session) return;

    const apiBase = (process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080/api/v1');

    function pauseOnClose() {
      if (!isActiveRef.current) return;
      const token = getAccessToken();
      // keepalive: true garantiza que el request se complete aunque la página se esté descargando
      fetch(`${apiBase}/focus/pause`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${token ?? ''}` },
        keepalive: true,
      }).catch(() => {});
    }

    window.addEventListener('beforeunload', pauseOnClose);

    return () => {
      window.removeEventListener('beforeunload', pauseOnClose);
    };
  }, [session]); // eslint-disable-line react-hooks/exhaustive-deps

  /** Detiene la sesión de enfoque y marca la tarea como COMPLETED */
  async function finishTask(req: StopFocusRequest) {
    await stop(req);
    await apiClient.patch(`/tasks/${task.taskId}/status`, { status: 'COMPLETED' });
    queryClient.invalidateQueries({ queryKey: ['planning', 'week'] });
    queryClient.invalidateQueries({ queryKey: ['planning', 'smart-pick'] });
    queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
    setShowStop(false);
    onClose();
  }

  const statusBg = isActive
    ? 'bg-green-50 dark:bg-green-950/40 border-green-200 dark:border-green-800'
    : isPaused
    ? 'bg-yellow-50 dark:bg-yellow-950/40 border-yellow-200 dark:border-yellow-800'
    : 'bg-white dark:bg-gray-900 border-gray-200 dark:border-gray-700';

  return (
    <div className="fixed inset-0 z-50 flex items-end sm:items-center justify-center p-4 bg-black/50 dark:bg-black/70">
      <div className={`relative w-full max-w-md rounded-2xl border shadow-2xl overflow-hidden ${statusBg}`}>

        {/* Header */}
        <div className={`px-5 pt-5 pb-4 border-b ${
          isActive ? 'border-green-200 dark:border-green-800'
          : isPaused ? 'border-yellow-200 dark:border-yellow-800'
          : 'border-gray-100 dark:border-gray-800'
        }`}>
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0 flex-1">
              <p className="text-xs text-gray-500 dark:text-gray-400 font-medium uppercase tracking-wide mb-0.5">
                {t('focusMode')}
              </p>
              <h2 className="text-sm font-semibold text-gray-900 dark:text-gray-100 break-words leading-snug">
                {task.title}
              </h2>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              {/* Status dot */}
              <span
                className={`h-2.5 w-2.5 rounded-full ${
                  isActive
                    ? 'bg-green-500 animate-pulse'
                    : isPaused
                    ? 'bg-yellow-400'
                    : 'bg-gray-300 dark:bg-gray-600'
                }`}
                title={isActive ? t('statusActive') : isPaused ? t('statusPaused') : t('statusStarting')}
              />
              {/* Close button — only when session is active */}
              {session && (
                <button
                  type="button"
                  onClick={() => {
                    if (isPaused) {
                      queryClient.invalidateQueries({ queryKey: ['planning', 'week'] });
                      queryClient.invalidateQueries({ queryKey: ['planning', 'smart-pick'] });
                      queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
                      onClose();
                    } else {
                      setShowCloseConfirm(true);
                    }
                  }}
                  disabled={isPending}
                  className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-200 disabled:opacity-40 transition-colors"
                  title={t('close')}
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              )}
            </div>
          </div>
        </div>

        {/* Task info */}
        <div className="px-5 py-3 space-y-2 border-b border-gray-100 dark:border-gray-800">
          {/* Badges row */}
          <div className="flex flex-wrap gap-1.5">
            {task.priority && (() => {
              const meta = PRIORITY_META[task.priority];
              return (
                <span className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium ${meta.className}`}>
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M4 3h16l-4 9 4 9H4V3z"/>
                  </svg>
                  {meta.label}
                </span>
              );
            })()}
            {task.isNonNegotiable && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium bg-brand-100 dark:bg-brand-900/40 text-brand-700 dark:text-brand-300">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                </svg>
                {tTask('nonNegotiable')}
              </span>
            )}
            {task.estimatedMinutes > 0 && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                {task.estimatedMinutes} min
              </span>
            )}
            {task.targetDate && (
              <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium bg-gray-100 dark:bg-gray-800 text-gray-600 dark:text-gray-400">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                </svg>
                {new Date(task.targetDate + 'T12:00:00').toLocaleDateString(locale, { weekday: 'short', day: 'numeric', month: 'short' })}
              </span>
            )}
            {task.categoryId && categories && (() => {
              const cat = categories.find(c => c.categoryId === task.categoryId);
              if (!cat) return null;
              return (
                <span
                  className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-medium"
                  style={{ backgroundColor: cat.colorCode + '22', color: cat.colorCode }}
                >
                  <span className="h-1.5 w-1.5 rounded-full" style={{ backgroundColor: cat.colorCode }} />
                  {cat.name}
                </span>
              );
            })()}
          </div>

          {/* Description */}
          {task.description && (
            <p className="text-xs text-gray-500 dark:text-gray-400 leading-relaxed">
              {task.description}
            </p>
          )}
        </div>

        {/* Timer display */}
        <div className="flex flex-col items-center px-5 py-6">
          <span
            className={`font-mono text-5xl font-bold tabular-nums tracking-tight transition-colors ${
              isActive
                ? 'text-gray-900 dark:text-gray-100'
                : 'text-gray-400 dark:text-gray-500'
            }`}
          >
            {session ? formatElapsed(localElapsed) : '—'}
          </span>
          <p className={`mt-1.5 text-xs ${error ? 'text-red-500' : 'text-gray-400 dark:text-gray-500'}`}>
            {error ?? (isActive ? t('statusActive') : isPaused ? t('statusPaused') : t('statusStarting'))}
          </p>
        </div>

        {/* Nudge banner */}
        {nudge && (
          <div className="mx-5 mb-4 flex items-start gap-3 rounded-xl border border-orange-300 dark:border-orange-700 bg-orange-50 dark:bg-orange-950 px-4 py-3">
            <span className="shrink-0 mt-0.5 h-2 w-2 rounded-full bg-orange-500" />
            <div className="flex-1 min-w-0">
              <p className="text-xs font-semibold text-orange-800 dark:text-orange-200">
                {nudge.type === 'AUTO_PAUSE' ? t('nudgeAutoPause') : t('nudgeInactivity')}
              </p>
              <p className="text-xs text-orange-700 dark:text-orange-300 mt-0.5">{nudge.message}</p>
            </div>
            <button
              onClick={dismissNudge}
              className="shrink-0 text-orange-400 hover:text-orange-600 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        )}

        {/* Controls */}
        <div className="flex gap-3 px-5 pb-5">
          {/* Pause / Resume */}
          {isActive && (
            <button
              type="button"
              onClick={pause}
              disabled={isPending}
              className="flex-1 flex items-center justify-center gap-2 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 hover:bg-gray-50 dark:hover:bg-gray-700 text-sm font-medium text-gray-700 dark:text-gray-300 py-3 disabled:opacity-50 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 4h4v16H6zm8 0h4v16h-4z" />
              </svg>
              {t('pauseFocus')}
            </button>
          )}
          {isPaused && (
            <button
              type="button"
              onClick={resume}
              disabled={isPending}
              className="flex-1 flex items-center justify-center gap-2 rounded-xl bg-brand-600 hover:bg-brand-700 text-sm font-medium text-white py-3 disabled:opacity-50 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" />
              </svg>
              {t('resumeFocus')}
            </button>
          )}

          {/* Finalizar Tarea */}
          {session && (
            <button
              type="button"
              onClick={() => setShowStop(true)}
              disabled={isPending}
              className="flex-1 flex items-center justify-center gap-2 rounded-xl bg-green-600 hover:bg-green-700 text-sm font-medium text-white py-3 disabled:opacity-50 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M5 13l4 4L19 7" />
              </svg>
              {t('completeFocus')}
            </button>
          )}

          {/* Loading / Error / Cancel (before session starts) */}
          {!session && !error && (
            <button
              type="button"
              onClick={onClose}
              className="flex-1 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-sm font-medium text-gray-700 dark:text-gray-300 py-3 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
            >
              {t('cancel')}
            </button>
          )}
          {!session && error && (
            <>
              <button
                type="button"
                onClick={() => start(task)}
                disabled={isPending}
                className="flex-1 rounded-xl bg-brand-600 hover:bg-brand-700 disabled:opacity-50 text-white text-sm font-medium py-3 transition-colors"
              >
                {t('retry')}
              </button>
              <button
                type="button"
                onClick={onClose}
                disabled={isPending}
                className="flex-1 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-sm font-medium text-gray-700 dark:text-gray-300 py-3 hover:bg-gray-50 dark:hover:bg-gray-700 disabled:opacity-50 transition-colors"
              >
                {t('close')}
              </button>
            </>
          )}
        </div>

        {/* Close confirmation overlay */}
        {showCloseConfirm && (
          <div className="absolute inset-0 z-10 flex items-center justify-center rounded-2xl bg-black/50 p-5">
            <div className="w-full rounded-2xl bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 shadow-2xl px-5 py-5 space-y-3">
              <div className="flex items-start gap-3">
                <span className="shrink-0 mt-0.5 h-8 w-8 rounded-full bg-yellow-100 dark:bg-yellow-900/40 flex items-center justify-center">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-yellow-600 dark:text-yellow-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 9v6m4-6v6M9 4h1m4 0h1M5 20h14a2 2 0 002-2V6a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                </span>
                <div>
                  <p className="text-sm font-semibold text-gray-900 dark:text-gray-100">
                    {t('closeConfirmTitle')}
                  </p>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-1 leading-relaxed">
                    {t('closeConfirmDesc')}
                  </p>
                </div>
              </div>
              <div className="flex gap-2 pt-1">
                <button
                  type="button"
                  onClick={() => setShowCloseConfirm(false)}
                  disabled={isPending}
                  className="flex-1 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-xs font-medium text-gray-700 dark:text-gray-300 py-2.5 hover:bg-gray-50 dark:hover:bg-gray-700 disabled:opacity-50 transition-colors"
                >
                  {t('keepWorking')}
                </button>
                <button
                  type="button"
                  disabled={isPending}
                  onClick={async () => {
                    if (isActive) await pause();
                    queryClient.invalidateQueries({ queryKey: ['planning', 'week'] });
                    queryClient.invalidateQueries({ queryKey: ['planning', 'smart-pick'] });
                    queryClient.invalidateQueries({ queryKey: INBOX_QUERY_KEY });
                    setShowCloseConfirm(false);
                    onClose();
                  }}
                  className="flex-1 rounded-xl bg-yellow-500 hover:bg-yellow-600 disabled:opacity-50 text-white text-xs font-medium py-2.5 transition-colors"
                >
                  {isPending ? t('pausing') : t('pauseAndClose')}
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Stop modal overlay */}
        {showStop && (
          <StopFocusModal
            isPending={isPending}
            onConfirm={finishTask}
            onSkip={() => finishTask({ cognitiveLoad: 3, happinessScore: 3 })}
          />
        )}
      </div>
    </div>
  );
}