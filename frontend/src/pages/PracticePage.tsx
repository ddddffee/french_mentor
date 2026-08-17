import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { FormEvent, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { fetchPracticeSession, finishPracticeSession, sendPracticeMessage } from "../api/practice";
import { AsyncState } from "../features/course/AsyncState";

export function PracticePage() {
  const { sessionId } = useParams();
  const queryClient = useQueryClient();
  const [content, setContent] = useState("");
  const { data: session, error, isFetching, isLoading, refetch } = useQuery({
    enabled: Boolean(sessionId),
    queryKey: ["practice-session", sessionId],
    queryFn: () => fetchPracticeSession(sessionId ?? ""),
    retry: false
  });

  const sendMutation = useMutation({
    mutationFn: (message: string) => sendPracticeMessage(sessionId ?? "", message),
    onSuccess: () => {
      setContent("");
      queryClient.invalidateQueries({ queryKey: ["practice-session", sessionId] });
    }
  });

  const finishMutation = useMutation({
    mutationFn: () => finishPracticeSession(sessionId ?? ""),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["practice-session", sessionId] })
  });

  function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!content.trim() || !sessionId) {
      return;
    }
    sendMutation.mutate(content.trim());
  }

  const latestEvaluation = session?.evaluations[session.evaluations.length - 1];

  return (
    <section className="page-stack">
      <Link className="text-link" to="/courses">Courses</Link>
      <div className="panel practice-panel">
        {isLoading && <AsyncState message="Loading practice session..." />}
        {error && <AsyncState message="Practice session could not be loaded." onRetry={() => refetch()} retrying={isFetching} tone="error" />}

        {session && (
          <>
            <div className="panel-heading">
              <div>
                <h2>Agent Practice</h2>
                <p className="section-copy">{session.scenarioCode}</p>
              </div>
              <span className={`state-badge state-${session.state.toLowerCase().replace("_", "-")}`}>{session.state}</span>
            </div>

            <div className="practice-messages">
              {session.messages.map((message) => (
                <article className={`message-bubble ${message.role === "USER" ? "message-user" : "message-assistant"}`} key={message.id}>
                  <strong>{message.role === "USER" ? "You" : "Agent"}</strong>
                  <p>{message.content}</p>
                </article>
              ))}
            </div>

            {latestEvaluation && (
              <div className="evaluation-panel">
                <strong>{latestEvaluation.correct ? "Correct" : "Needs work"}</strong>
                <span>Score {latestEvaluation.score}</span>
                <p>{latestEvaluation.feedback}</p>
              </div>
            )}

            {(sendMutation.error || finishMutation.error) && <AsyncState message="Practice action failed." tone="error" />}

            <form className="tutor-form" onSubmit={onSubmit}>
              <input
                disabled={session.state === "COMPLETED" || sendMutation.isPending}
                onChange={(event) => setContent(event.target.value)}
                placeholder="Type your French answer"
                value={content}
              />
              <button className="primary-action" disabled={session.state === "COMPLETED" || sendMutation.isPending || !content.trim()}>
                Send
              </button>
            </form>

            <div className="document-actions">
              <button disabled={session.state === "COMPLETED" || finishMutation.isPending} onClick={() => finishMutation.mutate()}>
                Finish
              </button>
              {session.state === "COMPLETED" && <Link className="primary-link" to={`/practice/${session.id}/result`}>View Result</Link>}
            </div>
          </>
        )}
      </div>
    </section>
  );
}
