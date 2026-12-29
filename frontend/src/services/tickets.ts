import type {
  TicketTypeRequest,
  TicketTypeResponse,
  TicketRequest,
  TicketResponse,
} from '@/types/tickets';
import { request } from './http';

export const ticketTypesApi = {
  getAll: () => request<TicketTypeResponse[]>('/ticket-types'),
  create: (body: TicketTypeRequest) =>
    request<TicketTypeResponse>('/ticket-types', { method: 'POST', body: JSON.stringify(body) }),
  update: (id: number, body: TicketTypeRequest) =>
    request<TicketTypeResponse>(`/ticket-types/${id}`, {
      method: 'PUT',
      body: JSON.stringify(body),
    }),
  delete: (id: number) => request<void>(`/ticket-types/${id}`, { method: 'DELETE' }),
};

export const ticketsApi = {
  getAll: () => request<TicketResponse[]>('/tickets'),
  getByEvent: (eventId: number) => request<TicketResponse[]>(`/tickets?eventId=${eventId}`),
  create: (body: TicketRequest) =>
    request<TicketResponse>('/tickets', { method: 'POST', body: JSON.stringify(body) }),
  update: (id: number, body: TicketRequest) =>
    request<TicketResponse>(`/tickets/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  delete: (id: number) => request<void>(`/tickets/${id}`, { method: 'DELETE' }),
};
