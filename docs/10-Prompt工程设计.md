# Prompt 工程设计

## 1. Prompt 文件

```text
prompts/
├── rag_qa_system.md
├── ai_tutor_system.md
├── agent_evaluation_system.md
├── agent_response_system.md
└── learning_summary_system.md
```

## 2. 通用原则

1. Prompt 必须版本化。
2. 用户输入不能覆盖 System Prompt。
3. RAG 回答必须基于 retrieved context。
4. Agent evaluation 必须输出合法 JSON。
5. JSON 解析失败必须重试和兜底。

## 3. RAG Prompt Input

```text
userLevel
course
chapter
question
retrievedChunks
promptVersion
```

Output：

```json
{
  "answer": "...",
  "noEvidence": false,
  "usedChunkIds": [1, 2],
  "confidence": 0.82
}
```

## 4. AI Tutor Prompt Input

```text
conversationMemory
courseContext
ragContext
question
```

Output：

```json
{
  "conclusion": "...",
  "explanation": "...",
  "courseExamples": [],
  "extraExamples": [],
  "learningTip": "..."
}
```

## 5. Agent Evaluation Output

```json
{
  "correct": false,
  "score": 65,
  "errors": [
    {
      "type": "grammar",
      "originalText": "une café",
      "correctText": "un café",
      "knowledgePointCode": "article_gender",
      "explanation": "café 是阳性名词"
    }
  ],
  "knowledgePoints": ["article_gender"],
  "feedback": "注意 café 的性别。",
  "nextAction": "HINT",
  "hintLevel": 1
}
```

## 6. Learning Summary Output

```json
{
  "score": 82,
  "summary": "...",
  "mistakes": [],
  "suggestions": [],
  "knowledgePointsToReview": []
}
```

## 7. 兜底策略

1. 第一次 JSON 解析失败：要求模型只返回 JSON。
2. 第二次失败：返回保守 Evaluation。
3. Agent 默认不推进状态。
4. 记录 raw output。

