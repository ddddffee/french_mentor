import { apiClient } from "./client";
import type { ApiResponse } from "./auth";
import { canUseDemoFallback } from "./demoFallback";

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

const demoConversations = new Map<number, TutorConversation>();
let nextDemoConversationId = 8801;
let nextDemoTutorMessageId = 88001;

export async function createTutorConversation(courseId: number, chapterId?: number): Promise<TutorConversation> {
  try {
    const response = await apiClient.post<ApiResponse<TutorConversation>>("/tutor/conversations", { courseId, chapterId });
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      const conversation = createDemoConversation(courseId, chapterId);
      demoConversations.set(conversation.id, conversation);
      return conversation;
    }
    throw error;
  }
}

export async function fetchTutorConversation(conversationId: number): Promise<TutorConversation> {
  try {
    const response = await apiClient.get<ApiResponse<TutorConversation>>(`/tutor/conversations/${conversationId}`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoConversations.get(conversationId) ?? createDemoConversation(101);
    }
    throw error;
  }
}

export async function sendTutorMessage(conversationId: number, content: string): Promise<TutorAnswer> {
  try {
    const response = await apiClient.post<ApiResponse<TutorAnswer>>(`/tutor/conversations/${conversationId}/messages`, { content });
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return answerDemoTutorMessage(conversationId, content);
    }
    throw error;
  }
}

function createDemoConversation(courseId: number, chapterId?: number): TutorConversation {
  const conversation: TutorConversation = {
    id: nextDemoConversationId++,
    courseId,
    chapterId: chapterId ?? null,
    status: "ACTIVE",
    messages: [
      {
        id: nextDemoTutorMessageId++,
        role: "ASSISTANT",
        content: "Demo tutor is ready. Ask about greetings, travel, cafe ordering, market shopping, or opinions.",
        createdAt: new Date().toISOString(),
        sources: [],
        noEvidence: false
      }
    ]
  };
  demoConversations.set(conversation.id, conversation);
  return conversation;
}

function answerDemoTutorMessage(conversationId: number, content: string): TutorAnswer {
  const conversation = demoConversations.get(conversationId) ?? createDemoConversation(101);
  conversation.messages.push({
    id: nextDemoTutorMessageId++,
    role: "USER",
    content,
    createdAt: new Date().toISOString(),
    sources: [],
    noEvidence: null
  });
  const sources: TutorSource[] = [
    { documentId: 501, chunkId: 9001, chapterTitle: "Demo Knowledge Base", page: null, section: "Course phrases", similarity: 0.91 }
  ];
  const answer = `Demo answer: use a short, polite French sentence. For example, "Bonjour, je voudrais..." works for many beginner service situations. Your question was: ${content}`;
  conversation.messages.push({
    id: nextDemoTutorMessageId++,
    role: "ASSISTANT",
    content: answer,
    createdAt: new Date().toISOString(),
    sources,
    noEvidence: false
  });
  demoConversations.set(conversation.id, conversation);
  return {
    messageId: nextDemoTutorMessageId - 1,
    answer,
    sources,
    noEvidence: false
  };
}
