# RAG Experiments

This directory stores RAG experiment configuration and result artifacts.

Tracked dimensions:

1. `chunkSize`
2. `chunkOverlap`
3. `topK`
4. `similarityThreshold`
5. `promptVersion`
6. embedding provider/model

## Phase 11 Baseline

Command:

```powershell
.\scripts\run-rag-eval.ps1
```

Latest result:

```text
dataset = datasets/rag/questions.csv
model = mock
topK = 5
similarityThreshold = 0.1
questionCount = 2
Recall@K = 1.0
Precision@K = 0.375
MRR = 1.0
```

Artifacts:

```text
experiments/rag/latest/metrics.json
experiments/rag/latest/results.csv
```

This is a deterministic local baseline for the mock embedding provider and the small Phase 11 dataset. It is not a real Qwen quality claim.

## Phase 12

`phase-12-topk3` records a TopK=3 candidate retrieval run:

```text
Recall@3 = 1.0
Precision@3 = 0.3333333333333333
MRR = 1.0
```

It was not adopted as the runtime default because measured Precision@K was lower than the `latest` TopK=5 baseline while Recall@K and MRR stayed unchanged.
