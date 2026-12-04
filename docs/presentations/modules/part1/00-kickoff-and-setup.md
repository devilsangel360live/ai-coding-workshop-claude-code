---
marp: true
theme: default
paginate: true
backgroundColor: #fff
---

# Claude Code for Application Development

## AI-Assisted Development with an Agentic Pair Programmer

**Duration:** 6 Hours (Day 1 of 2)
**Format:** Instructor-led, hands-on
**Tool:** Claude Code CLI by Anthropic

---

# Welcome

## What You'll Learn Today

- Understand the **agentic model** — directing an agent instead of accepting suggestions
- Configure **CLAUDE.md** to encode your team's standards as project memory
- Apply **Test-Driven Development** with Claude Code as a development partner
- **Refactor legacy code** across multiple files safely
- Manage **context** through long sessions
- Integrate Claude Code into your **git workflow**

---

# The One Thing to Know Before We Start

## Claude Code is an agentic harness

It runs Claude in a loop with tools to **read, edit, and execute** in your codebase — with permissions, hooks, and memory (CLAUDE.md) around it. Model + harness = the agent.

**Suggestion-based assistance:**

> You ask → receive a suggestion → accept or reject, one change at a time

**Directing an agent:**

> You describe a task → Claude Code reads your codebase → plans a series of actions → executes them — files written, commands run, tests executed

The mental model shift: **you are directing a collaborator, not editing suggestions**

---

# What This Means in Practice

<style scoped>
section { display: grid; grid-template-columns: 1fr 1fr; grid-template-rows: auto auto 1fr; column-gap: 48px; align-content: start; }
h1 { grid-column: 1 / -1; }
h2:nth-of-type(1), ol:nth-of-type(1) { grid-column: 1; }
h2:nth-of-type(2), ol:nth-of-type(2) { grid-column: 2; }
h2 { grid-row: 2; }
ol { grid-row: 3; }
</style>

## One suggestion at a time

1. Open file
2. Position cursor
3. Prompt for suggestion
4. Accept/reject
5. Repeat for each change

## Directing Claude Code

1. Describe what you want
2. Claude Code reads relevant files
3. Proposes changes (you review)
4. Executes — writes files, runs tests
5. Reports results

---

# The Trust-and-Verify Workflow

## Core discipline for working with Claude Code

```
Describe task
     ↓
Claude Code plans and executes
     ↓
Review the diff  ← THIS IS MANDATORY
     ↓
Run the tests    ← THIS IS MANDATORY
     ↓
Commit if satisfied
```

Claude Code is fast. The review step is where your engineering judgment lives.
**Never skip the diff review.**

---

# Why CLAUDE.md Changes Everything

## Without CLAUDE.md

```
You: Create a TaskService in the Application layer
Claude Code: [creates something that may or may not
             follow your team's conventions]

You: No, we use file-scoped namespaces and sealed classes
Claude Code: [fixes it]

You: And guard clauses instead of else branches
Claude Code: [fixes it again]

You: And async all the way through...
```

---

# Why CLAUDE.md Changes Everything

## With CLAUDE.md

```
# src-dotnet/CLAUDE.md
- File-scoped namespaces
- Sealed classes by default
- Guard clauses (no else)
- async/await throughout
```

```
You: Create a TaskService in the Application layer
Claude Code: [creates it correctly the first time]
```

**CLAUDE.md is how you stop teaching Claude Code the same lessons repeatedly.**

---

# The CLAUDE.md Hierarchy

```
~/.claude/CLAUDE.md          ← Your personal preferences
                                (applies to all your projects)

project-root/CLAUDE.md       ← Project overview, how to build
                                (applies to the whole project)

src-dotnet/CLAUDE.md                ← Layer/stack-specific conventions
                                (applies to src-dotnet/ and below)

src-dotnet/tests/CLAUDE.md              ← Test-specific conventions
                                (loaded when Claude works in src-dotnet/tests/)

.claude/rules/*.md           ← Path-scoped rules (`paths:` frontmatter)
                                (loaded only for matching files)
```

More specific instructions take precedence when there are conflicts.

---

# Technology Overview

<style scoped>
section { font-size: 18px; }
</style>

## Claude Code CLI

```bash
claude              # Start interactive session
claude -p "…"       # Run non-interactively (print mode)
claude --continue   # Resume last session
claude doctor       # Diagnose install & settings
```

| Command        | Purpose                                |
| -------------- | -------------------------------------- |
| `/help`        | List commands                          |
| `/context`     | See what fills the context window      |
| `/model`       | Pick model                             |
| `/effort`      | Set reasoning effort                   |
| `/compact`     | Summarize history                      |
| `/clear`       | Fresh session                          |
| `/code-review` | Review changes (`/review` is an alias) |

**Shift+Tab** cycles permission modes: Auto → Manual → Accept edits → Plan

---

# Session Setup

<style scoped>
section { font-size: 23px; }
</style>

## What participants need

- **Git installed**: `git --version`
- **Claude Code installed**: `curl -fsSL https://claude.ai/install.sh | bash` (Windows: `irm https://claude.ai/install.ps1 | iex`) — or use the devcontainer
- **Authenticated**: Claude subscription (`/login`) **or** Console API key (`ANTHROPIC_API_KEY`); `/status` shows which
- **Repository cloned**: your GitHub fork, or the shared workshop repo if it's on Azure DevOps (no fork needed)
- **Upstream remote added** (GitHub forks only): `git remote add upstream https://github.com/centricconsulting/…`
- **Personal branch**: `git checkout -b workshop/your-name`

---

# Session Setup

## Verify your stack

```bash
# .NET — expect 1 passed, 11 skipped, 0 failed
dotnet --version && dotnet build src-dotnet && dotnet test src-dotnet

# Spring Boot — expect BUILD SUCCESS, ~100 tests passing
java -version && cd src-springboot && mvn clean test
```

---

<style scoped>
section { font-size: 24px; }
</style>

# Lab 1 Preview: First Contact

## What you'll do

- Install and authenticate Claude Code _(if not done)_
- Ask Claude Code to explore the TaskManager codebase
- Run the tests and trigger a permission prompt in Manual mode
- Learn the essential slash commands and Shift+Tab permission modes

## The key experiment

Ask Claude Code: _"What is this project?"_

Watch how it reads multiple files before answering — not guessing from a prompt, but actually reading your code.

👉 Open [docs/labs/lab-01-first-contact.md](../../../labs/lab-01-first-contact.md)

---

# What Makes This Workshop Different

## From accepting suggestions to directing an agent

| Suggestion-based workflow             | Directing the Claude Code harness                  |
| ------------------------------------- | -------------------------------------------------- |
| Ask for one change at a time          | Describe a task-level outcome                      |
| Re-explain conventions in each prompt | Encode them once in `CLAUDE.md` + `.claude/rules/` |
| One assistant, one context            | Delegate to subagents in `.claude/agents/`         |
| Reuse prompts by copy-paste           | Package workflows as skills in `.claude/skills/`   |
| Separate guidance per stack           | Language-agnostic harness config                   |

---

# Let's Begin

## Lab 1: First Contact

👉 Open [docs/labs/lab-01-first-contact.md](../../../labs/lab-01-first-contact.md)

**Goal for the next 20 minutes:**

- Claude Code is installed and authenticated
- You've had your first conversation about the TaskManager project
- You've seen at least one permission prompt

---

<!-- Navigation -->

**Day 1 Module 00** | [Next: Features Tour →](01-claude-code-features-tour.md)
