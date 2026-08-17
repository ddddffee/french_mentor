import { apiClient } from "./client";
import type { ApiResponse } from "./auth";

export interface Scenario {
  code: string;
  title: string;
  description: string;
  level: string;
  chapterId: number | null;
}

export type PracticeState =
  | "START"
  | "ASK"
  | "WAIT_USER"
  | "EVALUATE"
  | "HINT"
  | "RETRY"
  | "DETAILED_HINT"
  | "SHOW_ANSWER"
  | "EXPLAIN"
  | "COMPLETED";

export interface Evaluation {
  id: number;
  correct: boolean;
  score: number;
  feedback: string;
  nextAction: string;
  hintLevel: number;
  knowledgePoints: string[];
}

export interface PracticeMessage {
  id: number;
  role: "USER" | "AGENT";
  content: string;
  state: PracticeState;
  createdAt: string;
}

export interface PracticeSession {
  id: number;
  courseId: number;
  chapterId: number | null;
  scenarioCode: string;
  state: PracticeState;
  score: number | null;
  currentStep: number;
  attemptCount: number;
  messages: PracticeMessage[];
  evaluations: Evaluation[];
}

export interface PracticeTurn {
  practiceSessionId: number;
  state: PracticeState;
  agentMessage: string;
  evaluation: Evaluation | null;
}

export async function fetchScenarios(chapterId?: string | null): Promise<Scenario[]> {
  const response = await apiClient.get<ApiResponse<Scenario[]>>("/scenarios", {
    params: chapterId ? { chapterId } : undefined
  });
  return response.data.data;
}

export async function createPracticeSession(input: {
  courseId: number;
  chapterId?: number | null;
  scenarioCode: string;
}): Promise<PracticeTurn> {
  const response = await apiClient.post<ApiResponse<PracticeTurn>>("/practice-sessions", input);
  return response.data.data;
}

export async function fetchPracticeSession(sessionId: string): Promise<PracticeSession> {
  const response = await apiClient.get<ApiResponse<PracticeSession>>(`/practice-sessions/${sessionId}`);
  return response.data.data;
}

export async function sendPracticeMessage(sessionId: string, content: string): Promise<PracticeTurn> {
  const response = await apiClient.post<ApiResponse<PracticeTurn>>(`/practice-sessions/${sessionId}/messages`, { content });
  return response.data.data;
}

export async function finishPracticeSession(sessionId: string): Promise<PracticeSession> {
  const response = await apiClient.post<ApiResponse<PracticeSession>>(`/practice-sessions/${sessionId}/finish`);
  return response.data.data;
}
