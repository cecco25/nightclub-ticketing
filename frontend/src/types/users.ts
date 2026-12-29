import type { Role } from './common';

export interface UserResponse {
  id: number;
  name: string;
  surname: string;
  username: string;
  email: string;
  role: Role;
  createdAt: string;
  updatedAt: string;
}

export interface UserRequest {
  name: string;
  surname: string;
  username: string;
  email: string;
  password?: string;
}
