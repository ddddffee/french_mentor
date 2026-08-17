import { apiClient } from "./client";
import { canUseDemoFallback } from "./demoFallback";
import { demoAuthResponse, demoUser } from "./demoData";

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
  try {
    const response = await apiClient.post<ApiResponse<AuthResponse>>("/auth/register", payload);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return {
        token: demoAuthResponse.token,
        user: { ...demoUser, username: payload.username || demoUser.username, email: payload.email || demoUser.email, level: payload.level ?? "A1" }
      };
    }
    throw error;
  }
}

export async function login(payload: LoginPayload): Promise<AuthResponse> {
  try {
    const response = await apiClient.post<ApiResponse<AuthResponse>>("/auth/login", payload);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoAuthResponse;
    }
    throw error;
  }
}

export async function logout(): Promise<void> {
  try {
    await apiClient.post<ApiResponse<{ status: string }>>("/auth/logout");
  } catch (error) {
    if (!canUseDemoFallback(error)) {
      throw error;
    }
  }
}

export async function fetchCurrentUser(): Promise<User> {
  try {
    const response = await apiClient.get<ApiResponse<User>>("/auth/me");
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoUser;
    }
    throw error;
  }
}
