'use client';

import { useRef, useState } from 'react';
import { useQuickCreate } from '@/hooks/useQuickCreate';

export default function QuickInBar() {
  const [title, setTitle] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);
  const { mutate, isPending } = useQuickCreate();

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) return;

    mutate(
      { title: trimmed },
      {
        onSuccess: () => {
          setTitle('');
          inputRef.current?.focus();
        },
      },
    );
  }

  function handleKeyDown(e: React.KeyboardEvent<HTMLInputElement>) {
    if (e.key === 'Enter') handleSubmit(e as unknown as React.FormEvent);
  }

  return (
    <form onSubmit={handleSubmit} className="flex items-center gap-2 mb-6">
      <input
        ref={inputRef}
        autoFocus
        type="text"
        placeholder="Captura una idea… (Enter para guardar)"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        onKeyDown={handleKeyDown}
        disabled={isPending}
        className="flex-1 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-4 py-3 text-sm placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:opacity-60 transition-shadow"
      />
      <button
        type="submit"
        disabled={isPending || !title.trim()}
        className="rounded-xl bg-blue-600 hover:bg-blue-700 disabled:opacity-40 text-white px-4 py-3 text-sm font-medium transition-colors"
      >
        {isPending ? '…' : '+'}
      </button>
    </form>
  );
}