'use client';

import { useTranslations } from 'next-intl';
import Header from '@/components/ui/Header';
import SummaryCards from '@/components/analytics/SummaryCards';
import WeeklyChart from '@/components/analytics/WeeklyChart';
import CategoryChart from '@/components/analytics/CategoryChart';
import FlowScatter from '@/components/analytics/FlowScatter';
import IncompleteTasksSection from '@/components/analytics/IncompleteTasksSection';
import {
  useAnalyticsSummary,
  useLast4Weeks,
  useFlowIndex,
  useCategoryAnalytics,
  useFocusSessions,
  useIncompleteTasks,
} from '@/hooks/useAnalytics';

function Section({ title, children, stretch }: { title: string; children: React.ReactNode; stretch?: boolean }) {
  return (
    <section className={stretch ? 'h-full flex flex-col' : undefined}>
      <h2 className="text-sm font-semibold uppercase tracking-wide text-gray-500 dark:text-gray-400 mb-3">
        {title}
      </h2>
      <div className={`rounded-2xl border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 p-5${stretch ? ' flex-1 flex flex-col' : ''}`}>
        {children}
      </div>
    </section>
  );
}

function Skeleton({ h = 'h-48' }: { h?: string }) {
  return <div className={`${h} rounded-xl bg-gray-100 dark:bg-gray-800 animate-pulse`} />;
}

export default function AnalyticsPage() {
  const t = useTranslations('analytics');
  const summary = useAnalyticsSummary();
  const { weeks, isLoading: weeksLoading } = useLast4Weeks();
  const flowIndex = useFlowIndex();
  const categories = useCategoryAnalytics();
  const sessions = useFocusSessions();
  const incompleteTasks = useIncompleteTasks();

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-950">
      <Header />

      <main className="max-w-5xl mx-auto px-4 py-6 space-y-6">
        {/* Título */}
        <div>
          <h1 className="text-xl font-bold text-gray-900 dark:text-gray-100">
            {t('title')}
          </h1>
          <p className="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
            {t('subtitle')}
          </p>
        </div>

        {/* KPI Cards */}
        {summary.isLoading ? (
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            {[1, 2, 3, 4].map((i) => <Skeleton key={i} h="h-24" />)}
          </div>
        ) : summary.data ? (
          <SummaryCards data={summary.data} />
        ) : null}

        {/* Gráfico semanal */}
        <Section title={t('intentionVsReality')}>
          {weeksLoading ? <Skeleton h="h-96" /> : <WeeklyChart weeks={weeks} />}
        </Section>

        {/* Categorías + Flow en grid de 2 columnas */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <Section title={t('focusQualitySection')} stretch>
            {flowIndex.isLoading || sessions.isLoading
              ? <Skeleton h="h-64" />
              : flowIndex.data && sessions.data
              ? <FlowScatter sessions={sessions.data} flowIndex={flowIndex.data} />
              : null}
          </Section>

          <Section title={t('categoryDistributionSection')} stretch>
            {categories.isLoading
              ? <Skeleton h="h-64" />
              : <CategoryChart data={categories.data ?? []} />}
          </Section>
        </div>

        {/* Tareas sin completar */}
        <Section title={t('incompleteTasksTitle')}>
          {incompleteTasks.isLoading
            ? <Skeleton h="h-48" />
            : <IncompleteTasksSection tasks={incompleteTasks.data ?? []} />}
        </Section>
      </main>
    </div>
  );
}