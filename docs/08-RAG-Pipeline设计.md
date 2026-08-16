# RAG Pipeline 设计

## 1. 目标

将课程内容转化为可检索知识，并让 AI Tutor 基于课程资料回答。

## 2. Pipeline

```text
Upload
  ↓
Parse
  ↓
Clean
  ↓
Normalize
  ↓
Chunk
  ↓
Metadata
  ↓
Embedding
  ↓
PGVector
  ↓
Retrieval
  ↓
Context Assembly
  ↓
Generation
```

## 3. 支持文件

MVP：

1. Markdown。
2. TXT。
3. PDF。

## 4. 参数

默认值：

```text
chunkSize = 800 tokens
chunkOverlap = 120 tokens
topK = 5
similarityThreshold = 0.70
promptVersion = rag-qa-v1
```

实验值：

```text
chunkSize: 500 / 1000 / 1500
topK: 3 / 5 / 8
similarityThreshold: 0.65 / 0.70 / 0.75 / 0.80
promptVersion: V1 / V2 / V3
```

## 5. Retrieval

```text
User Query
  ↓
Query Preprocessing
  ↓
Query Embedding
  ↓
Metadata Filter(courseId, chapterId)
  ↓
Vector Search
  ↓
TopK
  ↓
SimilarityThreshold
  ↓
Context Assembly
```

## 6. Source Attribution

RAG 响应必须返回：

1. documentId。
2. chunkId。
3. chapterTitle。
4. page。
5. section。
6. similarity。

## 7. No Evidence

当没有 chunk 达到阈值时：

1. 返回 `noEvidence=true`。
2. 说明课程资料中未找到。
3. 不生成伪课程结论。

## 8. 验收

测试问题：

```text
什么情况下使用 passé composé？
```

系统必须走：

```text
Query → Retrieval → Chunk → Qwen → Answer + Sources
```

不得直接：

```text
Question → Qwen
```

