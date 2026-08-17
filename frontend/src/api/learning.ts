import { apiClient } from "./client";
import type { ApiResponse } from "./auth";

export interface Mistake {
  id: number;
  learningRecordId: number;
  knowledgePointId: number | null;
  errorType: string;
  originalText: string | null;
  correctText: string | null;
  explanation: string;
  createdAt: string;
}

export interface LearningRecordSummary {
  id: number;
  practiceSessionId: number;
  courseId: number;
  chapterId: number | null;
  scenarioCode: string;
  score: number;
  summary: string;
  durationSeconds: number;
  createdAt: string;
}

export interface LearningRecordDetail extends LearningRecordSummary {
  mistakes: Mistake[];
}

export async function fetchLearningRecords(): Promise<LearningRecordSummary[]> {
  const response = await apiClient.get<ApiResponse<LearningRecordSummary[]>>("/learning-records");
  return response.data.data;
}

export async function fetchLearningRecord(recordId: string): Promise<LearningRecordDetail> {
  const response = await apiClient.get<ApiResponse<LearningRecordDetail>>(`/learning-records/${recordId}`);
  return response.data.data;
}

export async function fetchMistakes(): Promise<Mistake[]> {
  const response = await apiClient.get<ApiResponse<Mistake[]>>("/mistakes");
  return response.data.data;
}
