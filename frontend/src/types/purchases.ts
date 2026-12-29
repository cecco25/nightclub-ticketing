import type { PurchaseStatus } from './common';

export interface PurchaseResponse {
  id: number;
  status: PurchaseStatus;
  paymentDate: string | null;
  totalAmount: number;
  quantity: number;
  currency: string;
  verified: boolean;
  userId: number | null;
  userEmail: string | null;
  ticketId: number | null;
  eventName: string | null;
  ticketTypeName: string | null;
  validatedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PurchaseRequest {
  currency: string;
  userId: number;
  ticketId: number;
}

export interface CheckoutResponse {
  checkoutUrl: string;
  sessionId: string;
}

export interface ValidateTicketResponse {
  eventName: string;
  ticketTypeName: string;
}
