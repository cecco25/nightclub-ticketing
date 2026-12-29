import type { UserRequest, UserResponse } from '@/types/users';
import { request } from './http';

export const usersApi = {
  getAll: () => request<UserResponse[]>('/users'),
  getById: (id: number) => request<UserResponse>(`/users/${id}`),
  create: (body: UserRequest) =>
    request<UserResponse>('/users', { method: 'POST', body: JSON.stringify(body) }),
  update: (id: number, body: UserRequest) =>
    request<UserResponse>(`/users/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  delete: (id: number) => request<void>(`/users/${id}`, { method: 'DELETE' }),
};
