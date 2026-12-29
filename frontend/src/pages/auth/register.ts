import type { APIRoute } from 'astro';
import { apiFetch } from '@/utils/api';

export const POST: APIRoute = async ({ request }) => {
  const body = await request.json();
  const res = await apiFetch('/api/users/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  const text = await res.text();
  return new Response(text, {
    status: res.status,
    headers: { 'Content-Type': res.headers.get('Content-Type') ?? 'application/json' },
  });
};
