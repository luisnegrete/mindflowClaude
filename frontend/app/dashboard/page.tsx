'use client';

import Header from '@/components/ui/Header';
import { useAuthStore } from '@/store/authStore';

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user);
  const hasHydrated = useAuthStore((s) => s._hasHydrated);

  return (
    <div className="min-h-screen flex flex-col">
      <Header />
      <main className="flex-1 max-w-5xl mx-auto w-full px-4 py-10">
        <h1 className="text-2xl font-bold mb-1">
          {hasHydrated ? `Hola, ${user?.username} 👋` : 'Cargando…'}
        </h1>
        <p className="text-gray-500 dark:text-gray-400 mb-8">
          {hasHydrated && `Nivel ${user?.level} · ${user?.experiencePoints} XP`}
        </p>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div className="rounded-xl border border-gray-200 dark:border-gray-800 p-5">
            <p className="text-xs text-gray-400 uppercase tracking-wide mb-1">Quick-In</p>
            <p className="text-sm text-gray-500">Próximamente — S10</p>
          </div>
          <div className="rounded-xl border border-gray-200 dark:border-gray-800 p-5">
            <p className="text-xs text-gray-400 uppercase tracking-wide mb-1">Semana</p>
            <p className="text-sm text-gray-500">Próximamente — S11</p>
          </div>
          <div className="rounded-xl border border-gray-200 dark:border-gray-800 p-5">
            <p className="text-xs text-gray-400 uppercase tracking-wide mb-1">Modo Enfoque</p>
            <p className="text-sm text-gray-500">Próximamente — S12</p>
          </div>
        </div>
      </main>
    </div>
  );
}