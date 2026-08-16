# API 接口设计

## 1. 通用约定

Base URL：

```text
/api/v1
```

响应：

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

## 2. Auth

```text
POST /auth/register
POST /auth/login
POST /auth/logout
GET  /auth/me
```

## 3. Course

```text
GET /courses
GET /courses/{id}
GET /courses/{id}/chapters
GET /chapters/{id}
```

## 4. Knowledge Base Admin

```text
POST   /admin/documents
GET    /admin/documents
DELETE /admin/documents/{id}
POST   /admin/documents/{id}/reprocess
GET    /admin/documents/{id}/status
```

## 5. RAG / AI Tutor

```text
POST /tutor/conversations
GET  /tutor/conversations/{id}
POST /tutor/conversations/{id}/messages
```

Message response：

```json
{
  "messageId": 1,
  "answer": "...",
  "sources": [
    {
      "documentId": 1,
      "chunkId": 5,
      "chapterTitle": "Passé composé",
      "page": 3,
      "similarity": 0.82
    }
  ],
  "noEvidence": false
}
```

## 6. Agent Practice

```text
GET  /scenarios
POST /practice-sessions
GET  /practice-sessions/{id}
POST /practice-sessions/{id}/messages
POST /practice-sessions/{id}/finish
```

Practice response：

```json
{
  "practiceSessionId": 1,
  "state": "WAIT_USER",
  "agentMessage": "...",
  "evaluation": {
    "correct": false,
    "score": 65,
    "nextAction": "HINT",
    "hintLevel": 1
  }
}
```

## 7. Learning

```text
GET /learning-records
GET /learning-records/{id}
GET /mistakes
```

## 8. 错误码

```text
UNAUTHORIZED
FORBIDDEN
VALIDATION_ERROR
COURSE_NOT_FOUND
DOCUMENT_NOT_FOUND
CONVERSATION_NOT_FOUND
PRACTICE_SESSION_NOT_FOUND
AI_TIMEOUT
AI_OUTPUT_PARSE_FAILED
RAG_NO_EVIDENCE
INGESTION_FAILED
```

