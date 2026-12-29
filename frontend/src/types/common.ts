export type Role = 'USER' | 'ADMIN';
export type PurchaseStatus = 'PENDING' | 'COMPLETED' | 'CANCELLED' | 'REFUNDED';

export interface ApiError {
  status: number;
  error: string;
  message: string;
  timestamp: string;
  fieldErrors: string[];
}
