import type { ApiError } from '@/types/common';

const BASE = '/api';

export async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const headers = {
    'Content-Type': 'application/json',
    ...init?.headers,
  };
  const res = await fetch(`${BASE}${path}`, { ...init, headers });
  if (res.status === 204) return undefined as T;
  // 401 and 403 responses have no body
  if (!res.ok) throw (await res.json().catch(() => ({ status: res.status }))) as ApiError;
  return (await res.json()) as T;
}
