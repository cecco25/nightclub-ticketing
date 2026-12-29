import type {
  CheckoutResponse,
  PurchaseRequest,
  PurchaseResponse,
  ValidateTicketResponse,
} from '@/types/purchases';
import { request } from './http';

export const purchasesApi = {
  getAll: () => request<PurchaseResponse[]>('/purchases'),
  create: (body: PurchaseRequest) =>
    request<PurchaseResponse>('/purchases', { method: 'POST', body: JSON.stringify(body) }),
  delete: (id: number) => request<void>(`/purchases/${id}`, { method: 'DELETE' }),
  checkout: (ticketId: number) =>
    request<CheckoutResponse>('/purchases/checkout', {
      method: 'POST',
      body: JSON.stringify({ ticketId }),
    }),
  myPurchases: () => request<PurchaseResponse[]>('/purchases'),
  validate: (id: number) => request<void>(`/purchases/${id}/validate`, { method: 'POST' }),
  validateByCode: (code: string) =>
    request<ValidateTicketResponse>('/purchases/validate', {
      method: 'POST',
      body: JSON.stringify({ code }),
    }),
  getQr: (id: number) => request<{ qrCode: string }>(`/purchases/${id}/qr`),
};
