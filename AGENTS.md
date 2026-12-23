# AGENTS.md — Instructions for AI Coding Agents

> **Read this file FIRST at the start of every development session.**
> This repository (`SureshkrishnaB-DataEngineer/Widgetz`) is the permanent source of truth for the project. Never rely on conversation memory alone.

## 1. Session Startup Protocol

Before writing any code, read these files in order:

1. `AGENTS.md` (this file)
2. [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md)
3. [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md)
4. [`DEVELOPMENT_STATUS.md`](DEVELOPMENT_STATUS.md)
5. [`DEVELOPMENT_PLAN.md`](DEVELOPMENT_PLAN.md)
6. [`TASK_TRACKER.md`](TASK_TRACKER.md)
7. Relevant technical docs ([`TECHNICAL_ARCHITECTURE.md`](TECHNICAL_ARCHITECTURE.md), [`REQUIREMENTS.md`](REQUIREMENTS.md), [`DATABASE_SCHEMA.md`](DATABASE_SCHEMA.md), [`API_DOCUMENTATION.md`](API_DOCUMENTATION.md), [`DECISION_LOG.md`](DECISION_LOG.md), [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md), [`DEPLOYMENT_GUIDE.md`](DEPLOYMENT_GUIDE.md)).

Then run these checks:

1. Check the active branch: `git branch --show-current`
2. Check uncommitted changes: `git status`
3. Check recent commits: `git log -n 10 --oneline`
4. Verify documentation matches the actual source code in the repository.
5. Identify the last completed task and the next pending task (plus blockers/dependencies).
6. Present a short summary to the user before editing code.

Do **not** restart from scratch, repeat completed work, or assume a feature is complete without code and verification evidence.

## 2. Project Source of Truth

- Primary specification: [`widgets.pdf`](widgets.pdf) (*Android Personalization App — Product, feature and UI specification, Version 1.0, December 2026*).
- Keep `widgets.pdf` unmodified as the immutable baseline specification.
- **Current state:** Pre-implementation (Phase 0 complete once docs are committed). No Android source code exists yet.
- **Phase rule from spec:** Build **Phase 1 only** until every Phase 1 acceptance criterion is met and verified on real devices. Do not jump ahead into Phase 2/3 features prematurely.

## 3. Coding Conventions & Architecture Restrictions

*Planned conventions aligned with `widgets.pdf` Section 8 (update if changed in [`DECISION_LOG.md`](DECISION_LOG.md)):*

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (with custom Liquid Glass design tokens — original artwork only, never Apple assets or names).
- **Architecture:** MVVM with unidirectional UI state (`StateFlow` / immutable UI state data classes), modularized per feature (see [`TECHNICAL_ARCHITECTURE.md`](TECHNICAL_ARCHITECTURE.md)).
- **Widgets:** Jetpack Glance + `WorkManager` for periodic background refresh (system clock views for time).
- **Persistence:** Room (presets, layouts, saved items, restore snapshots) and Jetpack DataStore (user preferences/settings).
- **SDK targets:** `minSdk = 29` (Android 10), `targetSdk >= 36` (Android 16 — Google Play requirement for new apps as of Dec 2026), test on API 37.
- **Accessibility & Readability:** Touch targets ≥ 48 dp, contrast ≥ 4.5:1, TalkBack labels, respect system font scaling, honour reduced motion, provide "Reduce transparency" solid-panel fallback.
- **UI States:** Every screen must implement loading, empty, error, and offline states.
- **Core UX Principles:** Preview before applying; every change reversible via one-tap "Restore my original look"; contextual permission requests with explanation first; smooth 60 fps and battery efficiency over extra visual effects.
- **Visual Design Tokens:** See [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md#7-visual-design-rules) (accent violet `#5B4BE1`, aqua `#19B5C9`, ink `#17152F`, 8 dp grid, 16–28 dp radii, 200–350 ms springs).

## 4. Prohibited Actions & Security Rules

- **Never** commit secrets, API keys, service-account JSONs, `google-services.json` (if containing restricted/private values), keystores (`.jks`, `.keystore`), `local.properties`, or passwords.
- **Never** store Gemini or third-party AI API keys inside the Android client APK — proxy through a backend server.
- **Never** collect personal data through `AccessibilityService`. Keep Accessibility-based nav bar/overlay features strictly optional (off by default) with explicit disclosure and consent.
- **Never** use Apple assets, icons, trademarks, or names in UI or code.
- **Never** show ads over the home screen or during an apply flow.
- **Never** force-push, delete branches, overwrite working code without justification, or silently skip a task.
- **Never** fabricate completed features or mark untested functionality as `VERIFIED` or `COMPLETED`.
- **Never** claim a commit or push succeeded unless Git confirms exit code 0.

## 5. Development Workflow (Every Phase & Task)

1. Confirm phase objective, tasks, dependencies, affected files, outcomes, and acceptance criteria are recorded in [`DEVELOPMENT_PLAN.md`](DEVELOPMENT_PLAN.md) and [`TASK_TRACKER.md`](TASK_TRACKER.md).
2. Implement code strictly within the active task scope (small, reviewable units).
3. Run unit/lint/build/UI tests as appropriate and record exact results in [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md).
4. Fix issues discovered before closing the task.
5. Update all affected documentation files immediately (do not defer to the end):
   - [`DEVELOPMENT_STATUS.md`](DEVELOPMENT_STATUS.md)
   - [`TASK_TRACKER.md`](TASK_TRACKER.md)
   - [`CHANGELOG.md`](CHANGELOG.md)
   - [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md)
   - Any modified spec/schema/API/architecture/decision docs.
6. Verify `git status` and commit/push logical changes.

## 6. Status Vocabulary

Use only these exact statuses across [`DEVELOPMENT_STATUS.md`](DEVELOPMENT_STATUS.md), [`REQUIREMENTS.md`](REQUIREMENTS.md), [`DEVELOPMENT_PLAN.md`](DEVELOPMENT_PLAN.md), and [`TASK_TRACKER.md`](TASK_TRACKER.md):

- `NOT STARTED`
- `IN PROGRESS`
- `PARTIALLY COMPLETED`
- `COMPLETED` *(only when acceptance criteria are satisfied AND relevant tests passed)*
- `BLOCKED`
- `NEEDS TESTING` *(implemented, awaiting verification/device testing)*
- `VERIFIED` *(passed automated and/or real-device verification)*

## 7. Git Commit Conventions

Use Conventional Commits with a clear scope:

- `feat(<scope>): <description>`
- `fix(<scope>): <description>`
- `refactor(<scope>): <description>`
- `test(<scope>): <description>`
- `docs(<scope>): <description>`
- `chore(<scope>): <description>`

Rules:
- Keep commits atomic and reviewable; do not mix unrelated changes.
- Commit docs alongside the corresponding code changes whenever practical.
- Do not commit generated build artifacts (`build/`, `.gradle/`, IDE caches).
- Record meaningful commit hashes in [`CHANGELOG.md`](CHANGELOG.md) and [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md).

## 8. Session Ending & Interruption Protocol

Update [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md) frequently (after each milestone, not only at session end) to protect against credit exhaustion, timeouts, or crashes.

When the user asks to stop/pause/save progress:
1. Stop starting new features.
2. Review all edits via `git status` and `git diff`.
3. Run relevant tests (or note why they could not run).
4. Update `SESSION_HANDOFF.md`, `DEVELOPMENT_STATUS.md`, `TASK_TRACKER.md`, `CHANGELOG.md`, and affected technical docs.
5. Commit and push to GitHub (if authentication permits; otherwise keep local changes safe and report the exact error).
6. Output a final report covering completed work, pending work, files changed, test results, commit hash, push status, and exact next step.

## 9. Documentation Ownership (Single Source of Truth)

Avoid duplicating details across files — link instead:

| Information | Authoritative File |
|---|---|
| Agent workflow & rules | `AGENTS.md` |
| Current session state & next step | `SESSION_HANDOFF.md` |
| Initial repo audit snapshot | `PROJECT_AUDIT.md` |
| Product vision, users, UX, visual tokens | `PROJECT_CONTEXT.md` |
| Feature specs & acceptance criteria | `REQUIREMENTS.md` |
| Live status dashboard | `DEVELOPMENT_STATUS.md` |
| Phased roadmap & exit criteria | `DEVELOPMENT_PLAN.md` |
| Granular tasks & priorities | `TASK_TRACKER.md` |
| Module/app architecture & data flow | `TECHNICAL_ARCHITECTURE.md` |
| Room / DataStore / Firestore schemas | `DATABASE_SCHEMA.md` |
| External & backend API contracts | `API_DOCUMENTATION.md` |
| Architecture Decision Records (ADRs) | `DECISION_LOG.md` |
| Test strategy, cases & execution log | `TESTING_DOCUMENTATION.md` |
| Build, signing, release & rollback | `DEPLOYMENT_GUIDE.md` |
| Chronological change history | `CHANGELOG.md` |
| Quickstart & repository overview | `README.md` |
