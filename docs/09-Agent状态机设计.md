# Agent 状态机设计

## 1. 目标

Agent Practice 通过显式状态机实现情景练习，避免让 LLM 直接控制业务流程。

## 2. 状态

```text
START
ASK
WAIT_USER
EVALUATE
HINT
RETRY
DETAILED_HINT
SHOW_ANSWER
EXPLAIN
COMPLETED
```

## 3. 动作

```text
CONTINUE
HINT
RETRY
DETAILED_HINT
SHOW_ANSWER
EXPLAIN
FINISH
```

## 4. 状态流

```text
START
  ↓
ASK
  ↓
WAIT_USER
  ↓
EVALUATE
  ├── correct → ASK / COMPLETED
  └── wrong
        ↓
      HINT
        ↓
      RETRY
        ↓
      EVALUATE
        ↓
      DETAILED_HINT
        ↓
      SHOW_ANSWER
        ↓
      EXPLAIN
        ↓
      ASK / COMPLETED
```

## 5. Structured Output

```json
{
  "correct": true,
  "score": 85,
  "errors": [],
  "knowledgePoints": [],
  "feedback": "表达正确，可以继续。",
  "nextAction": "CONTINUE",
  "hintLevel": 0
}
```

## 6. 职责边界

LLM 负责：

1. 理解用户回答。
2. 判断语法和表达。
3. 生成 feedback。
4. 生成 hint。

程序负责：

1. 读取 PracticeSession。
2. 判断 attempt count。
3. 执行状态迁移。
4. 保存 PracticeMessage。
5. 保存 Evaluation。
6. 控制是否 SHOW_ANSWER。

## 7. Redis State

```json
{
  "practiceSessionId": 1,
  "state": "WAIT_USER",
  "scenarioCode": "restaurant",
  "currentStep": 2,
  "attemptCount": 1,
  "recentErrors": ["article_gender"],
  "lastAction": "HINT"
}
```

## 8. 验收

1. 正确回答可继续。
2. 第一次错误给 HINT。
3. 第二次错误给 DETAILED_HINT。
4. 多次错误给 SHOW_ANSWER。
5. 所有状态变化可测试。

