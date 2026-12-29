export type UserRole = 'CUSTOMER' | 'MANAGER';

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  password: string;
  newsletterOptIn: boolean;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface ProfileRequest {
  firstName: string;
  lastName: string;
  phone: string | null;
  newsletterOptIn: boolean;
}

export interface SubscribeRequest {
  email: string;
}

export interface UserResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  role: UserRole;
  newsletterOptIn: boolean;
}

export interface AuthResponse {
  token: string;
  user: UserResponse;
}
