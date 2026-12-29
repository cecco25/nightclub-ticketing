import type { APIRoute } from 'astro';
import { parseJwt } from '@/utils/auth';
import { apiFetch } from '@/utils/api';

export const POST: APIRoute = async ({ request, cookies }) => {
  const body = await request.json();

  const res = await apiFetch('/api/users/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });

  if (!res.ok) {
    const text = await res.text();
    return new Response(text, { status: res.status });
  }

  const token = await res.text();

  cookies.set('token', token, {
    httpOnly: true,
    path: '/',
    sameSite: 'lax',
    secure: import.meta.env.PROD,
    maxAge: 60 * 60 * 24,
  });

  const payload = parseJwt(token);
  if (!payload || !payload.role) {
    return new Response(JSON.stringify({ error: 'Invalid token format' }), {
      status: 500,
    });
  }

  const role = payload.role;

  cookies.set('userRole', role, {
    httpOnly: false,
    path: '/',
    sameSite: 'lax',
    secure: import.meta.env.PROD,
    maxAge: 60 * 60 * 24,
  });

  return new Response(JSON.stringify({ ok: true, role }), {
    status: 200,
    headers: { 'Content-Type': 'application/json' },
  });
};
