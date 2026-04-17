import { NextIntlClientProvider } from 'next-intl';
import { notFound } from 'next/navigation';
import { routing } from '@/i18n/routing';
import Providers from '../providers';

export default async function LocaleLayout({
  children,
  params,
}: {
  children: React.ReactNode;
  params: Promise<{ locale: string }>;
}) {
  const { locale } = await params;
  if (!(routing.locales as readonly string[]).includes(locale)) {
    notFound();
  }

  // eslint-disable-next-line @typescript-eslint/no-require-imports
  const messages = (await import(`../../messages/${locale}.json`)).default;
  const timeZone = Intl.DateTimeFormat().resolvedOptions().timeZone;

  return (
    <NextIntlClientProvider
      locale={locale}
      messages={messages}
      formats={{}}
      timeZone={timeZone}
      now={new Date()}
    >
      <Providers>{children}</Providers>
    </NextIntlClientProvider>
  );
}