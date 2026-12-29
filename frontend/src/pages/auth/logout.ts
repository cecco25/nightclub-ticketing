import type { APIRoute } from 'astro';

export const POST: APIRoute = ({ cookies }) => {
  cookies.delete('token', { path: '/' });
  cookies.delete('userRole', { path: '/' });
  return new Response(null, { status: 204 });
};
