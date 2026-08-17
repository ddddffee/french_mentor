import { apiClient } from "./client";
import type { ApiResponse } from "./auth";
import { demoAdminDocuments } from "./demoData";
import { canUseDemoFallback } from "./demoFallback";

export interface AdminDocument {
  id: number;
  courseId: number;
  chapterId: number | null;
  filename: string;
  fileType: "MARKDOWN" | "TXT" | "PDF";
  status: "PENDING" | "PROCESSING" | "COMPLETED" | "FAILED";
  errorMessage: string | null;
  chunkCount: number;
  embeddedChunkCount: number;
}

export interface EmbeddedDocumentResponse {
  documentId: number;
  chunkCount: number;
  embeddedChunkCount: number;
  model: string | null;
}

export interface UploadDocumentPayload {
  courseId: number;
  chapterId?: number;
  file: File;
}

export async function fetchAdminDocuments(): Promise<AdminDocument[]> {
  try {
    const response = await apiClient.get<ApiResponse<AdminDocument[]>>("/admin/documents");
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoAdminDocuments;
    }
    throw error;
  }
}

export async function uploadAdminDocument(payload: UploadDocumentPayload): Promise<AdminDocument> {
  const formData = new FormData();
  formData.append("courseId", String(payload.courseId));
  if (payload.chapterId) {
    formData.append("chapterId", String(payload.chapterId));
  }
  formData.append("file", payload.file);

  const response = await apiClient.post<ApiResponse<AdminDocument>>("/admin/documents", formData, {
    headers: { "Content-Type": "multipart/form-data" }
  });
  return response.data.data;
}

export async function reprocessAdminDocument(documentId: number): Promise<AdminDocument> {
  const response = await apiClient.post<ApiResponse<AdminDocument>>(`/admin/documents/${documentId}/reprocess`);
  return response.data.data;
}

export async function embedAdminDocument(documentId: number): Promise<EmbeddedDocumentResponse> {
  const response = await apiClient.post<ApiResponse<EmbeddedDocumentResponse>>(`/admin/documents/${documentId}/embed`);
  return response.data.data;
}

export async function deleteAdminDocument(documentId: number): Promise<void> {
  await apiClient.delete<ApiResponse<{ status: string }>>(`/admin/documents/${documentId}`);
}
