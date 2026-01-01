## Career Counselor AI Agent (USA College Applications)

This repo originally contains a Java 2048 project (`package game2048`). This document describes an added **AI career counselor agent** for high school students applying to colleges in the USA.

### What it does

- **Essay review + improvement** (offline heuristics by default; optional LLM support if you provide an API key).
- **Activities builder** in a format compatible with Common App / College Board-style activity descriptions.
- **College list recommendations** (reach / match / safety) based on grades, testing, rigor, and activities, using a small built-in starter dataset.

### Run it (CLI)

From the repo root:

```bash
javac -cp . counselorai/*.java
java -cp . counselorai.CareerCounselorMain
```

### Optional: use an LLM for richer essay feedback

If you set an environment variable `OPENAI_API_KEY`, the agent will try to call OpenAI Chat Completions over HTTPS. If the key is not set (or the call fails), it automatically falls back to offline rubric-based feedback.

Example:

```bash
export OPENAI_API_KEY="..."
java -cp . counselorai.CareerCounselorMain
```

### Notes / disclaimers

- This tool provides **guidance**, not guarantees; admissions outcomes depend on many holistic factors.
- The built-in college dataset is intentionally small and meant as a starting point; you can expand it by editing `counselorai/CollegeData.java`.

