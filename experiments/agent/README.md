# Agent Experiments

This directory stores Agent Practice experiment configuration and result artifacts.

## Phase 11 Baseline

Command:

```powershell
.\scripts\run-agent-eval.ps1
```

Latest result:

```text
dataset = datasets/agent/user_replies.csv
model = mock
caseCount = 4
expectedActionAccuracy = 1.0
expectedStateAccuracy = 1.0
```

Artifacts:

```text
experiments/agent/latest/metrics.json
experiments/agent/latest/results.csv
```

This is a deterministic local baseline for the mock chat provider and the small Phase 11 dataset. It is not a real Qwen quality claim.

## Phase 12

`phase-12-baseline` records the Agent policy regression check used by the optimization phase:

```text
expectedActionAccuracy = 1.0
expectedStateAccuracy = 1.0
```

No Agent state-policy change was applied.
