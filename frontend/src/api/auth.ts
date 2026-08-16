import { apiClient } from "./client";

export interface User {
  id: number;
  username: string;
  email: string;
  level: string;
  role: "LEARNER" | "ADMIN";
  currentCourseId: number | null;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  error: null | {
    code: string;
    message: string;
  };
}

export interface RegisterPayload {
  username: string;
  email: string;
  password: string;
  level?: string;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export async function register(payload: RegisterPayload): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>("/auth/register", payload);
  return response.data.data;
}

export async function login(payload: LoginPayload): Promise<AuthResponse> {
  const response = await apiClient.post<ApiResponse<AuthResponse>>("/auth/login", payload);
  return response.data.data;
}

export async function logout(): Promise<void> {
  await apiClient.post<ApiResponse<{ status: string }>>("/auth/logout");
}

export async function fetchCurrentUser(): Promise<User> {
  const response = await apiClient.get<ApiResponse<User>>("/auth/me");
  return response.data.data;
}
