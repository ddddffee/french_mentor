import { type FormEvent, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useNavigate } from "react-router-dom";
import { createAdminCourse, deleteAdminCourse, fetchAdminCourses, type CoursePayload } from "../api/adminCourses";
import { AsyncState } from "../features/course/AsyncState";
import { useAuthStore } from "../stores/authStore";

const initialCourse: CoursePayload = {
  code: "",
  title: "",
  level: "A1",
  description: "",
  status: "DRAFT"
};

export function AdminCoursesPage() {
  const user = useAuthStore((state) => state.user);
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [form, setForm] = useState<CoursePayload>(initialCourse);

  const coursesQuery = useQuery({
    enabled: user?.role === "ADMIN",
    queryKey: ["admin-courses"],
    queryFn: fetchAdminCourses,
    retry: false
  });

  const createMutation = useMutation({
    mutationFn: createAdminCourse,
    onSuccess: async (course) => {
      setForm(initialCourse);
      await queryClient.invalidateQueries({ queryKey: ["admin-courses"] });
      navigate(`/admin/courses/${course.id}/edit`);
    }
  });

  const deleteMutation = useMutation({
    mutationFn: deleteAdminCourse,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-courses"] });
    }
  });

  if (user?.role !== "ADMIN") {
    return (
      <section className="page-stack">
        <div className="panel">
          <h2>Admin Courses</h2>
          <p className="status error">Admin access is required.</p>
        </div>
      </section>
    );
  }

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await createMutation.mutateAsync(form);
  }

  return (
    <section className="page-stack">
      <Link className="text-link" to="/admin">Back to admin</Link>
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Admin Courses</h2>
            <p className="section-copy">Create courses and open them for chapter maintenance.</p>
          </div>
        </div>
        <form className="admin-form" onSubmit={handleCreate}>
          <label>
            Code
            <input value={form.code} onChange={(event) => setForm({ ...form, code: event.target.value })} required />
          </label>
          <label>
            Title
            <input value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required />
          </label>
          <label>
            Level
            <input value={form.level} onChange={(event) => setForm({ ...form, level: event.target.value })} required />
          </label>
          <label>
            Status
            <select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value as CoursePayload["status"] })}>
              <option value="DRAFT">Draft</option>
              <option value="PUBLISHED">Published</option>
              <option value="ARCHIVED">Archived</option>
            </select>
          </label>
          <label className="wide-field">
            Description
            <input value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
          </label>
          <button className="primary-action" disabled={createMutation.isPending} type="submit">
            {createMutation.isPending ? "Creating..." : "Create"}
          </button>
        </form>
        {createMutation.error && <AsyncState message="Course could not be created." tone="error" />}
      </div>

      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Courses</h2>
            <p className="section-copy">Draft, published, and archived courses are shown here.</p>
          </div>
          <button type="button" onClick={() => coursesQuery.refetch()} disabled={coursesQuery.isFetching}>
            Refresh
          </button>
        </div>
        {coursesQuery.isLoading && <AsyncState message="Loading admin courses..." />}
        {coursesQuery.error && (
          <AsyncState message="Admin courses could not be loaded." onRetry={() => coursesQuery.refetch()} retrying={coursesQuery.isFetching} tone="error" />
        )}
        {!coursesQuery.isLoading && !coursesQuery.error && (coursesQuery.data ?? []).length === 0 && (
          <AsyncState message="No courses exist yet." />
        )}
        <div className="admin-row-list">
          {(coursesQuery.data ?? []).map((course) => (
            <article className="admin-row" key={course.id}>
              <div>
                <strong>{course.title}</strong>
                <span>{course.code} · {course.level} · {course.status}</span>
              </div>
              <Link to={`/admin/courses/${course.id}/edit`}>Edit</Link>
              <button type="button" onClick={() => deleteMutation.mutate(course.id)} disabled={deleteMutation.isPending}>
                Delete
              </button>
            </article>
          ))}
        </div>
        {deleteMutation.error && <AsyncState message="Delete failed because related data may exist." tone="error" />}
      </div>
    </section>
  );
}
