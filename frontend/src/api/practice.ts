import { apiClient } from "./client";
import type { ApiResponse } from "./auth";
import { demoScenarios } from "./demoData";
import { canUseDemoFallback } from "./demoFallback";

export interface Scenario {
  code: string;
  title: string;
  description: string;
  level: string;
  chapterId: number | null;
}

export type PracticeState =
  | "START"
  | "ASK"
  | "WAIT_USER"
  | "EVALUATE"
  | "HINT"
  | "RETRY"
  | "DETAILED_HINT"
  | "SHOW_ANSWER"
  | "EXPLAIN"
  | "COMPLETED";

export interface Evaluation {
  id: number;
  correct: boolean;
  score: number;
  feedback: string;
  nextAction: string;
  hintLevel: number;
  knowledgePoints: string[];
}

export interface PracticeMessage {
  id: number;
  role: "USER" | "AGENT";
  content: string;
  state: PracticeState;
  createdAt: string;
}

export interface PracticeSession {
  id: number;
  courseId: number;
  chapterId: number | null;
  scenarioCode: string;
  state: PracticeState;
  score: number | null;
  currentStep: number;
  attemptCount: number;
  messages: PracticeMessage[];
  evaluations: Evaluation[];
}

export interface PracticeTurn {
  practiceSessionId: number;
  state: PracticeState;
  agentMessage: string;
  evaluation: Evaluation | null;
}

const demoPracticeSessions = new Map<number, PracticeSession>();
let nextDemoSessionId = 9901;
let nextDemoMessageId = 99001;
let nextDemoEvaluationId = 99501;

export async function fetchScenarios(chapterId?: string | null): Promise<Scenario[]> {
  try {
    const response = await apiClient.get<ApiResponse<Scenario[]>>("/scenarios", {
      params: chapterId ? { chapterId } : undefined
    });
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoScenarios.map((scenario) => ({ ...scenario, chapterId: chapterId ? Number(chapterId) : null }));
    }
    throw error;
  }
}

export async function createPracticeSession(input: {
  courseId: number;
  chapterId?: number | null;
  scenarioCode: string;
}): Promise<PracticeTurn> {
  try {
    const response = await apiClient.post<ApiResponse<PracticeTurn>>("/practice-sessions", input);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      const session = createDemoPracticeSession(input);
      demoPracticeSessions.set(session.id, session);
      return {
        practiceSessionId: session.id,
        state: session.state,
        agentMessage: session.messages[0].content,
        evaluation: null
      };
    }
    throw error;
  }
}

export async function fetchPracticeSession(sessionId: string): Promise<PracticeSession> {
  try {
    const response = await apiClient.get<ApiResponse<PracticeSession>>(`/practice-sessions/${sessionId}`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return demoPracticeSessions.get(Number(sessionId)) ?? createDemoPracticeSession({ courseId: 101, chapterId: null, scenarioCode: "introductions" });
    }
    throw error;
  }
}

export async function sendPracticeMessage(sessionId: string, content: string): Promise<PracticeTurn> {
  try {
    const response = await apiClient.post<ApiResponse<PracticeTurn>>(`/practice-sessions/${sessionId}/messages`, { content });
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      return advanceDemoPracticeSession(Number(sessionId), content);
    }
    throw error;
  }
}

export async function finishPracticeSession(sessionId: string): Promise<PracticeSession> {
  try {
    const response = await apiClient.post<ApiResponse<PracticeSession>>(`/practice-sessions/${sessionId}/finish`);
    return response.data.data;
  } catch (error) {
    if (canUseDemoFallback(error)) {
      const session = demoPracticeSessions.get(Number(sessionId)) ?? createDemoPracticeSession({ courseId: 101, chapterId: null, scenarioCode: "introductions" });
      session.state = "COMPLETED";
      session.score = session.score ?? 82;
      demoPracticeSessions.set(session.id, session);
      return session;
    }
    throw error;
  }
}

function createDemoPracticeSession(input: { courseId: number; chapterId?: number | null; scenarioCode: string }): PracticeSession {
  const id = nextDemoSessionId++;
  return {
    id,
    courseId: input.courseId,
    chapterId: input.chapterId ?? null,
    scenarioCode: input.scenarioCode,
    state: "WAIT_USER",
    score: null,
    currentStep: 0,
    attemptCount: 0,
    messages: [
      {
        id: nextDemoMessageId++,
        role: "AGENT",
        content: "Demo practice: greet the person and introduce yourself in French.",
        state: "ASK",
        createdAt: new Date().toISOString()
      }
    ],
    evaluations: []
  };
}

function advanceDemoPracticeSession(sessionId: number, content: string): PracticeTurn {
  const session = demoPracticeSessions.get(sessionId) ?? createDemoPracticeSession({ courseId: 101, chapterId: null, scenarioCode: "introductions" });
  const normalized = content.toLowerCase();
  const correct = normalized.includes("bonjour") || normalized.includes("je m'appelle") || normalized.includes("voudrais");
  const evaluation: Evaluation = {
    id: nextDemoEvaluationId++,
    correct,
    score: correct ? 90 : 58,
    feedback: correct
      ? "Good demo answer. You used a clear French phrase and can continue to the next step."
      : "Demo feedback: add a complete French phrase such as Bonjour, je m'appelle Marie.",
    nextAction: correct ? "CONTINUE" : "HINT",
    hintLevel: correct ? 0 : 1,
    knowledgePoints: correct ? ["core_phrase"] : ["basic_expression"]
  };
  session.messages.push({
    id: nextDemoMessageId++,
    role: "USER",
    content,
    state: "EVALUATE",
    createdAt: new Date().toISOString()
  });
  session.evaluations.push(evaluation);
  if (correct) {
    session.state = "COMPLETED";
    session.score = 90;
    session.messages.push({
      id: nextDemoMessageId++,
      role: "AGENT",
      content: "Practice completed in demo mode. You can open the result page now.",
      state: "COMPLETED",
      createdAt: new Date().toISOString()
    });
  } else {
    session.state = "HINT";
    session.attemptCount += 1;
    session.messages.push({
      id: nextDemoMessageId++,
      role: "AGENT",
      content: "Hint: start with Bonjour, then add je m'appelle plus your name.",
      state: "HINT",
      createdAt: new Date().toISOString()
    });
  }
  demoPracticeSessions.set(session.id, session);
  return {
    practiceSessionId: session.id,
    state: session.state,
    agentMessage: session.messages[session.messages.length - 1].content,
    evaluation
  };
}
