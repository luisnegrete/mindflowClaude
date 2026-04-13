'use client';

import Link from 'next/link';
import DarkModeToggle from './DarkModeToggle';
import { useAuthStore } from '@/store/authStore';
import { useRouter } from 'next/navigation';
import { useGamification } from '@/hooks/useGamification';

export default function Header() {
  const { user, isAuthenticated, _hasHydrated, logout } = useAuthStore();
  const router = useRouter();
  const { data: gamification } = useGamification();

  function handleLogout() {
    logout();
    router.push('/login');
  }

  return (
    <header className="border-b border-gray-200 dark:border-gray-800 bg-white dark:bg-gray-950">
      <div className="max-w-5xl mx-auto px-4 h-14 flex items-center justify-between">
        <Link href={isAuthenticated ? '/dashboard' : '/login'} className="font-bold text-lg tracking-tight">
          MindFlow
        </Link>

        <div className="flex items-center gap-3">
          {_hasHydrated && isAuthenticated && user && (
            <>
              <Link
                href="/analytics"
                className="text-sm text-gray-500 dark:text-gray-400 hover:text-blue-600 dark:hover:text-blue-400 transition-colors"
              >
                Insights
              </Link>
              {gamification && gamification.streakCount > 0 && (
                <span
                  title={`Racha: ${gamification.streakCount} ${gamification.streakCount === 1 ? 'día' : 'días'} consecutivos`}
                  className="flex items-center gap-1 rounded-full bg-orange-50 dark:bg-orange-950/40 border border-orange-200 dark:border-orange-800 px-2 py-0.5 text-xs font-semibold text-orange-600 dark:text-orange-400"
                >
                  🔥 {gamification.streakCount}
                </span>
              )}
              <span className="text-sm text-gray-500 dark:text-gray-400">{user.username}</span>
              <button
                onClick={handleLogout}
                className="text-sm text-red-500 hover:text-red-600 transition-colors"
              >
                Salir
              </button>
            </>
          )}
          <DarkModeToggle />
        </div>
      </div>
    </header>
  );
}