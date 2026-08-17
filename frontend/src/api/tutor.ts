import { apiClient } from "./client";
import type { ApiResponse } from "./auth";

export interface TutorSource {
  documentId: number;
  chunkId: number;
  chapterTitle: string | null;
  page: number | null;
  section: string | null;
  similarity: number;
}

export interface TutorMessage {
  id: number;
  role: "USER" | "ASSISTANT";
  content: string;
  createdAt: string;
  sources: TutorSource[];
  noEvidence: boolean | null;
}

export interface TutorConversation {
  id: number;
  courseId: number;
  chapterId: number | null;
  status: "ACTIVE" | "ARCHIVED";
  messages: TutorMessage[];
}

export interface TutorAnswer {
  messageId: number;
  answer: string;
  sources: TutorSource[];
  noEvidence: boolean;
}

export async function createTutorConversation(courseId: number, chapterId?: number): Promise<TutorConversation> {
  const response = await apiClient.post<ApiResponse<TutorConversation>>("/tutor/conversations", { courseId, chapterId });
  return response.data.data;
}

export async function fetchTutorConversation(conversationId: number): Promise<TutorConversation> {
  const response = await apiClient.get<ApiResponse<TutorConversation>>(`/tutor/conversations/${conversationId}`);
  return response.data.data;
}

export async function sendTutorMessage(conversationId: number, content: string): Promise<TutorAnswer> {
  const response = await apiClient.post<ApiResponse<TutorAnswer>>(`/tutor/conversations/${conversationId}/messages`, { content });
  return response.data.data;
}
