import { Link } from "react-router-dom";
import { useAuthStore } from "../stores/authStore";

export function AdminDashboardPage() {
  const user = useAuthStore((state) => state.user);

  if (user?.role !== "ADMIN") {
    return (
      <section className="page-stack">
        <div className="panel">
          <h2>Admin</h2>
          <p className="status error">Admin access is required.</p>
        </div>
      </section>
    );
  }

  return (
    <section className="page-stack">
      <div className="panel">
        <h2>Admin</h2>
        <p className="section-copy">Maintain course structure and knowledge base processing.</p>
      </div>
      <div className="home-action-grid">
        <Link className="flow-card" to="/admin/courses">
          <span>Courses</span>
          <strong>Manage course content</strong>
          <p>Create and update courses, chapters, and knowledge points.</p>
        </Link>
        <Link className="flow-card" to="/admin/documents">
          <span>Documents</span>
          <strong>Manage knowledge base files</strong>
          <p>Upload documents, reprocess chunks, and trigger embeddings.</p>
        </Link>
      </div>
    </section>
  );
}
