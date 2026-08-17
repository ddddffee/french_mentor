import { type FormEvent, useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { fetchCourses } from "../api/course";
import { createTutorConversation, fetchTutorConversation, sendTutorMessage, type TutorMessage } from "../api/tutor";
import { AsyncState } from "../features/course/AsyncState";

export function AITutorPage() {
  const [searchParams] = useSearchParams();
  const queryClient = useQueryClient();
  const courseId = Number(searchParams.get("courseId"));
  const chapterIdParam = searchParams.get("chapterId");
  const chapterId = chapterIdParam ? Number(chapterIdParam) : undefined;
  const [conversationId, setConversationId] = useState<number | null>(null);
  const [draft, setDraft] = useState("");
  const [optimisticQuestion, setOptimisticQuestion] = useState<TutorMessage | null>(null);

  const courseQuery = useQuery({
    enabled: !courseId,
    queryKey: ["courses"],
    queryFn: fetchCourses,
    retry: false
  });

  const createMutation = useMutation({
    mutationFn: () => createTutorConversation(courseId, chapterId),
    onSuccess: (conversation) => setConversationId(conversation.id)
  });

  useEffect(() => {
    if (courseId && !conversationId && !createMutation.isPending && !createMutation.isSuccess) {
      createMutation.mutate();
    }
  }, [conversationId, courseId, createMutation]);

  const conversationQuery = useQuery({
    enabled: Boolean(conversationId),
    queryKey: ["tutor-conversation", conversationId],
    queryFn: () => fetchTutorConversation(conversationId ?? 0),
    retry: false
  });

  const sendMutation = useMutation({
    mutationFn: (content: string) => sendTutorMessage(conversationId ?? 0, content),
    onMutate: (content) => {
      setOptimisticQuestion({
        id: Date.now(),
        role: "USER",
        content,
        createdAt: new Date().toISOString(),
        sources: [],
        noEvidence: null
      });
    },
    onSuccess: async () => {
      setDraft("");
      setOptimisticQuestion(null);
      await queryClient.invalidateQueries({ queryKey: ["tutor-conversation", conversationId] });
    },
    onError: () => setOptimisticQuestion(null)
  });

  const messages = useMemo(() => {
    const persisted = conversationQuery.data?.messages ?? [];
    return optimisticQuestion ? [...persisted, optimisticQuestion] : persisted;
  }, [conversationQuery.data?.messages, optimisticQuestion]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const content = draft.trim();
    if (!content || !conversationId || sendMutation.isPending) {
      return;
    }
    await sendMutation.mutateAsync(content);
  }

  if (!courseId) {
    return (
      <section className="page-stack">
        <Link className="text-link" to="/">Back to home</Link>
        <div className="panel">
          <div className="panel-heading">
            <div>
              <h2>AI Tutor</h2>
              <p className="section-copy">Choose a course before starting a tutor session.</p>
            </div>
          </div>
          {courseQuery.isLoading && <AsyncState message="Loading courses..." />}
          {courseQuery.error && (
            <AsyncState
              message="Courses could not be loaded."
              onRetry={() => courseQuery.refetch()}
              retrying={courseQuery.isFetching}
              tone="error"
            />
          )}
          {!courseQuery.isLoading && !courseQuery.error && courseQuery.data?.length === 0 && (
            <AsyncState message="No courses are available yet." />
          )}
          {courseQuery.data && courseQuery.data.length > 0 && (
            <div className="course-grid">
              {courseQuery.data.map((course) => (
                <Link className="course-card" key={course.id} to={`/tutor?courseId=${course.id}`}>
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

  return (
    <section className="page-stack">
      <Link className="text-link" to={chapterId ? `/chapters/${chapterId}` : `/courses/${courseId}`}>Back to lesson</Link>
      <div className="panel tutor-panel">
        <div className="panel-heading">
          <div>
            <h2>AI Tutor</h2>
            <p className="section-copy">Ask questions grounded in the selected course material.</p>
          </div>
          <button type="button" onClick={() => conversationQuery.refetch()} disabled={!conversationId || conversationQuery.isFetching}>
            Retry
          </button>
        </div>

        {createMutation.isPending && <AsyncState message="Starting tutor session..." />}
        {createMutation.error && <AsyncState message="Tutor session could not be started." tone="error" />}
        {conversationQuery.error && <AsyncState message="Conversation could not be loaded." tone="error" />}

        <div className="message-list">
          {messages.length === 0 && !createMutation.isPending && <AsyncState message="No messages yet." />}
          {messages.map((message) => (
            <article className={`message-bubble message-${message.role.toLowerCase()}`} key={`${message.role}-${message.id}`}>
              <strong>{message.role === "USER" ? "You" : "Tutor"}</strong>
              <p>{message.content}</p>
              {message.noEvidence && <span className="no-evidence">No course evidence found</span>}
              {message.sources.length > 0 && (
                <div className="source-list">
                  {message.sources.map((source) => (
                    <span key={`${source.documentId}-${source.chunkId}`}>
                      Source {source.chunkId} · {source.chapterTitle ?? "Course"} · {source.section ?? "document"} ·{" "}
                      {source.similarity.toFixed(2)}
                    </span>
                  ))}
                </div>
              )}
            </article>
          ))}
          {sendMutation.isPending && <AsyncState message="Tutor is answering..." />}
        </div>

        <form className="tutor-form" onSubmit={handleSubmit}>
          <input
            value={draft}
            onChange={(event) => setDraft(event.target.value)}
            placeholder="Ask about this course material"
            disabled={!conversationId || sendMutation.isPending}
          />
          <button className="primary-action" type="submit" disabled={!draft.trim() || !conversationId || sendMutation.isPending}>
            Send
          </button>
        </form>
        {sendMutation.error && <AsyncState message="Message could not be sent. Try again." tone="error" />}
      </div>
    </section>
  );
}
