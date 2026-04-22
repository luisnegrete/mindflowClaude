'use client';

import { useState, useEffect } from 'react';

interface Props {
  value: number | null;
  onChange: (minutes: number | null) => void;
  max?: number;
  hasError?: boolean;
  disabled?: boolean;
  autoFocus?: boolean;
  onEnter?: () => void;
}

function minutesToHm(total: number): { h: number; m: number } {
  return { h: Math.floor(total / 60), m: total % 60 };
}

const STORAGE_KEY = 'mindflow-time-mode';

export default function TimeEstimateInput({
  value,
  onChange,
  max = 480,
  hasError = false,
  disabled,
  autoFocus,
  onEnter,
}: Props) {
  const [mode, setMode] = useState<'min' | 'hm'>('min');

  // Restore preferred mode from localStorage after hydration
  useEffect(() => {
    const stored = localStorage.getItem(STORAGE_KEY);
    if (stored === 'hm') setMode('hm');
  }, []);

  // Internal string states — kept in sync on value/mode change
  const [minStr, setMinStr] = useState<string>(
    value != null && value > 0 ? String(value) : '',
  );
  const [hStr, setHStr] = useState<string>(() => {
    if (value != null && value > 0) {
      const h = Math.floor(value / 60);
      return h > 0 ? String(h) : '';
    }
    return '';
  });
  const [mStr, setMStr] = useState<string>(() => {
    if (value != null && value > 0) {
      const m = value % 60;
      return m > 0 ? String(m) : '';
    }
    return '';
  });

  function switchMode(next: 'min' | 'hm') {
    if (next === 'hm') {
      const total = parseInt(minStr, 10);
      if (!isNaN(total) && total > 0) {
        const { h, m } = minutesToHm(total);
        setHStr(h > 0 ? String(h) : '');
        setMStr(m > 0 ? String(m) : '');
      } else {
        setHStr(''); setMStr('');
      }
    } else {
      const h = parseInt(hStr, 10) || 0;
      const m = parseInt(mStr, 10) || 0;
      const total = h * 60 + m;
      setMinStr(total > 0 ? String(total) : '');
    }
    setMode(next);
    localStorage.setItem(STORAGE_KEY, next);
  }

  function handleMinChange(raw: string) {
    setMinStr(raw);
    const n = parseInt(raw, 10);
    onChange(raw === '' || isNaN(n) || n <= 0 ? null : n);
  }

  function handleHChange(raw: string) {
    setHStr(raw);
    const h = parseInt(raw, 10) || 0;
    const m = parseInt(mStr, 10) || 0;
    const total = h * 60 + m;
    onChange(total > 0 ? total : null);
  }

  function handleMChange(raw: string) {
    setMStr(raw);
    const h = parseInt(hStr, 10) || 0;
    const m = parseInt(raw, 10) || 0;
    const total = h * 60 + m;
    onChange(total > 0 ? total : null);
  }

  const borderCls = hasError
    ? 'border-red-400 dark:border-red-500'
    : 'border-gray-300 dark:border-gray-700';
  const inputCls = `rounded-lg border ${borderCls} px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500 bg-white dark:bg-gray-900 disabled:opacity-50`;
  const blockKeys = (e: React.KeyboardEvent) => {
    if (['e', 'E', '+', '-', '.'].includes(e.key)) e.preventDefault();
  };
  const maxH = Math.floor(max / 60);

  return (
    <div className="space-y-1.5">
      {/* Mode toggle pill */}
      <div className="flex justify-end">
        <div className="inline-flex rounded-md border border-gray-200 dark:border-gray-700 overflow-hidden text-xs font-medium">
          {(['min', 'hm'] as const).map((m) => (
            <button
              key={m}
              type="button"
              disabled={disabled}
              onClick={() => switchMode(m)}
              className={`px-2.5 py-0.5 transition-colors ${
                mode === m
                  ? 'bg-brand-600 text-white'
                  : 'bg-white dark:bg-gray-900 text-gray-500 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-800'
              }`}
            >
              {m}
            </button>
          ))}
        </div>
      </div>

      {/* Input(s) */}
      {mode === 'min' ? (
        <input
          type="number"
          min={0}
          max={max}
          value={minStr}
          disabled={disabled}
          autoFocus={autoFocus}
          onKeyDown={(e) => { blockKeys(e); if (e.key === 'Enter') onEnter?.(); }}
          onChange={(e) => handleMinChange(e.target.value)}
          placeholder="0"
          className={`w-full ${inputCls}`}
        />
      ) : (
        <div className="flex items-center gap-2">
          <div className="flex items-center gap-1.5 flex-1">
            <input
              type="number"
              min={0}
              max={maxH}
              value={hStr}
              disabled={disabled}
              autoFocus={autoFocus}
              onKeyDown={blockKeys}
              onChange={(e) => handleHChange(e.target.value)}
              placeholder="0"
              className={`w-full ${inputCls}`}
            />
            <span className="text-xs text-gray-500 dark:text-gray-400 shrink-0">h</span>
          </div>
          <div className="flex items-center gap-1.5 flex-1">
            <input
              type="number"
              min={0}
              max={59}
              value={mStr}
              disabled={disabled}
              onKeyDown={(e) => { blockKeys(e); if (e.key === 'Enter') onEnter?.(); }}
              onChange={(e) => handleMChange(e.target.value)}
              placeholder="0"
              className={`w-full ${inputCls}`}
            />
            <span className="text-xs text-gray-500 dark:text-gray-400 shrink-0">min</span>
          </div>
        </div>
      )}
    </div>
  );
}
