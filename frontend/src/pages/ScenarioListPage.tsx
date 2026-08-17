import { useMutation, useQuery } from "@tanstack/react-query";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { createPracticeSession, fetchScenarios } from "../api/practice";
import { AsyncState } from "../features/course/AsyncState";

export function ScenarioListPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const courseId = searchParams.get("courseId");
  const chapterId = searchParams.get("chapterId");
  const { data: scenarios, error, isFetching, isLoading, refetch } = useQuery({
    queryKey: ["scenarios", chapterId],
    queryFn: () => fetchScenarios(chapterId),
    retry: false
  });

  const startMutation = useMutation({
    mutationFn: (scenarioCode: string) =>
      createPracticeSession({
        courseId: Number(courseId),
        chapterId: chapterId ? Number(chapterId) : null,
        scenarioCode
      }),
    onSuccess: (turn) => navigate(`/practice/${turn.practiceSessionId}`)
  });

  return (
    <section className="page-stack">
      <Link className="text-link" to={chapterId ? `/chapters/${chapterId}` : "/courses"}>Back</Link>
      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Practice scenarios</h2>
            <p className="section-copy">Choose a structured Agent practice flow.</p>
          </div>
        </div>

        {!courseId && <AsyncState message="Open scenarios from a course or chapter first." tone="error" />}
        {isLoading && <AsyncState message="Loading scenarios..." />}
        {error && <AsyncState message="Scenarios could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}
        {startMutation.error && <AsyncState message="Practice session could not be created." tone="error" />}

        <div className="scenario-grid">
          {scenarios?.map((scenario) => (
            <article className="scenario-card" key={scenario.code}>
              <div className="course-card-top">
                <span>{scenario.code}</span>
                <span className="level-badge">{scenario.level}</span>
              </div>
              <h3>{scenario.title}</h3>
              <p>{scenario.description}</p>
              <button
                className="primary-action"
                disabled={!courseId || startMutation.isPending}
                onClick={() => startMutation.mutate(scenario.code)}
              >
                Start
              </button>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}
