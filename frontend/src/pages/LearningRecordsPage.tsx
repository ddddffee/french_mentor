import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { fetchLearningRecords } from "../api/learning";
import { AsyncState } from "../features/course/AsyncState";

export function LearningRecordsPage() {
  const { data: records, error, isFetching, isLoading, refetch } = useQuery({
    queryKey: ["learning-records"],
    queryFn: fetchLearningRecords,
    retry: false
  });

  return (
    <section className="page-stack">
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Learning Records</h2>
            <p className="section-copy">Review completed practice sessions and mistakes.</p>
          </div>
        </div>
        {isLoading && <AsyncState message="Loading learning records..." />}
        {error && <AsyncState message="Learning records could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {!isLoading && !error && records?.length === 0 && <AsyncState message="No learning records yet." />}
        <div className="record-list">
          {records?.map((record) => (
            <Link className="record-row" to={`/learning-records/${record.id}`} key={record.id}>
              <div>
                <strong>{record.scenarioCode}</strong>
                <p>{record.summary}</p>
              </div>
              <span>{record.score}</span>
            </Link>
          ))}
        </div>
      </div>
    </section>
  );
}
