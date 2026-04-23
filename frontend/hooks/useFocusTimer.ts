import { useState, useRef, useCallback, useEffect } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Client as StompClient } from '@stomp/stompjs';
import { apiClient, getAccessToken } from '@/lib/axios';
import { FocusSessionResponse, NudgeMessage, StopFocusRequest, TaskResponse } from '@/lib/types';
import { GAMIFICATION_QUERY_KEY } from './useGamification';

interface FocusState {
  task: TaskResponse | null;
  session: FocusSessionResponse | null;
  localElapsed: number;
  isPending: boolean;
  nudge: NudgeMessage | null;
  error: string | null;
}

export function useFocusTimer() {
  const queryClient = useQueryClient();
  const [state, setState] = useState<FocusState>({
    task: null,
    session: null,
    localElapsed: 0,
    isPending: false,
    nudge: null,
    error: null,
  });

  const stompRef = useRef<StompClient | null>(null);
  const workerRef = useRef<Worker | null>(null);
  const heartbeatRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const pollRef = useRef<ReturnType<typeof setInterval> | null>(null);
  // Evita llamadas concurrentes a start() (React StrictMode ejecuta effects dos veces)
  const startLockRef = useRef(false);
  // Última interacción del usuario (mouse, teclado, click)
  const lastInteractionRef = useRef<number>(Date.now());

  // Registrar actividad del usuario mientras hay una sesión activa
  useEffect(() => {
    function markActivity() {
      lastInteractionRef.current = Date.now();
    }
    window.addEventListener('keydown',   markActivity, { passive: true });
    window.addEventListener('click',     markActivity, { passive: true });
    window.addEventListener('touchstart',markActivity, { passive: true });
    return () => {
      window.removeEventListener('keydown',    markActivity);
      window.removeEventListener('click',      markActivity);
      window.removeEventListener('touchstart', markActivity);
    };
  }, []);

  function clearPoll() {
    if (pollRef.current !== null) {
      clearInterval(pollRef.current);
      pollRef.current = null;
    }
  }

  useEffect(() => {
    return () => {
      clearTick();
      clearHeartbeat();
      clearPoll();
      stompRef.current?.deactivate();
    };
  }, []);

  // Polling de respaldo: cuando el browser pierde el foco, sondea el estado de la
  // sesión cada 30 s para detectar auto-pauses aunque el mensaje STOMP se haya perdido
  useEffect(() => {
    function startPoll() {
      if (pollRef.current) return;
      pollRef.current = setInterval(async () => {
        try {
          const { data } = await apiClient.get<FocusSessionResponse>('/focus/session');
          setState((s) => {
            if (!s.session || s.session.status !== 'ACTIVE') return s;

            if (data.status === 'PAUSED') {
              clearTick();
              showSystemNotification(
                'MindFlow — Sesión pausada',
                'Tu sesión fue pausada automáticamente por inactividad.',
              );
              const autoPauseNudge: NudgeMessage = {
                type: 'AUTO_PAUSE',
                message: 'Tu sesión fue pausada automáticamente por inactividad.',
                elapsedSeconds: data.elapsedSeconds,
              };
              return {
                ...s,
                session: { ...s.session, status: 'PAUSED' as const, elapsedSeconds: data.elapsedSeconds },
                localElapsed: data.elapsedSeconds,
                nudge: autoPauseNudge,
              };
            }

            // Sesión sigue ACTIVE pero el backend ya envió el nudge de inactividad
            // (STOMP puede no haber entregado el mensaje si el tab estaba en background)
            if (data.nudgeSentAt && !s.nudge) {
              showSystemNotification('MindFlow — ¿Sigues ahí?', '¿Sigues ahí? Llevas 10 minutos sin actividad.');
              const inactivityNudge: NudgeMessage = {
                type: 'NUDGE',
                message: '¿Sigues ahí? Llevas 10 minutos sin actividad.',
                elapsedSeconds: data.elapsedSeconds,
              };
              return { ...s, nudge: inactivityNudge };
            }

            return s;
          });
        } catch {
          // Sesión ya no existe — ignorar
        }
      }, 30_000);
    }

    function stopPoll() { clearPoll(); }

    window.addEventListener('blur',  startPoll);
    window.addEventListener('focus', stopPoll);
    return () => {
      window.removeEventListener('blur',  startPoll);
      window.removeEventListener('focus', stopPoll);
      stopPoll();
    };
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  function clearTick() {
    if (workerRef.current) {
      workerRef.current.terminate();
      workerRef.current = null;
    }
  }

  function clearHeartbeat() {
    if (heartbeatRef.current !== null) {
      clearInterval(heartbeatRef.current);
      heartbeatRef.current = null;
    }
  }

  function startTick(fromSeconds: number) {
    clearTick();
    // Web Worker: no se ve afectado por el throttling de setInterval en tabs en background
    const workerBody = `
      self.onmessage = function(e) {
        var elapsed = e.data;
        setInterval(function() {
          elapsed += 1;
          self.postMessage(elapsed);
        }, 1000);
      };
    `;
    const blob = new Blob([workerBody], { type: 'text/javascript' });
    const url = URL.createObjectURL(blob);
    const worker = new Worker(url);
    URL.revokeObjectURL(url);
    worker.onmessage = (e: MessageEvent<number>) => {
      setState((s) => ({ ...s, localElapsed: e.data }));
    };
    worker.postMessage(fromSeconds);
    workerRef.current = worker;
  }

  async function connectStomp() {
    if (stompRef.current?.active) return;

    const SockJS = (await import('sockjs-client')).default;
    const token = getAccessToken();

    const client = new StompClient({
      webSocketFactory: () => new SockJS('/ws') as WebSocket,
      connectHeaders: { Authorization: `Bearer ${token ?? ''}` },
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe('/user/queue/focus', (msg) => {
          const nudge: NudgeMessage = JSON.parse(msg.body);
          if (nudge.type === 'AUTO_PAUSE') {
            showSystemNotification(
              'MindFlow — Sesión pausada',
              'Tu sesión fue pausada automáticamente por inactividad.',
            );
          } else {
            showSystemNotification(
              'MindFlow — ¿Sigues ahí?',
              nudge.message,
            );
          }
          setState((s) => ({
            ...s,
            nudge,
            ...(nudge.type === 'AUTO_PAUSE'
              ? {
                  session: s.session
                    ? { ...s.session, status: 'PAUSED' as const, elapsedSeconds: nudge.elapsedSeconds }
                    : s.session,
                  localElapsed: nudge.elapsedSeconds,
                }
              : {}),
          }));
          if (nudge.type === 'AUTO_PAUSE') clearTick();
        });

        heartbeatRef.current = setInterval(async () => {
          const idleMs = Date.now() - lastInteractionRef.current;
          const windowActive = document.hasFocus();
          try {
            if (client.active && windowActive && idleMs < 60_000) {
              // Usuario activo — enviar heartbeat
              client.publish({ destination: '/app/focus/heartbeat', body: '' });
            } else {
              // Usuario idle o tab en background — el STOMP puede no haber entregado
              // el AUTO_PAUSE. Sondear el backend para sincronizar estado.
              const res = await apiClient.get<FocusSessionResponse | null>('/focus/session', {
                validateStatus: (s) => s === 200 || s === 204,
              });
              if (res.status !== 200 || !res.data) return;
              const remote = res.data;
              if (remote.status === 'PAUSED') {
                setState((s) => {
                  if (!s.session || s.session.status !== 'ACTIVE') return s;
                  return {
                    ...s,
                    session: { ...s.session, status: 'PAUSED' as const, elapsedSeconds: remote.elapsedSeconds },
                    localElapsed: remote.elapsedSeconds,
                    nudge: s.nudge ?? {
                      type: 'AUTO_PAUSE',
                      message: 'Tu sesión fue pausada automáticamente por inactividad.',
                      elapsedSeconds: remote.elapsedSeconds,
                    },
                  };
                });
                clearTick();
              }
            }
          } catch {
            // Conexión cerrada — el cliente se reconectará automáticamente
          }
        }, 30000);
      },
    });

    client.activate();
    stompRef.current = client;
  }

  function disconnectStomp() {
    clearHeartbeat();
    stompRef.current?.deactivate();
    stompRef.current = null;
  }

  /** Solicita permiso de notificaciones del sistema (silencioso si ya fue respondido) */
  function requestNotificationPermission() {
    if (typeof Notification !== 'undefined' && Notification.permission === 'default') {
      Notification.requestPermission();
    }
  }

  /** Muestra una notificación del sistema si el permiso está concedido */
  function showSystemNotification(title: string, body: string) {
    if (typeof Notification === 'undefined') {
      console.warn('[MindFlow] Notifications API not available');
      return;
    }
    console.log(`[MindFlow] Notification permission: ${Notification.permission}`);
    if (Notification.permission === 'granted') {
      try {
        new Notification(title, { body, icon: '/favicon.ico' });
      } catch (err) {
        console.error('[MindFlow] Failed to show notification:', err);
      }
    } else if (Notification.permission === 'default') {
      // Permiso nunca solicitado o descartado — volver a intentar
      Notification.requestPermission().then((result) => {
        console.log(`[MindFlow] Permission result after re-request: ${result}`);
        if (result === 'granted') {
          new Notification(title, { body, icon: '/favicon.ico' });
        }
      });
    } else {
      console.warn('[MindFlow] Notification permission denied by user');
    }
  }

  /** Adopts a session response into local state and starts ticking if ACTIVE */
  function adoptSession(task: TaskResponse, data: FocusSessionResponse) {
    setState((s) => ({
      ...s,
      task,
      session: data,
      localElapsed: data.elapsedSeconds,
      isPending: false,
      error: null,
      nudge: null,
    }));
    if (data.status === 'ACTIVE') startTick(data.elapsedSeconds);
    connectStomp();
  }

  const abandon = useCallback(async () => {
    try {
      await apiClient.post('/focus/abandon');
    } catch {
      // Best-effort — ignore if there's no session
    } finally {
      clearTick();
      disconnectStomp();
      setState({ task: null, session: null, localElapsed: 0, isPending: false, nudge: null, error: null });
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const start = useCallback(async (task: TaskResponse) => {
    if (startLockRef.current) return;
    startLockRef.current = true;
    // Solicitar permiso aquí — Chrome solo lo permite desde un gesto de usuario (click)
    if (typeof Notification !== 'undefined' && Notification.permission === 'default') {
      await Notification.requestPermission();
    }
    setState((s) => ({ ...s, isPending: true, error: null }));
    try {
      // Check for an existing session first to avoid a 409 from /focus/start.
      // El backend devuelve 200+body si hay sesión, 204 (sin body) si no hay.
      let existing: FocusSessionResponse | null = null;
      const sessionCheck = await apiClient.get<FocusSessionResponse | null>('/focus/session', {
        validateStatus: (s) => s === 200 || s === 204,
      });
      if (sessionCheck.status === 200 && sessionCheck.data) {
        existing = sessionCheck.data;
      }

      if (existing) {
        if (existing.taskId === task.taskId) {
          // Same task already in session — just adopt it
          adoptSession(task, existing);
          return;
        }
        // Different task — abandon it before starting the new one
        try { await apiClient.post('/focus/abandon'); } catch { /* ignore if already gone */ }
      }

      // Start fresh
      const { data } = await apiClient.post<FocusSessionResponse>('/focus/start', {
        taskId: task.taskId,
      });
      adoptSession(task, data);
    } catch {
      setState((s) => ({
        ...s,
        isPending: false,
        error: 'No se pudo iniciar la sesión. Intenta de nuevo.',
      }));
    } finally {
      startLockRef.current = false;
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const pause = useCallback(async () => {
    setState((s) => ({ ...s, isPending: true }));
    try {
      const { data } = await apiClient.post<FocusSessionResponse>('/focus/pause');
      clearTick();
      setState((s) => ({
        ...s,
        session: data,
        localElapsed: data.elapsedSeconds,
        isPending: false,
      }));
    } catch {
      // El backend puede haber auto-pausado antes de que el usuario hiciese click.
      // Re-sincronizar desde el backend en lugar de fallar silenciosamente.
      try {
        const res = await apiClient.get<FocusSessionResponse | null>('/focus/session', {
          validateStatus: (s) => s === 200 || s === 204,
        });
        if (res.status === 200 && res.data?.status === 'PAUSED') {
          const remote = res.data;
          clearTick();
          setState((s) => ({
            ...s,
            session: s.session ? { ...s.session, status: 'PAUSED' as const, elapsedSeconds: remote.elapsedSeconds } : null,
            localElapsed: remote.elapsedSeconds,
            isPending: false,
          }));
          return;
        }
      } catch { /* ignorar — el estado previo se mantiene */ }
      setState((s) => ({ ...s, isPending: false }));
    }
  }, []);

  const resume = useCallback(async () => {
    setState((s) => ({ ...s, isPending: true, nudge: null }));
    try {
      const { data } = await apiClient.post<FocusSessionResponse>('/focus/resume');
      setState((s) => ({
        ...s,
        session: data,
        localElapsed: data.elapsedSeconds,
        isPending: false,
      }));
      startTick(data.elapsedSeconds);
    } catch {
      setState((s) => ({ ...s, isPending: false }));
    }
  }, []);

  const stop = useCallback(async (req: StopFocusRequest) => {
    setState((s) => ({ ...s, isPending: true }));
    try {
      await apiClient.post<FocusSessionResponse>('/focus/stop', req);
      clearTick();
      disconnectStomp();
      setState({ task: null, session: null, localElapsed: 0, isPending: false, nudge: null, error: null });
      // El backend procesa gamificación en AFTER_COMMIT (transacción separada).
      // Esperamos 800ms para que la segunda transacción termine antes de refrescar.
      setTimeout(() => {
        queryClient.invalidateQueries({ queryKey: GAMIFICATION_QUERY_KEY });
      }, 800);
    } catch {
      setState((s) => ({ ...s, isPending: false }));
    }
  }, [queryClient]); // eslint-disable-line react-hooks/exhaustive-deps

  const dismissNudge = useCallback(() => {
    setState((s) => ({ ...s, nudge: null }));
    lastInteractionRef.current = Date.now();
    // Heartbeat REST inmediato — más confiable que STOMP cuando el socket puede estar reconectando
    apiClient.post('/focus/heartbeat').catch(() => {});
  }, []);

  return {
    task: state.task,
    session: state.session,
    localElapsed: state.localElapsed,
    isPending: state.isPending,
    nudge: state.nudge,
    error: state.error,
    isActive: state.session !== null,
    start,
    pause,
    resume,
    stop,
    abandon,
    dismissNudge,
  };
}