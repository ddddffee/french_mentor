# FrenchMentor AI PRD

## 1. 产品定位

FrenchMentor AI 是面向法语学习者的课程同步 + AI 引导式学习平台。

核心不是“和 AI 聊法语”，而是让 AI 理解用户正在学习的课程、章节和知识点，并通过 RAG、AI Tutor、Agent Practice、Structured Evaluation 和 Learning Record 形成完整学习闭环。

## 2. 目标用户

### 学习者

1. A1/A2 初级法语学习者。
2. 跟随课程或教材学习的用户。
3. 希望通过真实情景提升表达能力的学习者。

### 管理员

1. 管理课程、章节、知识点。
2. 上传课程文档。
3. 触发知识库处理。
4. 查看 RAG 处理状态。

## 3. 核心问题

1. 通用 AI 不知道用户当前课程。
2. 通用 AI 倾向直接给答案，缺少引导。
3. 学习对话缺少多轮状态。
4. 错误无法沉淀为学习记录。
5. AI 效果缺少可测试、可实验的评估闭环。

## 4. 产品闭环

```text
Course
  ↓
Document
  ↓
DocumentChunk
  ↓
RAG
  ↓
AI Tutor
  ↓
PracticeSession
  ↓
Structured Evaluation
  ↓
Hint / Retry / Show Answer
  ↓
LearningRecord
  ↓
Mistake
  ↓
AI Evaluation
```

## 5. MVP 范围

### P0

1. 用户注册、登录、退出、当前用户。
2. 课程、章节、知识点浏览。
3. 文档上传、解析、Chunk、Embedding、PGVector 入库。
4. RAG 课程问答。
5. AI Tutor 多轮问答。
6. Agent 情景练习。
7. 学习记录和错误记录。
8. 基础前端完整串联。
9. Docker 本地运行。
10. RAG / Agent 可执行评估。

### P1

1. 管理后台。
2. 更完整的课程维护。
3. 评估报告可视化。
4. RAG 参数实验面板。

### 暂不做

1. 语音识别。
2. 语音对话。
3. 发音评分。
4. 支付。
5. 社区。
6. 排行榜。
7. 完整 LMS。

## 6. 成功标准

1. 用户可以完成从登录到课程学习、AI 问答、情景练习、学习总结的完整流程。
2. RAG 回答必须返回课程来源。
3. Agent 不让 LLM 直接控制业务流程，状态转换由程序负责。
4. AI 能力必须可测试、可实验、可复现。
5. 项目可以通过 Docker Compose 本地启动。

## 7. 核心实体

```text
Course
Chapter
KnowledgePoint
Document
DocumentChunk
Conversation
Message
PracticeSession
PracticeMessage
Evaluation
LearningRecord
Mistake
```

