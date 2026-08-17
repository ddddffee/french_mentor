import { apiClient } from "./client";
import type { ApiResponse } from "./auth";
import type { ChapterDetail, ChapterSummary, CourseDetail, CourseSummary, KnowledgePointSummary } from "./course";
import { demoCourses, findDemoChapter, findDemoCourse, toCourseSummary } from "./demoData";
import { canUseDemoFallback } from "./demoFallback";

export interface CoursePayload {
  code: string;
  title: string;
  level: string;
  description?: string;
  status: "DRAFT" | "PUBLISHED" | "ARCHIVED";
}

export interface ChapterPayload {
  title: string;
  description?: string;
  sortOrder: number;
}

export interface KnowledgePointPayload {
  code: string;
  title: string;
  type: string;
  description?: string;
}

export async function fetchAdminCourses(): Promise<CourseSummary[]> {
  try {
    const response = await apiClient.get<ApiResponse<CourseSummary[]>>("/admin/courses");
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoCourses.map(toCourseSummary);
    }
    throw error;
  }
}

export async function fetchAdminCourse(courseId: string): Promise<CourseDetail> {
  try {
    const response = await apiClient.get<ApiResponse<CourseDetail>>(`/admin/courses/${courseId}`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return findDemoCourse(courseId);
    }
    throw error;
  }
}

export async function fetchAdminChapter(chapterId: string): Promise<ChapterDetail> {
  try {
    const response = await apiClient.get<ApiResponse<ChapterDetail>>(`/admin/chapters/${chapterId}`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return findDemoChapter(chapterId);
    }
    throw error;
  }
}

export async function createAdminCourse(payload: CoursePayload): Promise<CourseDetail> {
  const response = await apiClient.post<ApiResponse<CourseDetail>>("/admin/courses", payload);
  return response.data.data;
}

export async function updateAdminCourse(courseId: number, payload: CoursePayload): Promise<CourseDetail> {
  const response = await apiClient.put<ApiResponse<CourseDetail>>(`/admin/courses/${courseId}`, payload);
  return response.data.data;
}

export async function deleteAdminCourse(courseId: number): Promise<void> {
  await apiClient.delete<ApiResponse<{ status: string }>>(`/admin/courses/${courseId}`);
}

export async function createAdminChapter(courseId: number, payload: ChapterPayload): Promise<ChapterSummary> {
  const response = await apiClient.post<ApiResponse<ChapterSummary>>(`/admin/courses/${courseId}/chapters`, payload);
  return response.data.data;
}

export async function updateAdminChapter(chapterId: number, payload: ChapterPayload): Promise<ChapterSummary> {
  const response = await apiClient.put<ApiResponse<ChapterSummary>>(`/admin/chapters/${chapterId}`, payload);
  return response.data.data;
}

export async function deleteAdminChapter(chapterId: number): Promise<void> {
  await apiClient.delete<ApiResponse<{ status: string }>>(`/admin/chapters/${chapterId}`);
}

export async function createAdminKnowledgePoint(
  chapterId: number,
  payload: KnowledgePointPayload
): Promise<KnowledgePointSummary> {
  const response = await apiClient.post<ApiResponse<KnowledgePointSummary>>(
    `/admin/chapters/${chapterId}/knowledge-points`,
    payload
  );
  return response.data.data;
}

export async function updateAdminKnowledgePoint(
  knowledgePointId: number,
  payload: KnowledgePointPayload
): Promise<KnowledgePointSummary> {
  const response = await apiClient.put<ApiResponse<KnowledgePointSummary>>(
    `/admin/knowledge-points/${knowledgePointId}`,
    payload
  );
  return response.data.data;
}

export async function deleteAdminKnowledgePoint(knowledgePointId: number): Promise<void> {
  await apiClient.delete<ApiResponse<{ status: string }>>(`/admin/knowledge-points/${knowledgePointId}`);
}
