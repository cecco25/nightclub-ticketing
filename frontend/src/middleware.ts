import { defineMiddleware } from 'astro:middleware';
import { isTokenExpired } from './utils/auth';

export const onRequest = defineMiddleware(({ request, cookies, redirect }, next) => {
  const { pathname, search } = new URL(request.url);
  const raw = cookies.get('token')?.value;
  const valid = raw && !isTokenExpired(raw);
  const role = cookies.get('userRole')?.value ?? null;

  if (raw && !valid) {
    cookies.delete('token', { path: '/' });
    cookies.delete('userRole', { path: '/' });
  }

  if (pathname.startsWith('/admin')) {
    if (!valid) return redirect('/login');
    if (role && role !== 'ADMIN') return redirect('/');
  }

  if (pathname.startsWith('/dashboard') || pathname.startsWith('/checkout')) {
    if (!valid) return redirect(`/login?redirect=${encodeURIComponent(pathname + search)}`);
  }

  if (pathname === '/login' || pathname === '/register') {
    if (valid) return redirect(role === 'ADMIN' ? '/admin' : '/');
  }

  return next();
});
