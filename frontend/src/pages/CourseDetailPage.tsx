import { Link, useParams } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { fetchCourse } from "../api/course";
import { AsyncState } from "../features/course/AsyncState";

export function CourseDetailPage() {
  const { courseId } = useParams();
  const { data: course, error, isFetching, isLoading, refetch } = useQuery({
    enabled: Boolean(courseId),
    queryKey: ["course", courseId],
    queryFn: () => fetchCourse(courseId ?? ""),
    retry: false
  });

  return (
    <section className="page-stack">
      <Link to="/courses" className="text-link">Back to courses</Link>
      <div className="panel">
        {isLoading && <AsyncState message="Loading course..." />}
        {error && <AsyncState message="Course could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {!isLoading && !error && !course && <AsyncState message="Course not found." />}

        {course && (
          <>
            <div className="course-hero">
              <span className="level-badge">{course.level}</span>
              <h2>{course.title}</h2>
              <p>{course.description ?? "No description available."}</p>
            </div>

            <div className="content-section">
              <h3>Chapters</h3>
              {course.chapters.length === 0 ? (
                <AsyncState message="No chapters are available for this course yet." />
              ) : (
                <div className="chapter-list">
                  {course.chapters.map((chapter) => (
                    <Link className="chapter-row" key={chapter.id} to={`/chapters/${chapter.id}`}>
                      <span>{chapter.sortOrder}</span>
                      <div>
                        <strong>{chapter.title}</strong>
                        <p>{chapter.description ?? "No description available."}</p>
                      </div>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          </>
        )}
      </div>
    </section>
  );
}
