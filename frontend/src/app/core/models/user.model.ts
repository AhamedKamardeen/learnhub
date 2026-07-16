export type Role = 'STUDENT' | 'INSTRUCTOR' | 'ADMIN';

export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
  profilePictureUrl?: string;
  active: boolean;
  createdAt: string;
}

export interface LoginResponse {
  token: string;
  userId: number;
  name: string;
  role: Role;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  role: Role;
}

export interface LoginRequest {
  email: string;
  password: string;
}
