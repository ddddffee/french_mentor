import { type FormEvent, useEffect, useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useParams } from "react-router-dom";
import {
  createAdminChapter,
  createAdminKnowledgePoint,
  deleteAdminChapter,
  deleteAdminKnowledgePoint,
  fetchAdminChapter,
  fetchAdminCourse,
  updateAdminChapter,
  updateAdminCourse,
  updateAdminKnowledgePoint,
  type ChapterPayload,
  type CoursePayload,
  type KnowledgePointPayload
} from "../api/adminCourses";
import { AsyncState } from "../features/course/AsyncState";
import { useAuthStore } from "../stores/authStore";

const emptyChapter: ChapterPayload = { title: "", description: "", sortOrder: 1 };
const emptyKnowledgePoint: KnowledgePointPayload = { code: "", title: "", type: "grammar", description: "" };

export function AdminCourseEditPage() {
  const { courseId } = useParams();
  const user = useAuthStore((state) => state.user);
  const queryClient = useQueryClient();
  const [selectedChapterId, setSelectedChapterId] = useState("");
  const [editingKnowledgePointId, setEditingKnowledgePointId] = useState<number | null>(null);
  const [courseForm, setCourseForm] = useState<CoursePayload | null>(null);
  const [chapterForm, setChapterForm] = useState<ChapterPayload>(emptyChapter);
  const [knowledgeForm, setKnowledgeForm] = useState<KnowledgePointPayload>(emptyKnowledgePoint);

  const courseQuery = useQuery({
    enabled: Boolean(courseId && user?.role === "ADMIN"),
    queryKey: ["admin-course", courseId],
    queryFn: () => fetchAdminCourse(courseId ?? ""),
    retry: false
  });
  const chapterQuery = useQuery({
    enabled: Boolean(selectedChapterId && user?.role === "ADMIN"),
    queryKey: ["admin-chapter", selectedChapterId],
    queryFn: () => fetchAdminChapter(selectedChapterId),
    retry: false
  });

  useEffect(() => {
    if (courseQuery.data) {
      setCourseForm({
        code: courseQuery.data.code,
        title: courseQuery.data.title,
        level: courseQuery.data.level,
        description: courseQuery.data.description ?? "",
        status: courseQuery.data.status as CoursePayload["status"]
      });
      setSelectedChapterId((current) => current || courseQuery.data.chapters[0]?.id.toString() || "");
    }
  }, [courseQuery.data]);

  const selectedChapter = useMemo(() => {
    return courseQuery.data?.chapters.find((chapter) => chapter.id.toString() === selectedChapterId);
  }, [courseQuery.data?.chapters, selectedChapterId]);

  useEffect(() => {
    if (selectedChapter) {
      setChapterForm({
        title: selectedChapter.title,
        description: selectedChapter.description ?? "",
        sortOrder: selectedChapter.sortOrder
      });
    } else {
      setChapterForm(emptyChapter);
    }
  }, [selectedChapter]);

  const refreshCourse = async () => {
    await queryClient.invalidateQueries({ queryKey: ["admin-course", courseId] });
    await queryClient.invalidateQueries({ queryKey: ["admin-courses"] });
  };

  const updateCourseMutation = useMutation({
    mutationFn: (payload: CoursePayload) => updateAdminCourse(Number(courseId), payload),
    onSuccess: refreshCourse
  });
  const createChapterMutation = useMutation({
    mutationFn: (payload: ChapterPayload) => createAdminChapter(Number(courseId), payload),
    onSuccess: async (chapter) => {
      await refreshCourse();
      setSelectedChapterId(chapter.id.toString());
    }
  });
  const updateChapterMutation = useMutation({
    mutationFn: (payload: ChapterPayload) => updateAdminChapter(Number(selectedChapterId), payload),
    onSuccess: refreshCourse
  });
  const deleteChapterMutation = useMutation({
    mutationFn: deleteAdminChapter,
    onSuccess: async () => {
      setSelectedChapterId("");
      await refreshCourse();
    }
  });
  const createKnowledgeMutation = useMutation({
    mutationFn: (payload: KnowledgePointPayload) => createAdminKnowledgePoint(Number(selectedChapterId), payload),
    onSuccess: async () => {
      setKnowledgeForm(emptyKnowledgePoint);
      setEditingKnowledgePointId(null);
      await queryClient.invalidateQueries({ queryKey: ["admin-chapter", selectedChapterId] });
    }
  });
  const updateKnowledgeMutation = useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: KnowledgePointPayload }) => updateAdminKnowledgePoint(id, payload),
    onSuccess: async () => {
      setKnowledgeForm(emptyKnowledgePoint);
      setEditingKnowledgePointId(null);
      await queryClient.invalidateQueries({ queryKey: ["admin-chapter", selectedChapterId] });
    }
  });
  const deleteKnowledgeMutation = useMutation({
    mutationFn: deleteAdminKnowledgePoint,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-chapter", selectedChapterId] });
    }
  });

  if (user?.role !== "ADMIN") {
    return (
      <section className="page-stack">
        <div className="panel">
          <h2>Admin Course</h2>
          <p className="status error">Admin access is required.</p>
        </div>
      </section>
    );
  }

  async function handleCourseSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (courseForm) {
      await updateCourseMutation.mutateAsync(courseForm);
    }
  }

  async function handleChapterCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await createChapterMutation.mutateAsync(chapterForm);
  }

  async function handleChapterSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await updateChapterMutation.mutateAsync(chapterForm);
  }

  async function handleKnowledgeCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (editingKnowledgePointId) {
      await updateKnowledgeMutation.mutateAsync({ id: editingKnowledgePointId, payload: knowledgeForm });
    } else {
      await createKnowledgeMutation.mutateAsync(knowledgeForm);
    }
  }

  return (
    <section className="page-stack">
      <Link className="text-link" to="/admin/courses">Back to admin courses</Link>
      {courseQuery.isLoading && <div className="panel"><AsyncState message="Loading course..." /></div>}
      {courseQuery.error && (
        <div className="panel">
          <AsyncState message="Admin course could not be loaded." onRetry={() => courseQuery.refetch()} retrying={courseQuery.isFetching} tone="error" />
        </div>
      )}
      {courseForm && courseQuery.data && (
        <>
          <div className="panel">
            <h2>{courseQuery.data.title}</h2>
            <form className="admin-form" onSubmit={handleCourseSave}>
              <label>
                Code
                <input value={courseForm.code} onChange={(event) => setCourseForm({ ...courseForm, code: event.target.value })} required />
              </label>
              <label>
                Title
                <input value={courseForm.title} onChange={(event) => setCourseForm({ ...courseForm, title: event.target.value })} required />
              </label>
              <label>
                Level
                <input value={courseForm.level} onChange={(event) => setCourseForm({ ...courseForm, level: event.target.value })} required />
              </label>
              <label>
                Status
                <select value={courseForm.status} onChange={(event) => setCourseForm({ ...courseForm, status: event.target.value as CoursePayload["status"] })}>
                  <option value="DRAFT">Draft</option>
                  <option value="PUBLISHED">Published</option>
                  <option value="ARCHIVED">Archived</option>
                </select>
              </label>
              <label className="wide-field">
                Description
                <input value={courseForm.description} onChange={(event) => setCourseForm({ ...courseForm, description: event.target.value })} />
              </label>
              <button className="primary-action" disabled={updateCourseMutation.isPending} type="submit">Save course</button>
            </form>
            {updateCourseMutation.error && <AsyncState message="Course save failed." tone="error" />}
          </div>

          <div className="panel">
            <div className="panel-heading">
              <div>
                <h2>Chapters</h2>
                <p className="section-copy">Select a chapter to edit its knowledge points.</p>
              </div>
            </div>
            <div className="admin-row-list">
              {courseQuery.data.chapters.map((chapter) => (
                <article className={`admin-row ${chapter.id.toString() === selectedChapterId ? "admin-row-active" : ""}`} key={chapter.id}>
                  <button type="button" onClick={() => setSelectedChapterId(chapter.id.toString())}>
                    {chapter.sortOrder}. {chapter.title}
                  </button>
                  <button type="button" onClick={() => deleteChapterMutation.mutate(chapter.id)} disabled={deleteChapterMutation.isPending}>
                    Delete
                  </button>
                </article>
              ))}
            </div>
            <form className="admin-form" onSubmit={selectedChapterId ? handleChapterSave : handleChapterCreate}>
              <label>
                Title
                <input value={chapterForm.title} onChange={(event) => setChapterForm({ ...chapterForm, title: event.target.value })} required />
              </label>
              <label>
                Sort
                <input min="0" type="number" value={chapterForm.sortOrder} onChange={(event) => setChapterForm({ ...chapterForm, sortOrder: Number(event.target.value) })} required />
              </label>
              <label className="wide-field">
                Description
                <input value={chapterForm.description} onChange={(event) => setChapterForm({ ...chapterForm, description: event.target.value })} />
              </label>
              <button className="primary-action" disabled={createChapterMutation.isPending || updateChapterMutation.isPending} type="submit">
                {selectedChapterId ? "Save chapter" : "Create chapter"}
              </button>
              {selectedChapterId && <button type="button" onClick={() => { setSelectedChapterId(""); setChapterForm(emptyChapter); }}>New chapter</button>}
            </form>
            {(createChapterMutation.error || updateChapterMutation.error || deleteChapterMutation.error) && (
              <AsyncState message="Chapter change failed. Related data may prevent deletion." tone="error" />
            )}
          </div>

          <div className="panel">
            <h2>Knowledge Points</h2>
            {!selectedChapterId && <AsyncState message="Select a chapter to maintain knowledge points." />}
            {chapterQuery.isLoading && <AsyncState message="Loading knowledge points..." />}
            {chapterQuery.error && <AsyncState message="Knowledge points could not be loaded." onRetry={() => chapterQuery.refetch()} retrying={chapterQuery.isFetching} tone="error" />}
            {chapterQuery.data && (
              <>
                <div className="admin-row-list">
                  {chapterQuery.data.knowledgePoints.map((knowledgePoint) => (
                    <article className="admin-row" key={knowledgePoint.id}>
                      <div>
                        <strong>{knowledgePoint.title}</strong>
                        <span>{knowledgePoint.code} · {knowledgePoint.type}</span>
                      </div>
                      <button
                        type="button"
                        onClick={() => {
                          setEditingKnowledgePointId(knowledgePoint.id);
                          setKnowledgeForm({
                            code: knowledgePoint.code,
                            title: knowledgePoint.title,
                            type: knowledgePoint.type,
                            description: knowledgePoint.description ?? ""
                          });
                        }}
                      >
                        Edit
                      </button>
                      <button type="button" onClick={() => deleteKnowledgeMutation.mutate(knowledgePoint.id)} disabled={deleteKnowledgeMutation.isPending}>
                        Delete
                      </button>
                    </article>
                  ))}
                </div>
                <form className="admin-form" onSubmit={handleKnowledgeCreate}>
                  <label>
                    Code
                    <input value={knowledgeForm.code} onChange={(event) => setKnowledgeForm({ ...knowledgeForm, code: event.target.value })} required />
                  </label>
                  <label>
                    Title
                    <input value={knowledgeForm.title} onChange={(event) => setKnowledgeForm({ ...knowledgeForm, title: event.target.value })} required />
                  </label>
                  <label>
                    Type
                    <input value={knowledgeForm.type} onChange={(event) => setKnowledgeForm({ ...knowledgeForm, type: event.target.value })} required />
                  </label>
                  <label className="wide-field">
                    Description
                    <input value={knowledgeForm.description} onChange={(event) => setKnowledgeForm({ ...knowledgeForm, description: event.target.value })} />
                  </label>
                  <button
                    className="primary-action"
                    disabled={createKnowledgeMutation.isPending || updateKnowledgeMutation.isPending}
                    type="submit"
                  >
                    {editingKnowledgePointId ? "Save knowledge point" : "Add knowledge point"}
                  </button>
                  {editingKnowledgePointId && (
                    <button type="button" onClick={() => { setEditingKnowledgePointId(null); setKnowledgeForm(emptyKnowledgePoint); }}>
                      New knowledge point
                    </button>
                  )}
                </form>
              </>
            )}
            {(createKnowledgeMutation.error || updateKnowledgeMutation.error || deleteKnowledgeMutation.error) && (
              <AsyncState message="Knowledge point change failed." tone="error" />
            )}
          </div>
        </>
      )}
    </section>
  );
}
