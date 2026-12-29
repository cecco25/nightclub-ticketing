import type { EventRequest, EventResponse } from '@/types/events';
import { request } from './http';

export const eventsApi = {
  getAll: () => request<EventResponse[]>('/events'),
  getById: (id: number) => request<EventResponse>(`/events/${id}`),
  create: (body: EventRequest) =>
    request<EventResponse>('/events', { method: 'POST', body: JSON.stringify(body) }),
  update: (id: number, body: EventRequest) =>
    request<EventResponse>(`/events/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  delete: (id: number) => request<void>(`/events/${id}`, { method: 'DELETE' }),
};
