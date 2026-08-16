import { useQuery } from "@tanstack/react-query";
import { fetchHealth } from "../api/health";

export function HealthPage() {
  const { data, error, isLoading, refetch, isFetching } = useQuery({
    queryKey: ["health"],
    queryFn: fetchHealth,
    retry: false
  });

  return (
    <section className="panel">
      <div className="panel-heading">
        <h2>Phase 0 Health Check</h2>
        <button type="button" onClick={() => refetch()} disabled={isFetching}>
          {isFetching ? "Checking..." : "Retry"}
        </button>
      </div>

      {isLoading && <p className="status muted">Checking backend health...</p>}

      {error && (
        <div className="status error">
          <strong>Backend unavailable.</strong>
          <span>Start the backend service and retry.</span>
        </div>
      )}

      {data && (
        <div className="status success">
          <strong>{data.data.status}</strong>
          <span>{data.data.service}</span>
          <code>{data.data.timestamp}</code>
        </div>
      )}
    </section>
  );
}

