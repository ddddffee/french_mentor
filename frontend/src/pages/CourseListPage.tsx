import { Link } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { fetchCourses } from "../api/course";
import { AsyncState } from "../features/course/AsyncState";

export function CourseListPage() {
  const { data: courses = [], error, isFetching, isLoading, refetch } = useQuery({
    queryKey: ["courses"],
    queryFn: fetchCourses,
    retry: false
  });

  return (
    <section className="page-stack">
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Courses</h2>
            <p className="section-copy">Choose a French course and continue into its chapters.</p>
          </div>
        </div>

        {isLoading && <AsyncState message="Loading courses..." />}
        {error && <AsyncState message="Courses could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {!isLoading && !error && courses.length === 0 && <AsyncState message="No courses are available yet." />}

        {courses.length > 0 && (
          <div className="course-grid">
            {courses.map((course) => (
              <Link className="course-card" key={course.id} to={`/courses/${course.id}`}>
                <div className="course-card-top">
                  <span className="level-badge">{course.level}</span>
                  <span>{course.code}</span>
                </div>
                <h3>{course.title}</h3>
                <p>{course.description ?? "No description available."}</p>
              </Link>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}
