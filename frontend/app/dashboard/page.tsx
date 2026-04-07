'use client';

import Header from '@/components/ui/Header';
import QuickInBar from '@/components/inbox/QuickInBar';
import InboxList from '@/components/inbox/InboxList';
import { useAuthStore } from '@/store/authStore';

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user);
  const hasHydrated = useAuthStore((s) => s._hasHydrated);

  return (
    <div className="min-h-screen flex flex-col">
      <Header />
      <main className="flex-1 max-w-2xl mx-auto w-full px-4 py-10">

        {/* Saludo */}
        <h1 className="text-2xl font-bold mb-1">
          {hasHydrated ? `Hola, ${user?.username} 👋` : 'Cargando…'}
        </h1>
        <p className="text-gray-500 dark:text-gray-400 mb-8">
          {hasHydrated && `Nivel ${user?.level} · ${user?.experiencePoints} XP`}
        </p>

        {/* Quick-In */}
        <section>
          <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
            Captura rápida
          </h2>
          <QuickInBar />
        </section>

        {/* Inbox */}
        <section>
          <h2 className="text-xs font-semibold uppercase tracking-widest text-gray-400 mb-3">
            Inbox
          </h2>
          <InboxList />
        </section>

      </main>
    </div>
  );
}