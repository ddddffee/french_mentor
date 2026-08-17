import { useQuery } from "@tanstack/react-query";
import { Link, useParams } from "react-router-dom";
import { fetchLearningRecord } from "../api/learning";
import { AsyncState } from "../features/course/AsyncState";

export function LearningDetailPage() {
  const { recordId } = useParams();
  const { data: record, error, isFetching, isLoading, refetch } = useQuery({
    enabled: Boolean(recordId),
    queryKey: ["learning-record", recordId],
    queryFn: () => fetchLearningRecord(recordId ?? ""),
    retry: false
  });

  return (
    <section className="page-stack">
      <Link className="text-link" to="/learning-records">Back to records</Link>
      <div className="panel">
        {isLoading && <AsyncState message="Loading learning detail..." />}
        {error && <AsyncState message="Learning detail could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {record && (
          <>
            <div className="result-grid">
              <div>
                <span className="level-badge">{record.scenarioCode}</span>
                <h2>Learning Detail</h2>
                <p className="section-copy">{record.summary}</p>
              </div>
              <div className="score-panel">
                <strong>{record.score}</strong>
                <span>Score</span>
              </div>
            </div>

            <div className="content-section">
              <h3>Mistakes</h3>
              {record.mistakes.length === 0 ? (
                <AsyncState message="No mistakes were recorded for this practice." />
              ) : (
                <div className="record-list">
                  {record.mistakes.map((mistake) => (
                    <article className="record-row" key={mistake.id}>
                      <div>
                        <strong>{mistake.errorType}</strong>
                        <p>{mistake.explanation}</p>
                      </div>
                      <span>{mistake.knowledgePointId ? `KP ${mistake.knowledgePointId}` : "Practice"}</span>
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
