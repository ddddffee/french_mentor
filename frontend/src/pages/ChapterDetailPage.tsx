import { Link, useParams } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import { fetchChapter } from "../api/course";
import { AsyncState } from "../features/course/AsyncState";

export function ChapterDetailPage() {
  const { chapterId } = useParams();
  const { data: chapter, error, isFetching, isLoading, refetch } = useQuery({
    enabled: Boolean(chapterId),
    queryKey: ["chapter", chapterId],
    queryFn: () => fetchChapter(chapterId ?? ""),
    retry: false
  });

  return (
    <section className="page-stack">
      {chapter?.course && <Link to={`/courses/${chapter.course.id}`} className="text-link">Back to course</Link>}
      <div className="panel">
        {isLoading && <AsyncState message="Loading chapter..." />}
        {error && <AsyncState message="Chapter could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {!isLoading && !error && !chapter && <AsyncState message="Chapter not found." />}

        {chapter && (
          <>
            <div className="course-hero">
              <span className="level-badge">{chapter.course.level}</span>
              <h2>{chapter.title}</h2>
              <p>{chapter.description ?? "No description available."}</p>
            </div>

            <div className="content-section">
              <div className="action-panel">
                <div>
                  <h3>AI Tutor</h3>
                  <p className="section-copy">Ask questions using this chapter as course context.</p>
                </div>
                <Link className="primary-link" to={`/tutor?courseId=${chapter.course.id}&chapterId=${chapter.id}`}>
                  Open Tutor
                </Link>
              </div>
            </div>

            <div className="content-section">
              <div className="action-panel">
                <div>
                  <h3>Agent Practice</h3>
                  <p className="section-copy">Practice this chapter with guided state-machine feedback.</p>
                </div>
                <Link className="primary-link" to={`/scenarios?courseId=${chapter.course.id}&chapterId=${chapter.id}`}>
                  Choose Scenario
                </Link>
              </div>
            </div>

            <div className="content-section">
              <h3>Knowledge points</h3>
              {chapter.knowledgePoints.length === 0 ? (
                <AsyncState message="No knowledge points are available for this chapter yet." />
              ) : (
                <div className="knowledge-list">
                  {chapter.knowledgePoints.map((knowledgePoint) => (
                    <article className="knowledge-row" key={knowledgePoint.id}>
                      <div>
                        <span>{knowledgePoint.code}</span>
                        <strong>{knowledgePoint.title}</strong>
                      </div>
                      <p>{knowledgePoint.description ?? "No description available."}</p>
                      <span className="type-badge">{knowledgePoint.type}</span>
                    </article>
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
