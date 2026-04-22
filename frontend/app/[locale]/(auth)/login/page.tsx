'use client';

import { useState } from 'react';
import { useTranslations } from 'next-intl';
import { useRouter, Link } from '@/i18n/navigation';
import { apiClient } from '@/lib/axios';
import { useAuthStore } from '@/store/authStore';
import { AuthResponse, LoginRequest } from '@/lib/types';
import { AxiosError } from 'axios';
import PasswordInput from '@/components/ui/PasswordInput';
import LocaleSelector from '@/components/ui/LocaleSelector';

export default function LoginPage() {
  const t = useTranslations('auth');
  const router = useRouter();
  const login = useAuthStore((s) => s.login);

  const [form, setForm] = useState<LoginRequest>({ email: '', password: '' });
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
      const { data } = await apiClient.post<AuthResponse>('/auth/login', form);
      login(data);
      router.push('/dashboard');
    } catch (err) {
      const axiosErr = err as AxiosError<{ error?: string; message?: string }>;
      const msg = axiosErr.response?.data?.error ?? axiosErr.response?.data?.message;
      setError(msg ?? t('loginError'));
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
        <h1 className="text-2xl font-bold mb-1">{t('welcomeBack')}</h1>
        <p className="text-sm text-gray-500 dark:text-gray-400 mb-6">
          Inicia sesión en tu cuenta MindFlow
        </p>

        <form onSubmit={handleSubmit} className="space-y-4">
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
              autoComplete="current-password"
              required
              value={form.password}
              onChange={handleChange}
            />
          </div>

          {error && (
            <p className="text-sm text-red-500">{error}</p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-brand-600 hover:bg-brand-700 disabled:opacity-50 text-white font-medium py-2 text-sm transition-colors"
          >
            {loading ? '…' : t('loginButton')}
          </button>
        </form>

        <p className="mt-4 text-center text-sm text-gray-500 dark:text-gray-400">
          {t('noAccount')}{' '}
          <Link href="/register" className="text-brand-600 hover:underline">
            {t('registerLink')}
          </Link>
        </p>
      </div>
    </div>
  );
}