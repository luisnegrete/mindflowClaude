import createMiddleware from 'next-intl/middleware';
import { NextRequest, NextResponse } from 'next/server';
import { routing } from './i18n/routing';

const intlMiddleware = createMiddleware(routing);

const PUBLIC_SEGMENTS = ['login', 'register'];

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;
  const token = request.cookies.get('mindflow_access')?.value;

  // Determinar si la ruta (con o sin locale) es pública
  // Ejemplos: /login, /es/login, /en/register
  const segments = pathname.split('/').filter(Boolean);
  const locales = routing.locales as readonly string[];
  const pathWithoutLocale = locales.includes(segments[0])
    ? '/' + segments.slice(1).join('/')
    : pathname;

  const isPublic = PUBLIC_SEGMENTS.some((p) => pathWithoutLocale.startsWith('/' + p));

  // Usuario autenticado en ruta pública → dashboard
  if (isPublic && token) {
    const locale = locales.includes(segments[0]) ? segments[0] : routing.defaultLocale;
    return NextResponse.redirect(new URL(`/${locale}/dashboard`, request.url));
  }

  // Usuario no autenticado en ruta protegida → login
  if (!isPublic && !token) {
    const locale = locales.includes(segments[0]) ? segments[0] : routing.defaultLocale;
    return NextResponse.redirect(new URL(`/${locale}/login`, request.url));
  }

  // Delegar enrutamiento de locale a next-intl
  return intlMiddleware(request);
}

export const config = {
  matcher: ['/((?!_next/static|_next/image|.*\\..*|api|ws).*)'],
};
