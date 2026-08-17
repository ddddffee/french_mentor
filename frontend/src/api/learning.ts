import { apiClient } from "./client";
import type { ApiResponse } from "./auth";
import { demoLearningRecords, demoMistakes, findDemoLearningRecord } from "./demoData";
import { canUseDemoFallback } from "./demoFallback";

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
  try {
    const response = await apiClient.get<ApiResponse<LearningRecordSummary[]>>("/learning-records");
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoLearningRecords;
    }
    throw error;
  }
}

export async function fetchLearningRecord(recordId: string): Promise<LearningRecordDetail> {
  try {
    const response = await apiClient.get<ApiResponse<LearningRecordDetail>>(`/learning-records/${recordId}`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return findDemoLearningRecord(recordId);
    }
    throw error;
  }
}

export async function fetchMistakes(): Promise<Mistake[]> {
  try {
    const response = await apiClient.get<ApiResponse<Mistake[]>>("/mistakes");
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoMistakes();
    }
    throw error;
  }
}
