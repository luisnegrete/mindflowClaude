/**
 * Utilidades de fecha para el contenedor semanal.
 * La semana empieza el lunes (ISO 8601).
 */

export function getMondayOf(date: Date): Date {
  const d = new Date(date);
  const day = d.getDay(); // 0=Dom, 1=Lun...
  const diff = day === 0 ? -6 : 1 - day;
  d.setDate(d.getDate() + diff);
  d.setHours(0, 0, 0, 0);
  return d;
}

export function toISODate(date: Date): string {
  // Usar fecha local (no UTC) para evitar desfase por zona horaria
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function addDays(date: Date, days: number): Date {
  const d = new Date(date);
  d.setDate(d.getDate() + days);
  return d;
}

export function getWeekDays(monday: Date): Date[] {
  return Array.from({ length: 7 }, (_, i) => addDays(monday, i));
}

export function formatDayLabel(date: Date): string {
  return date.toLocaleDateString('es-MX', { weekday: 'short', day: 'numeric' });
}

export function isToday(date: Date): boolean {
  const today = new Date();
  return (
    date.getDate() === today.getDate() &&
    date.getMonth() === today.getMonth() &&
    date.getFullYear() === today.getFullYear()
  );
}

/** Formatea minutos como "45m", "1h", "1h 30m" */
export function formatMinutes(minutes: number): string {
  if (minutes < 60) return `${parseFloat(minutes.toFixed(2))}m`;
  const h = Math.floor(minutes / 60);
  const m = parseFloat((minutes % 60).toFixed(2));
  return m === 0 ? `${h}h` : `${h}h ${m}m`;
}

/** Formatea minutos en hh:mm (ej. 90 → "01:30", 5 → "00:05") */
export function formatHHMM(minutes: number): string {
  const totalMins = Math.round(minutes);
  const h = Math.floor(totalMins / 60);
  const m = totalMins % 60;
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
}

export function isPast(date: Date): boolean {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const d = new Date(date);
  d.setHours(0, 0, 0, 0);
  return d < today;
}