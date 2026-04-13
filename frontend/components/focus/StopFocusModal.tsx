'use client';

import { useState } from 'react';
import { StopFocusRequest } from '@/lib/types';

interface Props {
  isPending: boolean;
  onConfirm: (req: StopFocusRequest) => void;
  onSkip: () => void;
}

const COGNITIVE_LABELS = ['Muy fácil', 'Fácil', 'Normal', 'Difícil', 'Agotador'];
const COGNITIVE_COLORS = [
  { active: 'bg-green-500 border-green-500', idle: 'border-green-200 text-green-600 dark:border-green-800 dark:text-green-400' },
  { active: 'bg-lime-500 border-lime-500',   idle: 'border-lime-200 text-lime-600 dark:border-lime-800 dark:text-lime-400' },
  { active: 'bg-yellow-500 border-yellow-500', idle: 'border-yellow-200 text-yellow-600 dark:border-yellow-800 dark:text-yellow-400' },
  { active: 'bg-orange-500 border-orange-500', idle: 'border-orange-200 text-orange-600 dark:border-orange-800 dark:text-orange-400' },
  { active: 'bg-red-500 border-red-500',     idle: 'border-red-200 text-red-600 dark:border-red-800 dark:text-red-400' },
];

const HAPPINESS_EMOJIS = ['😞', '😕', '😐', '🙂', '😄'];
const HAPPINESS_LABELS = ['Muy mal', 'Mal', 'Regular', 'Bien', '¡Excelente!'];

export default function StopFocusModal({ isPending, onConfirm, onSkip }: Props) {
  const [cognitiveLoad, setCognitiveLoad] = useState<number | null>(null);
  const [happinessScore, setHappinessScore] = useState<number | null>(null);
  const [note, setNote] = useState('');

  function handleConfirm() {
    if (!cognitiveLoad || !happinessScore) return;
    onConfirm({
      cognitiveLoad,
      happinessScore,
      interruptionNote: note.trim() || null,
    });
  }

  const canConfirm = cognitiveLoad !== null && happinessScore !== null && !isPending;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-5 bg-black/50 dark:bg-black/70">
      <div className="w-full max-w-sm rounded-2xl bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 shadow-2xl px-5 py-5 flex flex-col gap-4">

        {/* Título */}
        <div>
          <h3 className="text-sm font-semibold text-gray-900 dark:text-gray-100">
            Antes de cerrar…
          </h3>
          <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">
            Tu respuesta ayuda a MindFlow a sugerirte mejores tareas.
          </p>
        </div>

        {/* Carga cognitiva */}
        <div>
          <p className="text-xs font-medium text-gray-700 dark:text-gray-300 mb-2">
            ¿Qué tan difícil fue la tarea?
          </p>
          <div className="flex gap-1.5">
            {[1, 2, 3, 4, 5].map((n) => {
              const colors = COGNITIVE_COLORS[n - 1];
              const isSelected = cognitiveLoad === n;
              return (
                <button
                  key={n}
                  type="button"
                  onClick={() => setCognitiveLoad(n)}
                  className={`flex-1 rounded-lg border py-2 text-xs font-semibold transition-all ${
                    isSelected
                      ? `${colors.active} text-white`
                      : `bg-white dark:bg-gray-800 ${colors.idle} hover:opacity-80`
                  }`}
                >
                  {n}
                </button>
              );
            })}
          </div>
          <div className="flex justify-between mt-1 px-0.5">
            <span className="text-xs text-gray-400 dark:text-gray-500">Fácil</span>
            <span className="text-xs text-gray-400 dark:text-gray-500">Difícil</span>
          </div>
          <p className="mt-0.5 text-xs text-center text-gray-400 dark:text-gray-500 h-4">
            {cognitiveLoad !== null ? COGNITIVE_LABELS[cognitiveLoad - 1] : ''}
          </p>
        </div>

        {/* Estado de ánimo con emojis */}
        <div>
          <p className="text-xs font-medium text-gray-700 dark:text-gray-300 mb-2">
            ¿Cómo te sentiste con la tarea?
          </p>
          <div className="flex gap-1.5">
            {HAPPINESS_EMOJIS.map((emoji, i) => {
              const n = i + 1;
              const isSelected = happinessScore === n;
              return (
                <button
                  key={n}
                  type="button"
                  onClick={() => setHappinessScore(n)}
                  className={`flex-1 rounded-lg border py-2 text-lg transition-all ${
                    isSelected
                      ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/40 scale-110'
                      : 'border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 opacity-50 hover:opacity-80'
                  }`}
                >
                  {emoji}
                </button>
              );
            })}
          </div>
          <p className="mt-1 text-xs text-center text-gray-400 dark:text-gray-500 h-4">
            {happinessScore !== null ? HAPPINESS_LABELS[happinessScore - 1] : ''}
          </p>
        </div>

        {/* Nota opcional */}
        <div>
          <label className="block text-xs font-medium text-gray-700 dark:text-gray-300 mb-1">
            Nota <span className="font-normal text-gray-400">(opcional)</span>
          </label>
          <textarea
            value={note}
            onChange={(e) => setNote(e.target.value)}
            placeholder="¿Algo que interrumpió tu flujo?"
            rows={2}
            className="w-full rounded-lg border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-800 px-3 py-2 text-xs resize-none focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        {/* Acciones */}
        <div className="flex gap-2">
          <button
            type="button"
            onClick={onSkip}
            disabled={isPending}
            className="flex-1 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-xs font-medium text-gray-500 dark:text-gray-400 py-2.5 hover:bg-gray-50 dark:hover:bg-gray-700 disabled:opacity-50 transition-colors"
          >
            Saltar encuesta
          </button>
          <button
            type="button"
            onClick={handleConfirm}
            disabled={!canConfirm}
            className="flex-1 rounded-lg bg-blue-600 hover:bg-blue-700 disabled:opacity-40 text-white text-xs font-medium py-2.5 transition-colors"
          >
            {isPending ? 'Guardando…' : 'Finalizar sesión'}
          </button>
        </div>
      </div>
    </div>
  );
}