import { AxiosError } from "axios";

export const DEMO_TOKEN = "demo-offline-token";

export function isDemoFallbackEnabled() {
  return import.meta.env.VITE_ENABLE_DEMO_FALLBACK !== "false";
}

export function isDemoSession() {
  return localStorage.getItem("frenchmentor.token") === DEMO_TOKEN;
}

export function canUseDemoFallback(error: unknown) {
  return isDemoFallbackEnabled() && (isDemoSession() || (error instanceof AxiosError && !error.response));
}
