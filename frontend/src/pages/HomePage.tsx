import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { fetchCurrentUser, logout } from "../api/auth";
import { useAuthStore } from "../stores/authStore";

export function HomePage() {
  const token = useAuthStore((state) => state.token);
  const user = useAuthStore((state) => state.user);
  const setUser = useAuthStore((state) => state.setUser);
  const clearSession = useAuthStore((state) => state.clearSession);

  const { data, error, isLoading, isFetching, refetch } = useQuery({
    enabled: Boolean(token),
    queryKey: ["current-user"],
    queryFn: async () => {
      const currentUser = await fetchCurrentUser();
      setUser(currentUser);
      return currentUser;
    },
    retry: false
  });

  const currentUser = data ?? user;

  async function handleLogout() {
    try {
      await logout();
    } finally {
      clearSession();
    }
  }

  return (
    <section className="page-stack">
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Home</h2>
            <p className="section-copy">Continue from your profile into the course browser.</p>
          </div>
          <button type="button" onClick={handleLogout}>
            Logout
          </button>
        </div>

        {isLoading && <p className="status muted">Loading current user...</p>}

        {error && (
          <div className="status error">
            <strong>Session unavailable.</strong>
            <span>Sign in again or retry.</span>
            <button type="button" onClick={() => refetch()} disabled={isFetching}>
              Retry
            </button>
          </div>
        )}

        {currentUser && (
          <div className="profile-grid">
            <div>
              <span>Username</span>
              <strong>{currentUser.username}</strong>
            </div>
            <div>
              <span>Email</span>
              <strong>{currentUser.email}</strong>
            </div>
            <div>
              <span>Level</span>
              <strong>{currentUser.level}</strong>
            </div>
            <div>
              <span>Role</span>
              <strong>{currentUser.role}</strong>
            </div>
          </div>
        )}
      </div>

      <div className="panel action-panel">
        <div>
          <h2>Course browser</h2>
          <p className="section-copy">Browse courses, open chapter outlines, and inspect knowledge points.</p>
        </div>
        <Link className="primary-link" to="/courses">Open courses</Link>
      </div>

      <div className="home-action-grid">
        <Link className="flow-card" to="/tutor">
          <span>AI Tutor</span>
          <strong>Start a grounded tutor session</strong>
          <p>Choose a course and ask questions against the current course material.</p>
        </Link>
        <Link className="flow-card" to="/scenarios">
          <span>Agent Practice</span>
          <strong>Run a guided practice flow</strong>
          <p>Select a course, pick a scenario, and continue to the result page.</p>
        </Link>
        <Link className="flow-card" to="/learning-records">
          <span>Records</span>
          <strong>Review completed practice</strong>
          <p>Open summaries, scores, and mistake details from previous sessions.</p>
        </Link>
        {currentUser?.role === "ADMIN" && (
          <Link className="flow-card" to="/admin">
            <span>Admin</span>
            <strong>Maintain courses and documents</strong>
            <p>Manage course structure, knowledge points, and document processing.</p>
          </Link>
        )}
      </div>
    </section>
  );
}
