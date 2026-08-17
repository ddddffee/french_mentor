import { useQuery } from "@tanstack/react-query";
import { Link, useParams } from "react-router-dom";
import { fetchLearningRecords } from "../api/learning";
import { fetchPracticeSession } from "../api/practice";
import { AsyncState } from "../features/course/AsyncState";

export function PracticeResultPage() {
  const { sessionId } = useParams();
  const { data: session, error, isFetching, isLoading, refetch } = useQuery({
    enabled: Boolean(sessionId),
    queryKey: ["practice-session", sessionId],
    queryFn: () => fetchPracticeSession(sessionId ?? ""),
    retry: false
  });
  const { data: records } = useQuery({
    queryKey: ["learning-records"],
    queryFn: fetchLearningRecords,
    retry: false
  });
  const record = records?.find((item) => item.practiceSessionId === Number(sessionId));

  return (
    <section className="page-stack">
      <Link className="text-link" to={`/practice/${sessionId}`}>Back to practice</Link>
      <div className="panel">
        {isLoading && <AsyncState message="Loading result..." />}
        {error && <AsyncState message="Practice result could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {session && (
          <div className="result-grid">
            <div>
              <span className="level-badge">{session.state}</span>
              <h2>Practice Result</h2>
              <p className="section-copy">{record?.summary ?? "Learning record is being prepared."}</p>
            </div>
            <div className="score-panel">
              <strong>{record?.score ?? session.score ?? 0}</strong>
              <span>Score</span>
            </div>
            {record && <Link className="primary-link" to={`/learning-records/${record.id}`}>Open Learning Detail</Link>}
          </div>
        )}
      </div>
    </section>
  );
}
