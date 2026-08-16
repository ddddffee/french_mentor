import { apiClient } from "./client";
import type { ApiResponse } from "./auth";

export interface CourseSummary {
  id: number;
  code: string;
  title: string;
  level: string;
  description: string | null;
  status: string;
}

export interface ChapterSummary {
  id: number;
  courseId: number;
  title: string;
  description: string | null;
  sortOrder: number;
}

export interface CourseDetail extends CourseSummary {
  chapters: ChapterSummary[];
}

export interface KnowledgePointSummary {
  id: number;
  chapterId: number;
  code: string;
  title: string;
  type: string;
  description: string | null;
}

export interface ChapterDetail extends ChapterSummary {
  course: CourseSummary;
  knowledgePoints: KnowledgePointSummary[];
}

export async function fetchCourses(): Promise<CourseSummary[]> {
  const response = await apiClient.get<ApiResponse<CourseSummary[]>>("/courses");
  return response.data.data;
}

export async function fetchCourse(courseId: string): Promise<CourseDetail> {
  const response = await apiClient.get<ApiResponse<CourseDetail>>(`/courses/${courseId}`);
  return response.data.data;
}

export async function fetchCourseChapters(courseId: string): Promise<ChapterSummary[]> {
  const response = await apiClient.get<ApiResponse<ChapterSummary[]>>(`/courses/${courseId}/chapters`);
  return response.data.data;
}

export async function fetchChapter(chapterId: string): Promise<ChapterDetail> {
  const response = await apiClient.get<ApiResponse<ChapterDetail>>(`/chapters/${chapterId}`);
  return response.data.data;
}
