'use client';

import { useRef, useState, useEffect } from 'react';
import DarkModeToggle from './DarkModeToggle';
import { useAuthStore } from '@/store/authStore';
import { useRouter, Link, usePathname } from '@/i18n/navigation';
import { useGamification } from '@/hooks/useGamification';
import { useLocale, useTranslations } from 'next-intl';
import { routing } from '@/i18n/routing';

const LOCALE_FLAGS: Record<string, string> = {
  es: '🇪🇸',
  en: '🇬🇧',
  fr: '🇫🇷',
};

const LOCALE_NAMES: Record<string, string> = {
  es: 'Español',
  en: 'English',
  fr: 'Français',
};

function LocaleSelector() {
  const locale = useLocale();
  const router = useRouter();
  const pathname = usePathname();
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (ref.current && !ref.current.contains(e.target as Node)) {
        setOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  function switchLocale(next: string) {
    router.replace(pathname, { locale: next });
  }

  return (
    <div ref={ref} className="relative">
      <button
        onClick={() => setOpen((v) => !v)}
        className="flex items-center gap-1.5 rounded-lg px-2.5 py-1.5 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
        aria-label="Cambiar idioma"
      >
        <span className="text-base leading-none">{LOCALE_FLAGS[locale]}</span>
        <span className="text-xs font-semibold uppercase text-gray-700 dark:text-gray-300">
          {locale}
        </span>
        <svg
          xmlns="http://www.w3.org/2000/svg"
          className={`h-3 w-3 text-gray-400 transition-transform ${open ? 'rotate-180' : ''}`}
          fill="none" viewBox="0 0 24 24" stroke="currentColor"
        >
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
        </svg>
      </button>

      {open && (
        <div className="absolute right-0 top-full mt-1.5 min-w-max rounded-xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 shadow-xl py-1 z-50">
          {routing.locales.map((loc) => (
            <button
              key={loc}
              onClick={() => { switchLocale(loc); setOpen(false); }}
              className={`w-full flex items-center gap-2.5 px-3 py-2 text-sm text-left transition-colors ${
                loc === locale
                  ? 'bg-brand-50 dark:bg-brand-950/40 text-brand-600 dark:text-brand-400 font-medium'
                  : 'text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-800'
              }`}
            >
              <span className="text-base leading-none">{LOCALE_FLAGS[loc]}</span>
              <span className="flex-1">{LOCALE_NAMES[loc]}</span>
              {loc === locale && (
                <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M5 13l4 4L19 7" />
                </svg>
              )}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

export default function Header() {
  const t = useTranslations('header');
  const { user, isAuthenticated, _hasHydrated, logout } = useAuthStore();
  const router = useRouter();
  const { data: gamification } = useGamification();

  function handleLogout() {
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
              🔥 {gamification.streakCount}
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
                🔥 {gamification.streakCount}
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