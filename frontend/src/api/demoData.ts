import type { AuthResponse, User } from "./auth";
import type { ChapterDetail, CourseDetail, CourseSummary } from "./course";
import type { LearningRecordDetail, Mistake } from "./learning";
import type { Scenario } from "./practice";
import type { AdminDocument } from "./adminDocuments";
import { DEMO_TOKEN } from "./demoFallback";

export const demoUser: User = {
  id: 9001,
  username: "demo_admin",
  email: "demo@frenchmentor.local",
  level: "A2",
  role: "ADMIN",
  currentCourseId: 101
};

export const demoAuthResponse: AuthResponse = {
  token: DEMO_TOKEN,
  user: demoUser
};

export const demoCourses: CourseDetail[] = [
  {
    id: 101,
    code: "FR-A1-DEMO",
    title: "French A1 Foundations",
    level: "A1",
    description: "Start with greetings, introductions, classroom language, numbers, time, cafe phrases, and market basics.",
    status: "PUBLISHED",
    chapters: [
      { id: 1001, courseId: 101, title: "Greetings and Introductions", description: "Greet people, introduce yourself, and ask simple personal questions.", sortOrder: 1 },
      { id: 1002, courseId: 101, title: "Classroom French", description: "Understand common classroom instructions and learning routines.", sortOrder: 2 },
      { id: 1003, courseId: 101, title: "Numbers, Time, and Dates", description: "Use numbers for prices, room numbers, phone numbers, and simple schedules.", sortOrder: 3 },
      { id: 1004, courseId: 101, title: "Cafe and Market Basics", description: "Order politely, ask prices, and respond to short service questions.", sortOrder: 4 }
    ]
  },
  {
    id: 102,
    code: "FR-A1-TRAVEL",
    title: "French A1 Travel Essentials",
    level: "A1",
    description: "Airport, hotel, direction, and restaurant language for first-time travelers in France.",
    status: "PUBLISHED",
    chapters: [
      { id: 2001, courseId: 102, title: "Airport Arrival", description: "Read signs, ask where to go, and answer simple border-control questions.", sortOrder: 1 },
      { id: 2002, courseId: 102, title: "Hotel Check-in", description: "Confirm a reservation, request room information, and solve small check-in problems.", sortOrder: 2 },
      { id: 2003, courseId: 102, title: "Directions in the City", description: "Ask for directions and understand nearby landmarks.", sortOrder: 3 },
      { id: 2004, courseId: 102, title: "Restaurant Survival", description: "Reserve a table, order food, ask for water, and pay the bill.", sortOrder: 4 }
    ]
  },
  {
    id: 103,
    code: "FR-A2-LIFE",
    title: "French A2 Daily Life",
    level: "A2",
    description: "Practical routines for shopping, appointments, transport, and small talk.",
    status: "PUBLISHED",
    chapters: [
      { id: 3001, courseId: 103, title: "At the Market", description: "Compare products, ask for quantities, and talk about preferences.", sortOrder: 1 },
      { id: 3002, courseId: 103, title: "Making Appointments", description: "Schedule, reschedule, and explain availability for common appointments.", sortOrder: 2 },
      { id: 3003, courseId: 103, title: "Public Transport", description: "Buy tickets, understand delays, and ask for platform information.", sortOrder: 3 }
    ]
  },
  {
    id: 104,
    code: "FR-B1-CONV",
    title: "French B1 Conversation Workshop",
    level: "B1",
    description: "Opinion, storytelling, and problem-solving practice for intermediate learners.",
    status: "PUBLISHED",
    chapters: [
      { id: 4001, courseId: 104, title: "Giving Opinions", description: "State an opinion, agree, disagree, and support a simple argument.", sortOrder: 1 },
      { id: 4002, courseId: 104, title: "Telling a Story", description: "Narrate past events with sequence markers and clear context.", sortOrder: 2 },
      { id: 4003, courseId: 104, title: "Solving Problems", description: "Explain an issue, propose options, and negotiate a practical solution.", sortOrder: 3 }
    ]
  }
];

export const demoChapterDetails: ChapterDetail[] = demoCourses.flatMap((course) =>
  course.chapters.map((chapter) => ({
    ...chapter,
    course: toCourseSummary(course),
    knowledgePoints: buildKnowledgePoints(chapter.id, chapter.title)
  }))
);

export const demoScenarios: Scenario[] = [
  { code: "introductions", title: "Introductions", description: "Greet someone and say your name clearly.", level: "A1", chapterId: null },
  { code: "cafe-order", title: "Cafe Order", description: "Order a drink politely and ask the price.", level: "A1", chapterId: null },
  { code: "hotel-checkin", title: "Hotel Check-in", description: "Confirm a reservation and ask about breakfast time.", level: "A1", chapterId: null },
  { code: "market-shopping", title: "Market Shopping", description: "Ask for quantities and compare prices.", level: "A2", chapterId: null },
  { code: "opinion-exchange", title: "Opinion Exchange", description: "Give an opinion and support it with one reason.", level: "B1", chapterId: null }
];

export const demoLearningRecords: LearningRecordDetail[] = [
  {
    id: 7001,
    practiceSessionId: 8001,
    courseId: 102,
    chapterId: 2004,
    scenarioCode: "cafe-order",
    score: 88,
    summary: "Completed restaurant ordering practice with clear polite requests and one minor article mistake.",
    durationSeconds: 420,
    createdAt: "2026-08-15T10:30:00.000Z",
    mistakes: [
      {
        id: 7101,
        learningRecordId: 7001,
        knowledgePointId: 20401,
        errorType: "article",
        originalText: "Je voudrais cafe",
        correctText: "Je voudrais un cafe",
        explanation: "Use an article before countable nouns such as un cafe.",
        createdAt: "2026-08-15T10:31:00.000Z"
      }
    ]
  },
  {
    id: 7002,
    practiceSessionId: 8002,
    courseId: 103,
    chapterId: 3001,
    scenarioCode: "market-shopping",
    score: 76,
    summary: "Asked for quantities successfully but needs more practice with numbers and pronunciation.",
    durationSeconds: 520,
    createdAt: "2026-08-16T09:15:00.000Z",
    mistakes: [
      {
        id: 7102,
        learningRecordId: 7002,
        knowledgePointId: 30101,
        errorType: "quantity",
        originalText: "cinq cent gramme",
        correctText: "cinq cents grammes",
        explanation: "Plural quantity expressions usually require plural agreement in writing.",
        createdAt: "2026-08-16T09:18:00.000Z"
      }
    ]
  }
];

export const demoAdminDocuments: AdminDocument[] = [
  { id: 501, courseId: 102, chapterId: 2001, filename: "travel-airport-arrival.md", fileType: "MARKDOWN", status: "COMPLETED", errorMessage: null, chunkCount: 2, embeddedChunkCount: 2 },
  { id: 502, courseId: 102, chapterId: 2004, filename: "travel-restaurant-survival.md", fileType: "MARKDOWN", status: "COMPLETED", errorMessage: null, chunkCount: 1, embeddedChunkCount: 1 },
  { id: 503, courseId: 103, chapterId: 3001, filename: "daily-market-phrases.md", fileType: "MARKDOWN", status: "COMPLETED", errorMessage: null, chunkCount: 1, embeddedChunkCount: 1 },
  { id: 504, courseId: 104, chapterId: 4001, filename: "conversation-opinions.md", fileType: "MARKDOWN", status: "PROCESSING", errorMessage: null, chunkCount: 1, embeddedChunkCount: 0 }
];

export function toCourseSummary(course: CourseDetail): CourseSummary {
  const summary = {
    id: course.id,
    code: course.code,
    title: course.title,
    level: course.level,
    description: course.description,
    status: course.status
  };
  return summary;
}

export function findDemoCourse(courseId: string | number) {
  return demoCourses.find((course) => course.id === Number(courseId)) ?? demoCourses[0];
}

export function findDemoChapter(chapterId: string | number) {
  return demoChapterDetails.find((chapter) => chapter.id === Number(chapterId)) ?? demoChapterDetails[0];
}

export function findDemoLearningRecord(recordId: string | number) {
  return demoLearningRecords.find((record) => record.id === Number(recordId)) ?? demoLearningRecords[0];
}

export function demoMistakes(): Mistake[] {
  return demoLearningRecords.flatMap((record) => record.mistakes);
}

function buildKnowledgePoints(chapterId: number, chapterTitle: string) {
  const templates = [
    ["core", "Core phrase pattern", "speaking", `Use a reliable sentence pattern for ${chapterTitle.toLowerCase()}.`],
    ["vocab", "Useful vocabulary", "vocabulary", `Recognize high-frequency words for ${chapterTitle.toLowerCase()}.`],
    ["listening", "Short response recognition", "listening", `Understand short answers and prompts in ${chapterTitle.toLowerCase()} situations.`]
  ] as const;
  return templates.map(([suffix, title, type, description], index) => ({
    id: chapterId * 10 + index + 1,
    chapterId,
    code: `${chapterId}-${suffix}`.toUpperCase(),
    title,
    type,
    description
  }));
}
