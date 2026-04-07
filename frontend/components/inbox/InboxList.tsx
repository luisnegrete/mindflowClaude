'use client';

import { useInbox } from '@/hooks/useInbox';
import InboxCard from './InboxCard';

export default function InboxList() {
  const { data: tasks, isLoading, isError } = useInbox();

  if (isLoading) {
    return (
      <div className="space-y-2">
        {[...Array(3)].map((_, i) => (
          <div key={i} className="h-12 rounded-xl bg-gray-100 dark:bg-gray-800 animate-pulse" />
        ))}
      </div>
    );
  }

  if (isError) {
    return (
      <p className="text-sm text-red-500">Error al cargar el Inbox. Intenta de nuevo.</p>
    );
  }

  if (!tasks || tasks.length === 0) {
    return (
      <p className="text-sm text-gray-400 dark:text-gray-500 py-4 text-center">
        Tu Inbox está vacío — captura tu primera idea arriba
      </p>
    );
  }

  return (
    <div className="space-y-2">
      {tasks.map((task) => (
        <InboxCard key={task.taskId} task={task} />
      ))}
    </div>
  );
}