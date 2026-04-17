'use client';

import { useRef, useState } from 'react';
import { useTranslations } from 'next-intl';
import { useQuickCreate } from '@/hooks/useQuickCreate';

export default function QuickInBar() {
  const t = useTranslations('inbox');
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
        placeholder={t('placeholder')}
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        onKeyDown={handleKeyDown}
        className="flex-1 rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-4 py-3 text-sm placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-500 transition-shadow"
      />
      <button
        type="submit"
        disabled={isPending || !title.trim()}
        className="rounded-xl bg-brand-600 hover:bg-brand-700 disabled:opacity-40 text-white px-4 py-3 text-sm font-medium transition-colors"
      >
        {isPending ? '…' : '+'}
      </button>
    </form>
  );
}