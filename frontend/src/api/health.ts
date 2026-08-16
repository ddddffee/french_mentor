import { apiClient } from "./client";

export interface HealthResponse {
  success: boolean;
  data: {
    status: string;
    service: string;
    timestamp: string;
  };
  error: null | {
    code: string;
    message: string;
  };
}

export async function fetchHealth(): Promise<HealthResponse> {
  const response = await apiClient.get<HealthResponse>("/health");
  return response.data;
}

