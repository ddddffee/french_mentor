import { type ChangeEvent, type FormEvent, useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  deleteAdminDocument,
  embedAdminDocument,
  fetchAdminDocuments,
  reprocessAdminDocument,
  uploadAdminDocument
} from "../api/adminDocuments";
import { fetchCourse, fetchCourses } from "../api/course";
import { DocumentStatusBadge } from "../features/admin/documents/DocumentStatusBadge";
import { AsyncState } from "../features/course/AsyncState";
import { useAuthStore } from "../stores/authStore";

export function AdminDocumentsPage() {
  const queryClient = useQueryClient();
  const user = useAuthStore((state) => state.user);
  const [courseId, setCourseId] = useState("");
  const [chapterId, setChapterId] = useState("");
  const [file, setFile] = useState<File | null>(null);

  const coursesQuery = useQuery({
    enabled: user?.role === "ADMIN",
    queryKey: ["courses"],
    queryFn: fetchCourses,
    retry: false
  });
  const selectedCourseQuery = useQuery({
    enabled: Boolean(courseId),
    queryKey: ["course", courseId],
    queryFn: () => fetchCourse(courseId),
    retry: false
  });
  const documentsQuery = useQuery({
    enabled: user?.role === "ADMIN",
    queryKey: ["admin-documents"],
    queryFn: fetchAdminDocuments,
    retry: false
  });

  const uploadMutation = useMutation({
    mutationFn: uploadAdminDocument,
    onSuccess: async () => {
      setFile(null);
      await queryClient.invalidateQueries({ queryKey: ["admin-documents"] });
    }
  });
  const reprocessMutation = useMutation({
    mutationFn: reprocessAdminDocument,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-documents"] });
    }
  });
  const embedMutation = useMutation({
    mutationFn: embedAdminDocument,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-documents"] });
    }
  });
  const deleteMutation = useMutation({
    mutationFn: deleteAdminDocument,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-documents"] });
    }
  });

  const chapters = selectedCourseQuery.data?.chapters ?? [];
  const documents = documentsQuery.data ?? [];
  const canUpload = Boolean(courseId && file && !uploadMutation.isPending);

  const courseNameById = useMemo(() => {
    return new Map((coursesQuery.data ?? []).map((course) => [course.id, course.title]));
  }, [coursesQuery.data]);

  function handleCourseChange(event: ChangeEvent<HTMLSelectElement>) {
    setCourseId(event.target.value);
    setChapterId("");
  }

  if (user?.role !== "ADMIN") {
    return (
      <section className="page-stack">
        <div className="panel">
          <h2>Admin Documents</h2>
          <p className="status error">Admin access is required.</p>
        </div>
      </section>
    );
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!courseId || !file) {
      return;
    }
    await uploadMutation.mutateAsync({
      courseId: Number(courseId),
      chapterId: chapterId ? Number(chapterId) : undefined,
      file
    });
  }

  return (
    <section className="page-stack">
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Admin Documents</h2>
            <p className="section-copy">Upload course material and generate document chunks for later retrieval.</p>
          </div>
        </div>

        {coursesQuery.isLoading && <AsyncState message="Loading courses..." />}
        {coursesQuery.error && (
          <AsyncState
            message="Courses could not be loaded."
            onRetry={() => coursesQuery.refetch()}
            retrying={coursesQuery.isFetching}
            tone="error"
          />
        )}

        {!coursesQuery.isLoading && !coursesQuery.error && (
          <form className="document-form" onSubmit={handleSubmit}>
            <label>
              Course
              <select value={courseId} onChange={handleCourseChange} required>
                <option value="">Select course</option>
                {(coursesQuery.data ?? []).map((course) => (
                  <option key={course.id} value={course.id}>
                    {course.title}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Chapter
              <select value={chapterId} onChange={(event) => setChapterId(event.target.value)} disabled={!courseId}>
                <option value="">Whole course</option>
                {chapters.map((chapter) => (
                  <option key={chapter.id} value={chapter.id}>
                    {chapter.sortOrder}. {chapter.title}
                  </option>
                ))}
              </select>
            </label>

            <label>
              File
              <input
                accept=".md,.markdown,.txt,.pdf"
                onChange={(event) => setFile(event.target.files?.[0] ?? null)}
                type="file"
              />
            </label>

            <button className="primary-action" disabled={!canUpload} type="submit">
              {uploadMutation.isPending ? "Uploading..." : "Upload"}
            </button>
          </form>
        )}

        {uploadMutation.error && <AsyncState message="Upload failed. Check the file type and try again." tone="error" />}
      </div>

      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Documents</h2>
            <p className="section-copy">Track processing status and chunk counts.</p>
          </div>
          <button type="button" onClick={() => documentsQuery.refetch()} disabled={documentsQuery.isFetching}>
            Refresh
          </button>
        </div>

        {documentsQuery.isLoading && <AsyncState message="Loading documents..." />}
        {documentsQuery.error && (
          <AsyncState
            message="Documents could not be loaded."
            onRetry={() => documentsQuery.refetch()}
            retrying={documentsQuery.isFetching}
            tone="error"
          />
        )}
        {!documentsQuery.isLoading && !documentsQuery.error && documents.length === 0 && (
          <AsyncState message="No documents have been uploaded yet." />
        )}

        {documents.length > 0 && (
          <div className="document-list">
            {documents.map((document) => (
              <article className="document-row" key={document.id}>
                <div>
                  <strong>{document.filename}</strong>
                  <span>{courseNameById.get(document.courseId) ?? `Course ${document.courseId}`}</span>
                </div>
                <DocumentStatusBadge status={document.status} />
                <span>{document.fileType}</span>
                <span>{document.chunkCount} chunks</span>
                <span>{document.embeddedChunkCount} embedded</span>
                <div className="document-actions">
                  <button
                    type="button"
                    onClick={() => embedMutation.mutate(document.id)}
                    disabled={embedMutation.isPending || document.status !== "COMPLETED" || document.chunkCount === 0}
                  >
                    Embed
                  </button>
                  <button
                    type="button"
                    onClick={() => reprocessMutation.mutate(document.id)}
                    disabled={reprocessMutation.isPending || embedMutation.isPending}
                  >
                    Reprocess
                  </button>
                  <button
                    type="button"
                    onClick={() => deleteMutation.mutate(document.id)}
                    disabled={deleteMutation.isPending || embedMutation.isPending}
                  >
                    Delete
                  </button>
                </div>
                {document.errorMessage && <p className="document-error">{document.errorMessage}</p>}
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}
