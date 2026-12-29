export interface EventResponse {
  id: number;
  name: string;
  date: string;
  description: string | null;
  imageUrl: string | null;
  publicationDate: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface EventRequest {
  name: string;
  date: string;
  description?: string;
  imageUrl?: string;
  publicationDate?: string;
}
