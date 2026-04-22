'use client';

import { useState } from 'react';
import { useTranslations } from 'next-intl';
import { useRouter, Link } from '@/i18n/navigation';
import { apiClient } from '@/lib/axios';
import { useAuthStore } from '@/store/authStore';
import { AuthResponse, RegisterRequest } from '@/lib/types';
import { AxiosError } from 'axios';
import PasswordInput from '@/components/ui/PasswordInput';
import LocaleSelector from '@/components/ui/LocaleSelector';

export default function RegisterPage() {
  const t = useTranslations('auth');
  const router = useRouter();
  const login = useAuthStore((s) => s.login);

  const [form, setForm] = useState<RegisterRequest>({ username: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await apiClient.post<AuthResponse>('/auth/register', form);
      login(data);
      router.push('/dashboard');
    } catch (err) {
      const axiosErr = err as AxiosError<{ error?: string; message?: string }>;
      setError(axiosErr.response?.data?.error ?? axiosErr.response?.data?.message ?? t('registerError'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center px-4">
      <div className="absolute top-4 right-4">
        <LocaleSelector />
      </div>
      <div className="w-full max-w-sm">
        <h1 className="text-2xl font-bold mb-1">{t('createAccount')}</h1>
        <p className="text-sm text-gray-500 dark:text-gray-400 mb-6">
          Empieza a usar MindFlow hoy
        </p>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-1" htmlFor="username">
              {t('name')}
            </label>
            <input
              id="username"
              name="username"
              type="text"
              autoComplete="username"
              required
              value={form.username}
              onChange={(e) => { e.currentTarget.setCustomValidity(''); handleChange(e); }}
              onInvalid={(e) => {
                e.currentTarget.setCustomValidity(t('fieldRequired'));
              }}
              className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500"
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-1" htmlFor="email">
              {t('email')}
            </label>
            <input
              id="email"
              name="email"
              type="email"
              autoComplete="email"
              required
              value={form.email}
              onChange={(e) => { e.currentTarget.setCustomValidity(''); handleChange(e); }}
              onInvalid={(e) => {
                const input = e.currentTarget;
                if (input.validity.valueMissing) input.setCustomValidity(t('fieldRequired'));
                else if (input.validity.typeMismatch) input.setCustomValidity(t('emailInvalid'));
              }}
              className="w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500"
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-1" htmlFor="password">
              {t('password')}
            </label>
            <PasswordInput
              id="password"
              name="password"
              autoComplete="new-password"
              required
              minLength={8}
              value={form.password}
              onChange={handleChange}
            />
            <p className="mt-1 text-xs text-gray-400">Mínimo 8 caracteres</p>
          </div>

          {error && (
            <p className="text-sm text-red-500">{error}</p>
          )}

          <button
            type="submit"
            disabled={loading || !form.username || !form.email || !form.password}
            className="w-full rounded-lg bg-brand-600 hover:bg-brand-700 disabled:opacity-50 disabled:cursor-not-allowed text-white font-medium py-2 text-sm transition-colors"
          >
            {loading ? '…' : t('registerButton')}
          </button>
        </form>

        <p className="mt-4 text-center text-sm text-gray-500 dark:text-gray-400">
          {t('hasAccount')}{' '}
          <Link href="/login" className="text-brand-600 hover:underline">
            {t('loginLink')}
          </Link>
        </p>
      </div>
    </div>
  );
}