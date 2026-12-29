export interface TicketTypeResponse {
  id: number;
  name: string;
  createdAt: string;
  updatedAt: string;
}

export interface TicketTypeRequest {
  name: string;
}

export interface TicketResponse {
  id: number;
  price: number;
  availableQuantity: number;
  startSaleDate: string | null;
  endSaleDate: string;
  eventId: number;
  eventName: string;
  ticketTypeId: number;
  ticketTypeName: string;
  createdAt: string;
  updatedAt: string;
}

export interface TicketRequest {
  price: number;
  availableQuantity: number;
  startSaleDate?: string;
  endSaleDate: string;
  eventId: number;
  ticketTypeId: number;
}
