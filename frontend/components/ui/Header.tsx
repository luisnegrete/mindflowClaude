'use client';

import DarkModeToggle from './DarkModeToggle';
import LocaleSelector from './LocaleSelector';
import { useAuthStore } from '@/store/authStore';
import { useRouter, Link } from '@/i18n/navigation';
import { useGamification } from '@/hooks/useGamification';
import { useTranslations } from 'next-intl';
import { useQueryClient } from '@tanstack/react-query';

export default function Header() {
  const t = useTranslations('header');
  const { user, isAuthenticated, _hasHydrated, logout } = useAuthStore();
  const router = useRouter();
  const queryClient = useQueryClient();
  const { data: gamification } = useGamification();

  function handleLogout() {
    queryClient.clear();
    logout();
    router.push('/login');
  }

  return (
    <header className="border-b border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-950 shadow-sm">
      <div className="max-w-6xl mx-auto px-5">

        {/* ── Fila única en md+ ── */}
        <div className="hidden md:flex items-center gap-4 py-2.5">

          {/* Logo + nombre */}
          <Link href={isAuthenticated ? '/dashboard' : '/login'} className="flex items-center gap-2 shrink-0">
            {/* eslint-disable-next-line @next/next/no-img-element */}
            <img src="/logo.png" alt="MindFlow logo" width={30} height={30} className="rounded-md" />
            <span className="font-black text-xl tracking-tight text-gray-900 dark:text-gray-100">MindFlow</span>
          </Link>

          <div className="flex-1" />

          {/* Insights */}
          {_hasHydrated && isAuthenticated && (
            <Link
              href="/analytics"
              data-tour="insights-link"
              className="flex items-center gap-1.5 text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-brand-600 dark:hover:text-brand-400 transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
              </svg>
              {t('insights')}
            </Link>
          )}

          {/* Racha */}
          {_hasHydrated && isAuthenticated && gamification && gamification.streakCount > 0 && (
            <span
              title={`${gamification.streakCount} ${t('streak')}`}
              className="flex items-center gap-1 rounded-full bg-orange-50 dark:bg-orange-950/40 border border-orange-200 dark:border-orange-800 px-2 py-0.5 text-xs font-semibold text-orange-600 dark:text-orange-400"
            >
              <span className="leading-none">🔥</span>
              <span>{gamification.streakCount}</span>
            </span>
          )}

          <LocaleSelector />

          {/* Grupo de usuario */}
          {_hasHydrated && isAuthenticated && user && (
            <div className="flex items-center gap-2 px-3 py-1.5">
              <span className="text-sm font-semibold text-gray-900 dark:text-gray-100">{user.username}</span>
              <span className="w-px h-4 bg-gray-200 dark:bg-gray-700" />
              <button
                onClick={handleLogout}
                className="text-xs font-medium text-gray-400 dark:text-gray-500 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
              >
                {t('logout')}
              </button>
            </div>
          )}

          <DarkModeToggle />
        </div>

        {/* ── Dos filas en mobile ── */}
        <div className="flex md:hidden flex-col">

          {/* Fila 1: logo · insights · racha · idioma */}
          <div className="flex items-center gap-3 py-2">
            <Link href={isAuthenticated ? '/dashboard' : '/login'} className="flex items-center gap-2 shrink-0">
              {/* eslint-disable-next-line @next/next/no-img-element */}
              <img src="/logo.png" alt="MindFlow logo" width={28} height={28} className="rounded-md" />
              <span className="font-black text-lg tracking-tight text-gray-900 dark:text-gray-100">MindFlow</span>
            </Link>

            <div className="flex-1" />

            {_hasHydrated && isAuthenticated && (
              <Link
                href="/analytics"
                className="flex items-center gap-1 text-sm font-medium text-gray-600 dark:text-gray-400 hover:text-brand-600 dark:hover:text-brand-400 transition-colors"
              >
                <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                </svg>
                {t('insights')}
              </Link>
            )}

            {_hasHydrated && isAuthenticated && gamification && gamification.streakCount > 0 && (
              <span
                title={`${gamification.streakCount} ${t('streak')}`}
                className="flex items-center gap-1 rounded-full bg-orange-50 dark:bg-orange-950/40 border border-orange-200 dark:border-orange-800 px-2 py-0.5 text-xs font-semibold text-orange-600 dark:text-orange-400"
              >
                <span className="leading-none">🔥</span>
                <span>{gamification.streakCount}</span>
              </span>
            )}

            <LocaleSelector />
          </div>

          {/* Fila 2: usuario · logout · tema */}
          {_hasHydrated && isAuthenticated && user && (
            <div className="flex items-center justify-end gap-1 py-1.5 border-t border-gray-100 dark:border-gray-800">
              <span className="text-sm font-semibold text-gray-900 dark:text-gray-100">{user.username}</span>
              <span className="w-px h-4 bg-gray-200 dark:bg-gray-700" />
              <button
                onClick={handleLogout}
                className="text-xs font-medium text-gray-400 dark:text-gray-500 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
              >
                {t('logout')}
              </button>
              <DarkModeToggle />
            </div>
          )}
        </div>

      </div>
    </header>
  );
}