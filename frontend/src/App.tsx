import { Link, Route, Routes } from "react-router-dom";
import { AppErrorBoundary } from "./components/AppErrorBoundary";
import { ProtectedRoute } from "./features/auth/ProtectedRoute";
import { AdminCourseEditPage } from "./pages/AdminCourseEditPage";
import { AdminCoursesPage } from "./pages/AdminCoursesPage";
import { AdminDashboardPage } from "./pages/AdminDashboardPage";
import { AdminDocumentsPage } from "./pages/AdminDocumentsPage";
import { AITutorPage } from "./pages/AITutorPage";
import { ChapterDetailPage } from "./pages/ChapterDetailPage";
import { CourseDetailPage } from "./pages/CourseDetailPage";
import { CourseListPage } from "./pages/CourseListPage";
import { HomePage } from "./pages/HomePage";
import { HealthPage } from "./pages/HealthPage";
import { LearningDetailPage } from "./pages/LearningDetailPage";
import { LearningRecordsPage } from "./pages/LearningRecordsPage";
import { LoginPage } from "./pages/LoginPage";
import { NotFoundPage } from "./pages/NotFoundPage";
import { PracticePage } from "./pages/PracticePage";
import { PracticeResultPage } from "./pages/PracticeResultPage";
import { RegisterPage } from "./pages/RegisterPage";
import { ScenarioListPage } from "./pages/ScenarioListPage";
import { useAuthStore } from "./stores/authStore";

export function App() {
  const token = useAuthStore((state) => state.token);
  const user = useAuthStore((state) => state.user);

  return (
    <div className="app-shell">
      <header className="app-header">
        <div>
          <h1>FrenchMentor AI</h1>
          <p>Course-synchronized AI French learning platform</p>
        </div>
        <nav>
          {token ? <span>{user?.username ?? "Signed in"}</span> : <Link to="/login">Login</Link>}
          <Link to="/">Home</Link>
          <Link to="/courses">Courses</Link>
          <Link to="/tutor">Tutor</Link>
          <Link to="/scenarios">Practice</Link>
          <Link to="/learning-records">Records</Link>
          {user?.role === "ADMIN" && <Link to="/admin">Admin</Link>}
          <Link to="/health">Health</Link>
        </nav>
      </header>
      <main>
        <AppErrorBoundary>
          <Routes>
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <HomePage />
              </ProtectedRoute>
            }
          />
          <Route path="/health" element={<HealthPage />} />
          <Route
            path="/courses"
            element={
              <ProtectedRoute>
                <CourseListPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/courses/:courseId"
            element={
              <ProtectedRoute>
                <CourseDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/chapters/:chapterId"
            element={
              <ProtectedRoute>
                <ChapterDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/tutor"
            element={
              <ProtectedRoute>
                <AITutorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/scenarios"
            element={
              <ProtectedRoute>
                <ScenarioListPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/practice/:sessionId"
            element={
              <ProtectedRoute>
                <PracticePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/practice/:sessionId/result"
            element={
              <ProtectedRoute>
                <PracticeResultPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/learning-records"
            element={
              <ProtectedRoute>
                <LearningRecordsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/learning-records/:recordId"
            element={
              <ProtectedRoute>
                <LearningDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin"
            element={
              <ProtectedRoute>
                <AdminDashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/courses"
            element={
              <ProtectedRoute>
                <AdminCoursesPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/courses/:courseId/edit"
            element={
              <ProtectedRoute>
                <AdminCourseEditPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/documents"
            element={
              <ProtectedRoute>
                <AdminDocumentsPage />
              </ProtectedRoute>
            }
          />
          <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </AppErrorBoundary>
      </main>
    </div>
  );
}
